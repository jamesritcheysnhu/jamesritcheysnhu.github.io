package com.zybooks.eventtracker.view;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
//import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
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

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.zybooks.eventtracker.R;
import com.zybooks.eventtracker.apiservice.EncryptedJWTStore;
import com.zybooks.eventtracker.apiservice.EventResponseCallback;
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

// TODO: notification is not destroyed upon event's removal
public class EventListFragment extends Fragment {
    private static EventListFragment sFragment;
    private EventListViewModel mEventListViewModel;
    private static EncryptedJWTStore sJWTStore;
    //private List<Event> mEventList;
    private EventResponseCallback mEventListCallback;
    private MutableLiveData<List<Event>> mEventListData;
    private MutableLiveData<Event> mEventData;
    private MutableLiveData<String> mRemoteIdData;
    private MutableLiveData<String> mMsgData;

    public EventListFragment() {
        // Required empty public constructor
    }

    public static EventListFragment newInstance() {
        if (sFragment == null) {
            sFragment = new EventListFragment();
        }

        return sFragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        // inflate the layout for this fragment
        View rootView = inflater.inflate(R.layout.fragment_event_list, container, false);

        // get all events
        //mEventListViewModel = new ViewModelProvider(this).get(EventListViewModel.class);
        //mEventList = mEventListViewModel.getEvents();

        //if (mEventList == null) {
        //    return rootView;
        //}
        // set up repository with encrypted JWT keystore located in shared preferences
        Application app = requireActivity().getApplication();
        final SharedPreferences sharedPreferences =
                app.getSharedPreferences(
                        app.getString(R.string.pref_file_name), Context.MODE_PRIVATE);
        JWTStoreFactory jwtStoreFactory = new JWTStoreFactory(sharedPreferences);
        sJWTStore = jwtStoreFactory.create();
        RemoteEventRepository remoteRepo = new RemoteEventRepository(sJWTStore);

        // set up viewmodel
        //EventListViewModelFactory factory =
        //        new EventListViewModelFactory(
        //                app, remoteRepo, mEventData, mEventListData, mMsgData, mRemoteIdData);
        // TODO: assign/observe mEventData
        // TODO: assign/observe mRemoteIdData
        mEventListData = new MutableLiveData<>(new ArrayList<>());
        mEventData = new MutableLiveData<>(Event.createDefault());
        mRemoteIdData = new MutableLiveData<>("");
        mMsgData = new MutableLiveData<>("");

        mEventListCallback = new EventCallback(mEventListData, mEventData, mRemoteIdData, mMsgData);
        EventListViewModelFactory factory =
                new EventListViewModelFactory(app, remoteRepo, mEventListCallback);
        mEventListViewModel =
                new ViewModelProvider(this, factory).get(EventListViewModel.class);

        // click listeners for the RecyclerView ViewHolder items
        View.OnClickListener onClickListener = itemView -> {

            // create fragment arguments containing the selected event ID
            //int selectedEventId = (int)itemView.getTag();
            String selectedEventId = (String)itemView.getTag();
            Bundle args = new Bundle();
            //args.putInt(EventEditFragment.ARG_EVENT_ID, selectedEventId);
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

        // TODO: the adapter must be called after the first change is observed
        // args:
        // - onClickListener: adds item onClick event handler to each item
        // - anonymous: adds delete onClick event handler to each item
        EventListAdapter adapter = new EventListAdapter(onClickListener, onDeleteClickListener);

        adapter.setHasStableIds(true);
        recyclerView.setAdapter(adapter);

        // observe LiveData for overall list changes
        mEventListData.observe(
                getViewLifecycleOwner(),
                new Observer<List<Event>>() {
                    @Override
                    public void onChanged(List<Event> eventListOutput) {
                        adapter.submitList(eventListOutput);
                    }
                }
        );

        mMsgData.observe(
                getViewLifecycleOwner(),
                new Observer<String>() {
                    @Override
                    public void onChanged(String msgOutput) {
                        // show error stating the user does not exist or is otherwise invalid
                        //String msg = mUserViewModel.message().getValue();
                        String msg = mMsgData.getValue();

                        if ((msg != null) && !msg.isEmpty()) {
                            createToast(rootView, msg).show();
                        }
                        //else {
                        //    createToast(rootView, getString(R.string.toast_invalid_user)).show();
                        //}
                    }
                }
        );

        // add click callback to 'add new event' button
        FloatingActionButton createEventButton =
            (FloatingActionButton)rootView.findViewById(R.id.create_event_button);

        createEventButton.setOnClickListener(buttonView -> {
            //addEvent();
            // TODO: this 'clearing' of the bundle using -1 for id should be handled in a better way
            Bundle args = new Bundle();
            //args.putInt(EventEditFragment.ARG_EVENT_ID, -1);
            args.putString(EventEditFragment.ARG_EVENT_ID, "");
            Navigation.findNavController(buttonView).navigate(R.id.navigation_event_edit, args);
        });

        // get live data list
        mEventListViewModel.getEvents();

        return rootView;
    }

    // interface for attaching delete listeners to each item
    public interface OnItemDeleteClickListener {
        void onDeleteClick(Event event);
    }

    //private class EventAdapter extends RecyclerView.Adapter<EventHolder> {
    private class EventListAdapter extends ListAdapter<Event, EventViewHolder> {
        // stableIds: associates a RecyclerView list item id with the remoteId
        private final Map<String, Long> mStableIds;

        // nextId: the next stable id to be associated with a remoteId
        private long mNextId;

        // event handlers
        private final View.OnClickListener mOnClickListener;
        private final OnItemDeleteClickListener mOnItemDeleteClickListener;

        public EventListAdapter(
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

        @NonNull
        @Override
        public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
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
                        // TODO:
                        Objects.requireNonNull(mEventListData.getValue()).remove(event);
                        //notifyItemRemoved(event.id);
                        //mEvents = mEventList;

                        if (latestPosition != RecyclerView.NO_POSITION) {
                            //notifyItemChanged(latestPosition);
                            notifyItemRemoved(latestPosition);
                        }
                    }
            );

            return holder;
        }

        @Override
        public void onBindViewHolder(EventViewHolder holder, int position) {
            // NOTE: position is only valid upon 1st binding, use getBindingAdapterPosition()
            //       for any other instance of needing the UI list position
            Event event = getItem(position);
            // set the Event's id for editing
            //holder.itemView.setTag(event.id);
            holder.itemView.setTag(event.remoteId);
            holder.bind(event);
        }

        @Override
        public int getItemCount () {
            return getCurrentList().size();
        }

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

    //private List<Event> mEvents;
        // mEvents: a mutable list object that updates the primary list







    private static class EventViewHolder extends RecyclerView.ViewHolder {
        private final TextView mTitleTextView;
        private final TextView mDatetimeTextView;

        public EventViewHolder(LayoutInflater inflater, ViewGroup parent) {
            super(inflater.inflate(R.layout.list_item_event, parent, false));

            mTitleTextView = itemView.findViewById(R.id.event_title);
            mDatetimeTextView = itemView.findViewById(R.id.event_date);
        }

        public void bind(Event event) {
            // set title
            mTitleTextView.setText(event.title);

            // set datetime
            mDatetimeTextView.setText(
                EventViewModel.convertTimestampToString(event.datetime));
        }
    }

    private Toast createToast (View rootView, String msg) {
        return Toast.makeText(
                rootView.getContext(),
                msg,
                Toast.LENGTH_SHORT);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        getParentFragmentManager()
            .beginTransaction().remove((Fragment)this).commitAllowingStateLoss();
    }
}