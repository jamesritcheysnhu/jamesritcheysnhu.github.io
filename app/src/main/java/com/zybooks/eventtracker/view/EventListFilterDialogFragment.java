package com.zybooks.eventtracker.view;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import android.view.View;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;

import com.zybooks.eventtracker.R;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;


public class EventListFilterDialogFragment extends DialogFragment {
    static final String TAG_FILTER_DIALOG = "filter_dialog_tag";
    static final String FILTER_DIALOG_RESULT = "filter_dialog_result";
    static final String ARG_IS_MODIFIED = "isModified";
    static final String ARG_SEARCH_TERM = "searchTerm";
    static final String ARG_FIELDS = "fields";
    static final String ARG_START_DATE = "startDate";
    static final String ARG_END_DATE = "endDate";
    static final String FIELD_TITLE = "title";
    static final String FIELD_LOCATION = "location";
    static final String FIELD_DESCRIPTION = "description";

    private List<String> mFields;
    private String mSearchTerm;
    private long mStartDate;
    private long mEndDate;

    public EventListFilterDialogFragment() {
        // Required empty public constructor
    }

    public static EventListFilterDialogFragment newInstance (
            String searchTerm,
            List<String> fields,
            long startDate,
            long endDate)
    {
        EventListFilterDialogFragment fragment = new EventListFilterDialogFragment();
        Bundle args = new Bundle();

        args.putBoolean(ARG_IS_MODIFIED, false);
        args.putString(ARG_SEARCH_TERM, (!searchTerm.isEmpty()) ? searchTerm : "");
        args.putStringArrayList(
                ARG_FIELDS, (fields != null) ? new ArrayList<>(fields) : new ArrayList<>());
        args.putLong(ARG_START_DATE, startDate);
        args.putLong(ARG_END_DATE, endDate);

        fragment.setArguments(args);

        return fragment;
    }

    @Override
    public void onCreate (Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Bundle args = getArguments();

        if (args == null) {
            return;
        }

        mSearchTerm = args.getString(ARG_SEARCH_TERM);
        mFields = args.getStringArrayList(ARG_FIELDS);
        mStartDate = args.getLong(ARG_START_DATE);
        mEndDate = args.getLong(ARG_END_DATE);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog (@Nullable Bundle savedInstanceState) {
        Bundle args = getArguments();

        if (args == null) {
            dismiss();

            return super.onCreateDialog(savedInstanceState);
        }

        View filterDialog =
                requireActivity()
                        .getLayoutInflater()
                        .inflate(R.layout.fragment_event_list_filter_dialog, null);

        String title = "Filter Events (testing)";

        // set search term
        EditText textSearchTerm =
                filterDialog.findViewById(R.id.input_text_filter_events_search_term);
        textSearchTerm.setText(mSearchTerm);

        // set field: title
        CheckBox checkboxFieldTitle =
                filterDialog.findViewById(R.id.checkbox_event_field_title);

        checkboxFieldTitle.setChecked(mFields.contains(FIELD_TITLE));

        // set field: location
        CheckBox checkboxFieldLocation =
                filterDialog.findViewById(R.id.checkbox_event_field_location);
        checkboxFieldLocation.setChecked(mFields.contains(FIELD_LOCATION));

        // set field: description
        CheckBox checkboxFieldDescription =
                filterDialog.findViewById(R.id.checkbox_event_field_description);
        checkboxFieldDescription.setChecked(mFields.contains(FIELD_DESCRIPTION));

        // set start date
        DatePicker dateStart =
                filterDialog.findViewById(R.id.input_spinner_filter_events_start_date);
        setDatePickerFromTimestamp(mStartDate, dateStart);

        // set end date
        DatePicker dateEnd =
                filterDialog.findViewById(R.id.input_spinner_filter_events_end_date);
        setDatePickerFromTimestamp(mEndDate, dateEnd);

        // build dialog with ok callback
        return new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setView(filterDialog)
                .setPositiveButton("Save", (dialog, which) -> {
                    // get search term
                    mSearchTerm = textSearchTerm.getText().toString();

                    // clear fields
                    mFields = new ArrayList<>();

                    // get field: title
                    if (checkboxFieldTitle.isChecked()) {
                        mFields.add(FIELD_TITLE);
                    }

                    // get field: location
                    if (checkboxFieldLocation.isChecked()) {
                        mFields.add(FIELD_LOCATION);
                    }

                    // get field: description
                    if (checkboxFieldDescription.isChecked()) {
                        mFields.add(FIELD_DESCRIPTION);
                    }

                    // get start date
                    mStartDate = convertPickerToTimestamp(dateStart);

                    // get end date
                    mEndDate = convertPickerToTimestamp(dateEnd);

                    Bundle result = new Bundle();
                    result.putBoolean(ARG_IS_MODIFIED, true);
                    result.putString(ARG_SEARCH_TERM, mSearchTerm);
                    result.putStringArrayList(ARG_FIELDS, new ArrayList<String>(mFields));
                    result.putLong(ARG_START_DATE, mStartDate);
                    result.putLong(ARG_END_DATE, mEndDate);

                    getParentFragmentManager().setFragmentResult(FILTER_DIALOG_RESULT, result);
                })
                .setNegativeButton("Cancel", null)
                .create();
    }

    public static long convertPickerToTimestamp (DatePicker date) {
        int year = date.getYear();
        int month = date.getMonth();
        int day = date.getDayOfMonth();

        // set the calendar to midnight on the selected date
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, day, 0, 0, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // return the time in milliseconds since the Unix epoch
        return calendar.getTimeInMillis();
    }

    public static void setDatePickerFromTimestamp (long timestamp, DatePicker date) {
        // set the calendar with the timestamp
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);

        // get the constituent calendar values
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        // set the Android control using the constituent values
        date.updateDate(year, month, day);
    }
}