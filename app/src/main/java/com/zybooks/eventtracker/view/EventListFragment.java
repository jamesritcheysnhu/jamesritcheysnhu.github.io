package com.zybooks.eventtracker.view;

import static java.lang.System.currentTimeMillis;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.bottomappbar.BottomAppBar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.zybooks.eventtracker.R;
import com.zybooks.eventtracker.apiservice.EncryptedJWTStore;
import com.zybooks.eventtracker.apiservice.JWTStoreFactory;
import com.zybooks.eventtracker.apiservice.RemoteEventRepository;
//import com.zybooks.eventtracker.dbmodel.Event;
import com.zybooks.eventtracker.clientmodel.Event;
import com.zybooks.eventtracker.viewmodel.EventListViewModel;
import com.zybooks.eventtracker.viewmodel.EventListViewModelFactory;
import com.zybooks.eventtracker.viewmodel.EventViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class EventListFragment extends Fragment {
    private String mFilterSearchTerm;
    private List<String> mFilterFields;
    private long mFilterStartDate;
    private long mFilterEndDate;

    private EventListViewModel mEventListViewModel;

    public EventListFragment () {
        // Required empty public constructor
    }

    @Override
    public void onCreate (Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mFilterSearchTerm = "";
        mFilterFields = new ArrayList<String>();

        // default start date to now
        mFilterStartDate = currentTimeMillis();

        // default end date to a week from now
        mFilterEndDate = java.time.Instant.now()
                .plus(7, java.time.temporal.ChronoUnit.DAYS)
                .toEpochMilli();
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        // inflate the layout for this fragment
        View rootView =
                inflater.inflate(R.layout.fragment_event_list, container, false);

        // set up repository with encrypted JWT keystore located in shared preferences
        Application app = requireActivity().getApplication();
        final SharedPreferences sharedPreferences =
                app.getSharedPreferences(
                        app.getString(R.string.pref_file_name), Context.MODE_PRIVATE);
        JWTStoreFactory jwtStoreFactory = new JWTStoreFactory(sharedPreferences);
        EncryptedJWTStore jwtStore = jwtStoreFactory.create();
        RemoteEventRepository remoteRepo = new RemoteEventRepository(jwtStore);

        // set up viewmodel
        EventListViewModelFactory factory =
                new EventListViewModelFactory(app, remoteRepo);
        mEventListViewModel =
                new ViewModelProvider(this, factory).get(EventListViewModel.class);

        return rootView;
    }

    @Override
    public void onViewCreated (@NonNull View rootView, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(rootView, savedInstanceState);

        BottomAppBar footerMenu = rootView.findViewById(R.id.events_footer_menu_bar);
        footerMenu.setOnMenuItemClickListener(menuItem -> {
            if (menuItem.getItemId() != R.id.menu_item_filter_events) {
                return false;
            }

            EventListFilterDialogFragment dialog =
                    EventListFilterDialogFragment.newInstance(
                            mFilterSearchTerm,
                            mFilterFields,
                            mFilterStartDate,
                            mFilterEndDate);

            dialog.show(
                    getChildFragmentManager(),
                    EventListFilterDialogFragment.TAG_FILTER_DIALOG);

            return true;
        });

        getChildFragmentManager().setFragmentResultListener(
                EventListFilterDialogFragment.FILTER_DIALOG_RESULT,
                getViewLifecycleOwner(),
                (requestKey, result) -> {
                    if (!result.getBoolean(
                            EventListFilterDialogFragment.ARG_IS_MODIFIED, false))
                    {
                        return;
                    }

                    // update viewmodel filter options from fragment result
                    mFilterSearchTerm =
                            result.getString(
                                    EventListFilterDialogFragment.ARG_SEARCH_TERM,
                                    "");
                    mFilterFields =
                            result.getStringArrayList(EventListFilterDialogFragment.ARG_FIELDS);
                    mFilterStartDate =
                            result.getLong(EventListFilterDialogFragment.ARG_START_DATE);
                    mFilterEndDate =
                            result.getLong(EventListFilterDialogFragment.ARG_END_DATE);

                    mEventListViewModel.searchEvents(
                            mFilterSearchTerm, mFilterFields, mFilterStartDate, mFilterEndDate);
                }
        );

        // click listeners for the RecyclerView ViewHolder items
        View.OnClickListener onClickListener = itemView -> {

            // create fragment arguments containing the selected event ID
            String selectedEventId = (String)itemView.getTag();
            Bundle args = new Bundle();

            args.putString(EventEditFragment.ARG_EVENT_ID, selectedEventId);

            // replace list with details
            Navigation.findNavController(itemView).navigate(R.id.show_item_detail, args);
        };

        OnItemDeleteClickListener onDeleteClickListener = event -> {
            mEventListViewModel.deleteEvent(event);
        };

        // send events to RecyclerView
        RecyclerView recyclerView = rootView.findViewById(R.id.event_list);

        // add a divider decoration
        DividerItemDecoration divider = new DividerItemDecoration(recyclerView.getContext(),
                DividerItemDecoration.VERTICAL);
        recyclerView.addItemDecoration(divider);

        // args:
        // - onClickListener: adds item onClick event handler to each item
        // - onDeleteClickListener: adds delete onClick event handler to each item
        EventListAdapter adapter = new EventListAdapter(onClickListener, onDeleteClickListener);

        adapter.setHasStableIds(true);
        recyclerView.setAdapter(adapter);

        // observe LiveData for overall list changes
        mEventListViewModel.eventListData().observe(
                getViewLifecycleOwner(),
                new Observer<List<Event>>() {
                    @Override
                    public void onChanged(List<Event> eventListOutput) {
                        adapter.submitList(new ArrayList<>(eventListOutput));
                    }
                }
        );

        mEventListViewModel.msgData().observe(
                getViewLifecycleOwner(),
                new Observer<String>() {
                    @Override
                    public void onChanged(String msgOutput) {
                        // show error stating the user does not exist or is otherwise invalid
                        String msg = mEventListViewModel.msgData().getValue();

                        if ((msg != null) && !msg.isEmpty()) {
                            createToast(rootView, msg).show();
                        }
                    }
                }
        );

        // add click callback to 'add new event' button
        FloatingActionButton createEventButton =
                (FloatingActionButton)rootView.findViewById(R.id.create_event_button);

        createEventButton.setOnClickListener(buttonView -> {
            Bundle args = new Bundle();
            args.putString(EventEditFragment.ARG_EVENT_ID, "");
            Navigation.findNavController(buttonView).navigate(R.id.navigation_event_edit, args);
        });

        // get live data list
        mEventListViewModel.getEvents();
    }

    // interface for attaching delete listeners to each item
    public interface OnItemDeleteClickListener {
        void onDeleteClick (Event event);
    }

    private class EventListAdapter extends ListAdapter<Event, EventViewHolder> {
        // stableIds: associates a RecyclerView list item id with the remoteId
        private final Map<String, Long> mStableIds;

        // nextId: the next stable id to be associated with a remoteId
        private long mNextId;

        // event handlers
        private final View.OnClickListener mOnClickListener;
        private final OnItemDeleteClickListener mOnItemDeleteClickListener;

        public EventListAdapter (
                View.OnClickListener onClickListener,
                OnItemDeleteClickListener onItemDeleteClickListener)
        {
            super(new DiffUtil.ItemCallback<Event>() {
                @Override
                public boolean areItemsTheSame (@NonNull Event oldItem, @NonNull Event newItem) {
                    return oldItem.hasSameId(newItem);
                }

                @Override
                public boolean areContentsTheSame (@NonNull Event oldItem, @NonNull Event newItem) {
                    return oldItem.equals(newItem);
                }
            });

            mStableIds = new HashMap<>();
            mNextId = 0;
            mOnClickListener = onClickListener;
            mOnItemDeleteClickListener = onItemDeleteClickListener;
        }

        /**
         * onCreateViewHolder:
         * set up the reusable Event view holder element, performing one-time actions
         * assigns list item click and delete button handlers
         */
        @NonNull
        @Override
        public EventViewHolder onCreateViewHolder (@NonNull ViewGroup parent, int viewType) {
            LayoutInflater layoutInflater = LayoutInflater.from(getActivity());
            EventViewHolder holder = new EventViewHolder(layoutInflater, parent);

            // set RecyclerView item's event handler
            holder.itemView.setOnClickListener(mOnClickListener);

            // set delete button's event handler
            ImageView deleteButton = holder.itemView.findViewById(R.id.delete_event_button);

            deleteButton.setOnClickListener(
                    button -> {
                        int latestPosition = holder.getBindingAdapterPosition();
                        Event event = Objects.requireNonNull(getItem(latestPosition));
                        mOnItemDeleteClickListener.onDeleteClick(event);

                        //Objects
                        //        .requireNonNull(mEventListViewModel.eventListData().getValue())
                        //        .remove(event);

                        //if (latestPosition != RecyclerView.NO_POSITION) {
                        //    notifyItemRemoved(latestPosition);
                        //}
                    }
            );

            return holder;
        }

        /**
         * onBindViewHolder:
         * sets the view holder with the current Event item's information
         * this occurs when an Event comes into view for first time or when another Event takes
         * place of the original contents of the holder
         * NOTE: position is only valid upon 1st binding, use getBindingAdapterPosition()
         * for any other instance of needing the UI list position
         */
        @Override
        public void onBindViewHolder (EventViewHolder holder, int position) {
            Event event = getItem(position);
            // set the Event's id for editing
            holder.itemView.setTag(event.remoteId);
            holder.bind(event);
        }

        // getItemCount: get the number of items in the RecyclerView Event list
        @Override
        public int getItemCount () {
            return getCurrentList().size();
        }

        /**
         * getItemId:
         * return an existing stable id for the Event's renoteId at position if key exists or
         * create a new id at key of remoteId if not
         */
        @Override
        public long getItemId (int position) {
            List<Event> currentList = getCurrentList();
            String remoteId = currentList.get(position).remoteId;

            if (mStableIds.containsKey(remoteId)) {
                return Objects.requireNonNull(mStableIds.get(remoteId));
            }
            else {
                long newId = mNextId;

                mStableIds.put(remoteId, mNextId++);

                return newId;
            }
        }
    }

    // EventViewHolder: the reusable view element for an Event list item
    private static class EventViewHolder extends RecyclerView.ViewHolder {
        private final TextView mTitleTextView;
        private final TextView mDatetimeTextView;

        public EventViewHolder (LayoutInflater inflater, ViewGroup parent) {
            super(inflater.inflate(R.layout.list_item_event, parent, false));

            mTitleTextView = itemView.findViewById(R.id.event_title);
            mDatetimeTextView = itemView.findViewById(R.id.event_date);
        }

        public void bind (Event event) {
            // set title
            mTitleTextView.setText(event.title);

            // set datetime
            mDatetimeTextView.setText(
                EventViewModel.convertTimestampToString(event.datetime));
        }
    }

    // createToast: display a toast message given a string message value
    private Toast createToast (View rootView, String msg) {
        return Toast.makeText(
                rootView.getContext(),
                msg,
                Toast.LENGTH_SHORT);
    }
}