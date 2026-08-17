package com.example.task;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;

import java.util.ArrayList;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "task_prefs";
    private static final String TASKS_KEY = "tasks_json";

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // --- Main Root Layout ---
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#121212"));

        // --- Title ---
        TextView title = new TextView(this);
        title.setText("Just Do It!");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setGravity(Gravity.CENTER);
        title.setPadding(dp(16), dp(24), dp(16), dp(16));
        root.addView(title);

        // --- Input Section (Horizontal Layout) ---
        LinearLayout inputLayout = new LinearLayout(this);
        inputLayout.setOrientation(LinearLayout.HORIZONTAL);
        inputLayout.setPadding(dp(16), dp(8), dp(16), dp(8));
        inputLayout.setGravity(Gravity.CENTER_VERTICAL);

        EditText taskInput = new EditText(this);
        taskInput.setHint("Add a new task...");
        taskInput.setHintTextColor(Color.GRAY);
        taskInput.setTextColor(Color.WHITE);
        // Weight 1.0f makes the EditText take up all available width except the button
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
        inputLayout.addView(taskInput, inputParams);

        Button addButton = new Button(this);
        addButton.setText("+");
        addButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        inputLayout.addView(addButton);

        root.addView(inputLayout);

        // --- Data Source (loaded from disk instead of starting empty) ---
        ArrayList<String> items = loadTasks();

        // --- List Adapter ---
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, 0, items) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                LinearLayout rowLayout;
                TextView taskText;
                TextView deleteBtn;

                // Implement view recycling for smooth scrolling
                if (convertView == null) {
                    rowLayout = new LinearLayout(MainActivity.this);
                    rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                    rowLayout.setPadding(dp(16), dp(16), dp(16), dp(16));
                    rowLayout.setGravity(Gravity.CENTER_VERTICAL);

                    taskText = new TextView(MainActivity.this);
                    taskText.setTextColor(Color.WHITE);
                    taskText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                    LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
                    rowLayout.addView(taskText, textParams);

                    deleteBtn = new TextView(MainActivity.this);
                    deleteBtn.setText("X");
                    deleteBtn.setTextColor(Color.parseColor("#FF5252")); // Red color for delete
                    deleteBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
                    deleteBtn.setPadding(dp(16), dp(8), dp(8), dp(8));
                    rowLayout.addView(deleteBtn);

                    // Store views for reuse
                    rowLayout.setTag(new View[]{taskText, deleteBtn});
                } else {
                    rowLayout = (LinearLayout) convertView;
                    View[] views = (View[]) rowLayout.getTag();
                    taskText = (TextView) views[0];
                    deleteBtn = (TextView) views[1];
                }

                // Alternate background colors
                rowLayout.setBackgroundColor(position % 2 == 0 ? Color.parseColor("#1E1E1E") : Color.parseColor("#121212"));

                // Set the task text
                taskText.setText(getItem(position));

                // Handle the "X" button click
                deleteBtn.setOnClickListener(v -> {
                    // Re-read the live position from the tag-based view lookup isn't
                    // reliable across recycled rows, so recompute from the current list.
                    int currentPos = ((ListView) parent).getPositionForView(rowLayout);
                    if (currentPos != AdapterView.INVALID_POSITION && currentPos < items.size()) {
                        items.remove(currentPos);
                        notifyDataSetChanged();
                        saveTasks(items);
                    }
                });

                return rowLayout;
            }
        };

        // --- Handle "+" Button Click ---
        addButton.setOnClickListener(v -> {
            String newTask = taskInput.getText().toString().trim();
            if (!newTask.isEmpty()) {
                items.add(newTask);
                adapter.notifyDataSetChanged(); // Refresh list
                saveTasks(items);               // Persist to disk
                taskInput.setText("");          // Clear input field
            } else {
                Toast.makeText(MainActivity.this, "Task cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });

        // --- ListView Setup ---
        ListView listView = new ListView(this);
        listView.setAdapter(adapter);
        listView.setDivider(null);

        // Tapping the main row (not the X button) still works
        listView.setOnItemClickListener((AdapterView<?> parent, View view, int position, long id) ->
                Toast.makeText(MainActivity.this, items.get(position) + " tapped", Toast.LENGTH_SHORT).show());

        root.addView(listView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));

        setContentView(root);
    }

    // --- Persistence helpers ---

    /**
     * Loads the saved task list from SharedPreferences.
     * Stored as a JSON array string so insertion order is preserved.
     */
    private ArrayList<String> loadTasks() {
        ArrayList<String> result = new ArrayList<>();
        String json = prefs.getString(TASKS_KEY, null);
        if (json != null) {
            try {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    result.add(arr.getString(i));
                }
            } catch (Exception e) {
                // Corrupt or unreadable data — start fresh rather than crash.
                e.printStackTrace();
            }
        }
        return result;
    }

    /**
     * Saves the current task list to SharedPreferences as a JSON array.
     * Called after every add/remove so state survives app close, process
     * death, and device restarts.
     */
    private void saveTasks(ArrayList<String> items) {
        JSONArray arr = new JSONArray();
        for (String task : items) {
            arr.put(task);
        }
        prefs.edit().putString(TASKS_KEY, arr.toString()).apply();
    }

    // Converts dp to actual pixels for the current screen density
    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }
}