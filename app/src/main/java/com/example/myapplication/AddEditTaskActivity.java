package com.example.myapplication;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AddEditTaskActivity extends AppCompatActivity {

    private EditText editTitle, editDescription, editDeadline;
    private Spinner spinnerStatus;
    private Button btnDone;
    private Task existingTask;
    private int taskPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        // Disable back button in action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }

        // Initialize views
        editTitle = findViewById(R.id.editTitle);
        editDescription = findViewById(R.id.editDescription);
        editDeadline = findViewById(R.id.editDeadline);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnDone = findViewById(R.id.btnDone);

        // Setup status spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.status_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);

        // Setup date picker for deadline
        editDeadline.setOnClickListener(v -> showDatePicker());

        // Check if editing existing task
        Intent intent = getIntent();
        if (intent.hasExtra("task")) {
            existingTask = (Task) intent.getSerializableExtra("task");
            taskPosition = intent.getIntExtra("position", -1);
            populateFields();
            setTitle("Edit Task");
        } else {
            setTitle("Add New Task");
        }

        // Done button click listener
        btnDone.setOnClickListener(v -> saveTask());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear);
                    editDeadline.setText(date);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void populateFields() {
        if (existingTask != null) {
            editTitle.setText(existingTask.getTitle());
            editDescription.setText(existingTask.getDescription());
            editDeadline.setText(existingTask.getDeadline());
            spinnerStatus.setSelection(existingTask.isCompleted() ? 1 : 0);
        }
    }

    private void saveTask() {
        String title = editTitle.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String deadline = editDeadline.getText().toString().trim();
        boolean isCompleted = spinnerStatus.getSelectedItemPosition() == 1;

        // Validation
        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show();
            return;
        }

        if (deadline.isEmpty()) {
            Toast.makeText(this, "Please select a deadline", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create task object
        Task task = new Task(title, description, deadline, isCompleted);

        // Return result
        Intent resultIntent = new Intent();
        resultIntent.putExtra("task", task);
        resultIntent.putExtra("position", taskPosition);
        setResult(RESULT_OK, resultIntent);
        finish();
    }
}
