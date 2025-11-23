package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ListView taskListView;
    private ArrayList<Task> taskList;
    private TaskAdapter taskAdapter;
    
    private ActivityResultLauncher<Intent> addEditTaskLauncher;
    private int longPressPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Set title for ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Todo List");
        }

        // Initialize views
        taskListView = findViewById(R.id.taskListView);

        // Initialize task list with sample data
        taskList = new ArrayList<>();
        taskList.add(new Task("Học bài Android", "Hoàn thành bài tập về ListView và Navigation", "15/11/2025", false));
        taskList.add(new Task("Đi siêu thị", "Mua sữa, bánh mì, trứng và rau củ", "12/11/2025", true));
        taskList.add(new Task("Họp nhóm", "Thảo luận đồ án môn Lập trình di động lúc 14h", "13/11/2025", false));
        
        // Sort tasks by deadline
        sortTasksByDeadline();
        
        taskAdapter = new TaskAdapter(this, taskList);
        taskListView.setAdapter(taskAdapter);

        // Register context menu for long press
        registerForContextMenu(taskListView);

        // Setup Activity Result Launcher for navigation with result
        addEditTaskLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Task task = (Task) result.getData().getSerializableExtra("task");
                        int position = result.getData().getIntExtra("position", -1);

                        if (position == -1) {
                            // Add new task
                            taskList.add(task);
                        } else {
                            // Update existing task
                            taskList.set(position, task);
                        }
                        // Sort and update
                        sortTasksByDeadline();
                        taskAdapter.notifyDataSetChanged();
                    }
                }
        );

        // ListView item click listener - Edit existing task
        taskListView.setOnItemClickListener((parent, view, position, id) -> {
            Task selectedTask = taskList.get(position);
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            intent.putExtra("task", selectedTask);
            intent.putExtra("position", position);
            addEditTaskLauncher.launch(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_new) {
            // Open activity to add new task
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            addEditTaskLauncher.launch(intent);
            return true;
        } else if (id == R.id.action_select_all) {
            // Select all items
            for (Task task : taskList) {
                task.setSelected(true);
            }
            taskAdapter.notifyDataSetChanged();
            Toast.makeText(this, "All items selected", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_delete) {
            // Delete selected items
            deleteSelectedItems();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.taskListView) {
            getMenuInflater().inflate(R.menu.menu_context, menu);
            AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) menuInfo;
            longPressPosition = info.position;
        }
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.context_edit) {
            // Edit the long-pressed item
            if (longPressPosition >= 0 && longPressPosition < taskList.size()) {
                Task selectedTask = taskList.get(longPressPosition);
                Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
                intent.putExtra("task", selectedTask);
                intent.putExtra("position", longPressPosition);
                addEditTaskLauncher.launch(intent);
            }
            return true;
        } else if (id == R.id.context_delete) {
            // Delete the long-pressed item
            if (longPressPosition >= 0 && longPressPosition < taskList.size()) {
                taskList.remove(longPressPosition);
                taskAdapter.notifyDataSetChanged();
                Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
            }
            return true;
        }

        return super.onContextItemSelected(item);
    }

    private void deleteSelectedItems() {
        Iterator<Task> iterator = taskList.iterator();
        int count = 0;
        while (iterator.hasNext()) {
            Task task = iterator.next();
            if (task.isSelected()) {
                iterator.remove();
                count++;
            }
        }
        taskAdapter.notifyDataSetChanged();
        Toast.makeText(this, count + " task(s) deleted", Toast.LENGTH_SHORT).show();
    }

    private void sortTasksByDeadline() {
        Collections.sort(taskList, new Comparator<Task>() {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

            @Override
            public int compare(Task t1, Task t2) {
                try {
                    Date date1 = dateFormat.parse(t1.getDeadline());
                    Date date2 = dateFormat.parse(t2.getDeadline());
                    if (date1 != null && date2 != null) {
                        return date1.compareTo(date2);
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                return 0;
            }
        });
    }
}