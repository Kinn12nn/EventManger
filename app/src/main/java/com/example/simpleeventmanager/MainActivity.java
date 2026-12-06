package com.example.simpleeventmanager;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements EventAdapter.OnEventActionListener {

    private TextView tvFormTitle, tvEmptyMessage;
    private EditText etEventName, etEventDate, etEventLocation, etEventOrganiser;
    private Spinner spEventType, spEventStatus;
    private Button btnSaveEvent, btnCancelEdit;

    private DatabaseHelper dbHelper;
    private List<Event> eventList;
    private EventAdapter adapter;

    // Lưu ID sự kiện đang sửa (-1 nghĩa là đang thêm mới)
    private int editingEventId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        // Ánh xạ View
        tvFormTitle = findViewById(R.id.tvFormTitle);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        etEventName = findViewById(R.id.etEventName);
        etEventDate = findViewById(R.id.etEventDate);
        etEventLocation = findViewById(R.id.etEventLocation);
        etEventOrganiser = findViewById(R.id.etEventOrganiser);
        spEventType = findViewById(R.id.spEventType);
        spEventStatus = findViewById(R.id.spEventStatus);
        btnSaveEvent = findViewById(R.id.btnSaveEvent);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);
        RecyclerView rvEvents = findViewById(R.id.rvEvents);

        // Khởi tạo RecyclerView và tải dữ liệu từ SQLite
        eventList = new ArrayList<>();
        adapter = new EventAdapter(eventList, this);
        rvEvents.setLayoutManager(new LinearLayoutManager(this));
        rvEvents.setAdapter(adapter);

        loadEventsFromDatabase();

        etEventDate.setOnClickListener(v -> showDatePicker());
        btnSaveEvent.setOnClickListener(v -> saveOrUpdateEvent());
        btnCancelEdit.setOnClickListener(v -> resetForm());
    }

    private void loadEventsFromDatabase() {
        eventList.clear();
        eventList.addAll(dbHelper.getAllEvents());
        adapter.notifyDataSetChanged();
        tvEmptyMessage.setVisibility(eventList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String formattedDate = String.format(Locale.US, "%02d/%02d/%04d", dayOfMonth, month + 1, year);
            etEventDate.setText(formattedDate);
            etEventDate.setError(null);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void saveOrUpdateEvent() {
        String name = etEventName.getText().toString().trim();
        String date = etEventDate.getText().toString().trim();
        String location = etEventLocation.getText().toString().trim();
        String organiser = etEventOrganiser.getText().toString().trim();
        String type = spEventType.getSelectedItem().toString();
        String status = spEventStatus.getSelectedItem().toString();

        // Kiểm tra dữ liệu đầu vào
        if (TextUtils.isEmpty(name)) {
            etEventName.setError("Please enter event name");
            etEventName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(date)) {
            etEventDate.setError("Please enter or select event date");
            etEventDate.requestFocus();
            return;
        }
        if (!isValidDate(date)) {
            etEventDate.setError("Invalid date! Use DD/MM/YYYY format");
            etEventDate.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(location)) {
            etEventLocation.setError("Please enter event location");
            etEventLocation.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(organiser)) {
            etEventOrganiser.setError("Please enter event organiser");
            etEventOrganiser.requestFocus();
            return;
        }

        if (editingEventId == -1) {
            // Chế độ Thêm mới
            Event newEvent = new Event(name, date, location, organiser, type, status);
            dbHelper.insertEvent(newEvent);
            Toast.makeText(this, "Event saved to database!", Toast.LENGTH_SHORT).show();
        } else {
            // Chế độ Cập nhật
            Event updatedEvent = new Event(editingEventId, name, date, location, organiser, type, status);
            dbHelper.updateEvent(updatedEvent);
            Toast.makeText(this, "Event updated!", Toast.LENGTH_SHORT).show();
        }

        resetForm();
        loadEventsFromDatabase();
    }

    @Override
    public void onEditClick(Event event) {
        editingEventId = event.getId();
        tvFormTitle.setText(R.string.title_edit_event);
        btnSaveEvent.setText(R.string.btn_update_event);
        btnCancelEdit.setVisibility(View.VISIBLE);

        etEventName.setText(event.getName());
        etEventDate.setText(event.getDate());
        etEventLocation.setText(event.getLocation());
        etEventOrganiser.setText(event.getOrganiser());

        setSpinnerSelection(spEventType, event.getType());
        setSpinnerSelection(spEventStatus, event.getStatus());
    }

    @Override
    public void onDeleteClick(Event event) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Event")
                .setMessage("Are you sure you want to delete \"" + event.getName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteEvent(event.getId());
                    if (editingEventId == event.getId()) {
                        resetForm();
                    }
                    loadEventsFromDatabase();
                    Toast.makeText(this, "Event deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void resetForm() {
        editingEventId = -1;
        tvFormTitle.setText(R.string.title_add_event);
        btnSaveEvent.setText(R.string.btn_add_event);
        btnCancelEdit.setVisibility(View.GONE);

        etEventName.setText("");
        etEventDate.setText("");
        etEventLocation.setText("");
        etEventOrganiser.setText("");
        etEventName.setError(null);
        etEventDate.setError(null);
        etEventLocation.setError(null);
        etEventOrganiser.setError(null);
        spEventType.setSelection(0);
        spEventStatus.setSelection(0);
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private boolean isValidDate(String dateStr) {
        if (!dateStr.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return false;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
        sdf.setLenient(false);
        try {
            sdf.parse(dateStr);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }
}