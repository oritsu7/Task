package com.example.task;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "task_prefs";
    private static final String TASKS_KEY = "tasks_json";

    private SharedPreferences prefs;
    private static final int PRIMARY_COLOR = 0xFF6366F1;
    private static final int SECONDARY_COLOR = 0xFF26C6DA;
    private static final int BACKGROUND_COLOR = 0xFF0F0F1E;
    private static final int SURFACE_COLOR = 0xFF1A1A2E;
    private static final int SURFACE_LIGHT = 0xFF252545;
    private static final int ERROR_COLOR = 0xFFEF5350;
    private static final int TEXT_PRIMARY = 0xFFFFFFFF;
    private static final int TEXT_SECONDARY = 0xFFB0B0C0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

            LinearLayout root = new LinearLayout(this);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(BACKGROUND_COLOR);

            // Header
            LinearLayout headerLayout = new LinearLayout(this);
            headerLayout.setOrientation(LinearLayout.VERTICAL);
            headerLayout.setBackgroundColor(PRIMARY_COLOR);
            headerLayout.setPadding(dp(24), dp(32), dp(24), dp(24));

            TextView title = new TextView(this);
            title.setText("Task");
            title.setTextColor(TEXT_PRIMARY);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 32);
            title.setTypeface(null, android.graphics.Typeface.BOLD);
            headerLayout.addView(title);

            TextView subtitle = new TextView(this);
            subtitle.setText("Stay organized and productive");
            subtitle.setTextColor(0xFFE8EAFF);
            subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            subtitle.setPadding(0, dp(8), 0, 0);
            headerLayout.addView(subtitle);

            root.addView(headerLayout);

            // Content Container
            LinearLayout contentContainer = new LinearLayout(this);
            contentContainer.setOrientation(LinearLayout.VERTICAL);
            contentContainer.setPadding(dp(16), dp(20), dp(16), dp(16));

            // Input Section
            LinearLayout inputLayout = new LinearLayout(this);
            inputLayout.setOrientation(LinearLayout.HORIZONTAL);
            inputLayout.setBackgroundColor(SURFACE_COLOR);
            inputLayout.setPadding(dp(16), dp(12), dp(12), dp(12));
            inputLayout.setGravity(Gravity.CENTER_VERTICAL);

            EditText taskInput = new EditText(this);
            taskInput.setHint("What needs to be done?");
            taskInput.setHintTextColor(TEXT_SECONDARY);
            taskInput.setTextColor(TEXT_PRIMARY);
            taskInput.setBackgroundColor(SURFACE_COLOR);
            taskInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            taskInput.setPadding(dp(16), dp(16), dp(12), dp(16));
            LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            inputLayout.addView(taskInput, inputParams);

            ImageView addButton = new ImageView(this);
            addButton.setImageResource(R.drawable.add96);
            addButton.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(dp(56), dp(56));
            buttonParams.gravity = Gravity.CENTER_VERTICAL;
            buttonParams.setMarginEnd(dp(4));
            inputLayout.addView(addButton, buttonParams);

            contentContainer.addView(inputLayout);

            ArrayList<String> items = loadTasks();

            TextView emptyState = new TextView(this);
            emptyState.setText("No tasks yet.\nAdd one to get started!");
            emptyState.setTextColor(TEXT_SECONDARY);
            emptyState.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            emptyState.setGravity(Gravity.CENTER);
            emptyState.setPadding(dp(24), dp(48), dp(24), dp(48));

            ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, 0, items) {
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    LinearLayout cardLayout;
                    TextView taskText;
                    ImageView deleteBtn;

                    if (convertView == null) {
                        cardLayout = new LinearLayout(MainActivity.this);
                        cardLayout.setOrientation(LinearLayout.HORIZONTAL);
                        cardLayout.setBackgroundColor(SURFACE_LIGHT);
                        cardLayout.setPadding(dp(16), dp(16), dp(16), dp(16));
                        cardLayout.setGravity(Gravity.CENTER_VERTICAL);

                        taskText = new TextView(MainActivity.this);
                        taskText.setTextColor(TEXT_PRIMARY);
                        taskText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
                        cardLayout.addView(taskText, textParams);

                        deleteBtn = new ImageView(MainActivity.this);
                        deleteBtn.setImageResource(R.drawable.done96);
                        deleteBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                        LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(
                                dp(48), dp(48));
                        deleteParams.setMarginStart(dp(12));
                        cardLayout.addView(deleteBtn, deleteParams);

                        cardLayout.setTag(new View[]{taskText, deleteBtn});
                    } else {
                        cardLayout = (LinearLayout) convertView;
                        View[] views = (View[]) cardLayout.getTag();
                        taskText = (TextView) views[0];
                        deleteBtn = (ImageView) views[1];
                    }

                    taskText.setText(getItem(position));

                    deleteBtn.setOnClickListener(v -> {
                        playSound(R.raw.done);
                        int currentPos = ((ListView) parent).getPositionForView(cardLayout);
                        if (currentPos != AdapterView.INVALID_POSITION && currentPos < items.size()) {
                            Animation fadeOut = new AlphaAnimation(1.0f, 0.0f);
                            fadeOut.setDuration(200);
                            cardLayout.startAnimation(fadeOut);
                            items.remove(currentPos);
                            notifyDataSetChanged();
                            saveTasks(items);
                        }
                    });

                    return cardLayout;
                }
            };

            ListView listView = new ListView(this);
            listView.setAdapter(adapter);
            listView.setDivider(null);
            listView.setDividerHeight(0);
            listView.setBackgroundColor(BACKGROUND_COLOR);

            listView.setOnItemClickListener((AdapterView<?> parent, View view, int position, long id) -> {
                Toast.makeText(MainActivity.this, "✓ " + items.get(position), Toast.LENGTH_SHORT).show();
            });

            addButton.setOnClickListener(v -> {
                playSound(R.raw.add);
                String newTask = taskInput.getText().toString().trim();
                if (!newTask.isEmpty()) {
                    items.add(0, newTask);
                    adapter.notifyDataSetChanged();
                    saveTasks(items);
                    taskInput.setText("");
                    updateEmptyState(items, emptyState, listView);
                } else {
                    Toast.makeText(MainActivity.this, "Please enter a task", Toast.LENGTH_SHORT).show();
                }
            });

            contentContainer.addView(emptyState);
            contentContainer.addView(listView, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));

            root.addView(contentContainer, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));

            setContentView(root);
            updateEmptyState(items, emptyState, listView);

        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void updateEmptyState(ArrayList<String> items, TextView emptyState, View listView) {
        if (items.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
        }
    }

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
                e.printStackTrace();
            }
        }
        return result;
    }

    private void saveTasks(ArrayList<String> items) {
        JSONArray arr = new JSONArray();
        for (String task : items) {
            arr.put(task);
        }
        prefs.edit().putString(TASKS_KEY, arr.toString()).apply();
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    private void playSound(int soundResourceId) {
        try {
            MediaPlayer mp = MediaPlayer.create(this, soundResourceId);
            if (mp != null) {
                mp.setOnCompletionListener(MediaPlayer::release);
                mp.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}