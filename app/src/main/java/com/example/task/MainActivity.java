package com.example.task;

import android.content.Intent;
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
    private ThemeManager themeManager;
    private ThemeManager.Theme currentTheme;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            themeManager = new ThemeManager(this);
            currentTheme = themeManager.getCurrentTheme();

            // Set status bar color
            getWindow().setStatusBarColor(currentTheme.statusBarColor);

            LinearLayout root = new LinearLayout(this);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(currentTheme.appBg);

            // Header with theme icon
            LinearLayout headerContainer = new LinearLayout(this);
            headerContainer.setOrientation(LinearLayout.HORIZONTAL);
            headerContainer.setBackgroundColor(currentTheme.titleBg);
            headerContainer.setPadding(dp(24), dp(32), dp(24), dp(24));
            headerContainer.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout textContainer = new LinearLayout(this);
            textContainer.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);

            TextView title = new TextView(this);
            title.setText("Task");
            title.setTextColor(currentTheme.textPrimary);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 32);
            title.setTypeface(null, android.graphics.Typeface.BOLD);
            textContainer.addView(title);

            TextView subtitle = new TextView(this);
            subtitle.setText("Stay organized and productive");
            subtitle.setTextColor(currentTheme.textPrimary);
            subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            subtitle.setPadding(0, dp(8), 0, 0);
            textContainer.addView(subtitle);

            headerContainer.addView(textContainer, textParams);

            // Theme icon button
            ImageView themeButton = new ImageView(this);
            themeButton.setImageResource(R.drawable.setting96);
            themeButton.setColorFilter(currentTheme.svgIconColor);
            themeButton.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            LinearLayout.LayoutParams themeParams = new LinearLayout.LayoutParams(dp(48), dp(48));
            themeParams.setMarginStart(dp(12));
            headerContainer.addView(themeButton, themeParams);

            root.addView(headerContainer);

            // Content Container
            LinearLayout contentContainer = new LinearLayout(this);
            contentContainer.setOrientation(LinearLayout.VERTICAL);
            contentContainer.setPadding(dp(16), dp(20), dp(16), dp(16));

            // Input Section
            LinearLayout inputLayout = new LinearLayout(this);
            inputLayout.setOrientation(LinearLayout.HORIZONTAL);
            inputLayout.setBackgroundColor(currentTheme.surfaceColor);
            inputLayout.setPadding(dp(16), dp(12), dp(12), dp(12));
            inputLayout.setGravity(Gravity.CENTER_VERTICAL);

            EditText taskInput = new EditText(this);
            taskInput.setHint("What needs to be done?");
            taskInput.setHintTextColor(currentTheme.textSecondary);
            taskInput.setTextColor(currentTheme.textPrimary);
            taskInput.setBackgroundColor(currentTheme.surfaceColor);
            taskInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            taskInput.setPadding(dp(16), dp(16), dp(12), dp(16));
            LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            inputLayout.addView(taskInput, inputParams);

            ImageView addButton = new ImageView(this);
            addButton.setImageResource(R.drawable.add96);
            addButton.setColorFilter(currentTheme.svgIconColor);
            addButton.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(dp(56), dp(56));
            buttonParams.gravity = Gravity.CENTER_VERTICAL;
            buttonParams.setMarginEnd(dp(4));
            inputLayout.addView(addButton, buttonParams);

            contentContainer.addView(inputLayout);

            ArrayList<String> items = loadTasks();

            TextView emptyState = new TextView(this);
            emptyState.setText("No tasks yet.\nAdd one to get started!");
            emptyState.setTextColor(currentTheme.textSecondary);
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
                        cardLayout.setBackgroundColor(currentTheme.surfaceLight);
                        cardLayout.setPadding(dp(16), dp(16), dp(16), dp(16));
                        cardLayout.setGravity(Gravity.CENTER_VERTICAL);

                        taskText = new TextView(MainActivity.this);
                        taskText.setTextColor(currentTheme.textPrimary);
                        taskText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
                        cardLayout.addView(taskText, textParams);

                        deleteBtn = new ImageView(MainActivity.this);
                        deleteBtn.setImageResource(R.drawable.done96);
                        deleteBtn.setColorFilter(currentTheme.svgIconColor);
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
            listView.setBackgroundColor(currentTheme.appBg);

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

            // Theme button click listener
            themeButton.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ThemeDialog.class);
                startActivityForResult(intent, 1);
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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            // Theme changed, recreate activity to apply new colors
            recreate();
        }
    }

    private void refreshTheme(LinearLayout root, LinearLayout headerContainer, LinearLayout contentContainer,
                              LinearLayout inputLayout, TextView emptyState, ListView listView, ArrayAdapter adapter) {
        // Update status bar color
        getWindow().setStatusBarColor(currentTheme.statusBarColor);

        // Update root background
        root.setBackgroundColor(currentTheme.appBg);

        // Update header background and text colors
        headerContainer.setBackgroundColor(currentTheme.titleBg);
        for (int i = 0; i < headerContainer.getChildCount(); i++) {
            View child = headerContainer.getChildAt(i);
            if (child instanceof LinearLayout) {
                LinearLayout textContainer = (LinearLayout) child;
                for (int j = 0; j < textContainer.getChildCount(); j++) {
                    View textChild = textContainer.getChildAt(j);
                    if (textChild instanceof TextView) {
                        ((TextView) textChild).setTextColor(currentTheme.textPrimary);
                    }
                }
            } else if (child instanceof ImageView) {
                ((ImageView) child).setColorFilter(currentTheme.svgIconColor);
            }
        }

        // Update content container background
        contentContainer.setBackgroundColor(currentTheme.appBg);

        // Update input layout background
        inputLayout.setBackgroundColor(currentTheme.surfaceColor);
        for (int i = 0; i < inputLayout.getChildCount(); i++) {
            View child = inputLayout.getChildAt(i);
            if (child instanceof EditText) {
                ((EditText) child).setHintTextColor(currentTheme.textSecondary);
                ((EditText) child).setTextColor(currentTheme.textPrimary);
                ((EditText) child).setBackgroundColor(currentTheme.surfaceColor);
            } else if (child instanceof ImageView) {
                ((ImageView) child).setColorFilter(currentTheme.svgIconColor);
            }
        }

        // Update empty state text color
        emptyState.setTextColor(currentTheme.textSecondary);

        // Update list view background
        listView.setBackgroundColor(currentTheme.appBg);

        // Notify adapter to refresh task cards
        adapter.notifyDataSetChanged();
    }
}