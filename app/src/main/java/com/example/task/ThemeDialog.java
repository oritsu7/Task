package com.example.task;

import android.app.Activity;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class ThemeDialog extends Activity {
    private ThemeManager themeManager;

    private EditText titleBgInput;
    private EditText appBgInput;
    private EditText textPrimaryInput;
    private EditText textSecondaryInput;
    private EditText surfaceInput;
    private EditText surfaceLightInput;
    private EditText svgIconInput;
    private EditText statusBarInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        themeManager = new ThemeManager(this);
        ThemeManager.Theme currentTheme = themeManager.getCurrentTheme();

        // Set status bar color
        getWindow().setStatusBarColor(currentTheme.statusBarColor);

        // Main container
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0F0F1E);

        // Header with back button and title
        LinearLayout headerLayout = new LinearLayout(this);
        headerLayout.setOrientation(LinearLayout.HORIZONTAL);
        headerLayout.setBackgroundColor(currentTheme.titleBg);
        headerLayout.setPadding(dp(16), dp(16), dp(16), dp(16));
        headerLayout.setGravity(Gravity.CENTER_VERTICAL);

        ImageView backButton = new ImageView(this);
        backButton.setImageResource(R.drawable.back96);
        backButton.setColorFilter(currentTheme.svgIconColor);
        backButton.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(dp(48), dp(48));
        backButton.setOnClickListener(v -> finish());
        headerLayout.addView(backButton, backParams);

        TextView title = new TextView(this);
        title.setText("Customize Theme");
        title.setTextColor(currentTheme.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(dp(16), 0, 0, 0);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
        headerLayout.addView(title, titleParams);

        root.addView(headerLayout);

        // ScrollView for input fields
        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1.0f));

        LinearLayout fieldsContainer = new LinearLayout(this);
        fieldsContainer.setOrientation(LinearLayout.VERTICAL);
        fieldsContainer.setPadding(dp(16), dp(12), dp(16), dp(12));

        // Create input fields
        titleBgInput = createColorInput(fieldsContainer, "Title Background", themeManager.colorToHex(currentTheme.titleBg));
        appBgInput = createColorInput(fieldsContainer, "App Background", themeManager.colorToHex(currentTheme.appBg));
        textPrimaryInput = createColorInput(fieldsContainer, "Text Primary", themeManager.colorToHex(currentTheme.textPrimary));
        textSecondaryInput = createColorInput(fieldsContainer, "Text Secondary", themeManager.colorToHex(currentTheme.textSecondary));
        surfaceInput = createColorInput(fieldsContainer, "Entry Box", themeManager.colorToHex(currentTheme.surfaceColor));
        surfaceLightInput = createColorInput(fieldsContainer, "Task Box", themeManager.colorToHex(currentTheme.surfaceLight));
        svgIconInput = createColorInput(fieldsContainer, "SVG Icons (Add/Done)", themeManager.colorToHex(currentTheme.svgIconColor));
        statusBarInput = createColorInput(fieldsContainer, "Status Bar", themeManager.colorToHex(currentTheme.statusBarColor));

        scrollView.addView(fieldsContainer);
        root.addView(scrollView);

        // Bottom button container
        LinearLayout bottomContainer = new LinearLayout(this);
        bottomContainer.setOrientation(LinearLayout.HORIZONTAL);
        bottomContainer.setBackgroundColor(0xFF1A1A2E);
        bottomContainer.setPadding(dp(16), dp(12), dp(16), dp(12));
        bottomContainer.setGravity(Gravity.CENTER);

        // Reset button
        TextView resetBtn = createButton("Reset", () -> resetToDefaults());
        LinearLayout.LayoutParams resetParams = new LinearLayout.LayoutParams(dp(100), dp(44));
        resetParams.setMarginEnd(dp(12));
        bottomContainer.addView(resetBtn, resetParams);

        // Save button
        TextView saveBtn = createButton("Save", () -> saveColors());
        bottomContainer.addView(saveBtn, new LinearLayout.LayoutParams(dp(100), dp(44)));

        root.addView(bottomContainer);

        setContentView(root);
    }

    private EditText createColorInput(LinearLayout parent, String label, String initialValue) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextColor(0xFFB0B0C0);
        labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(dp(130), LinearLayout.LayoutParams.WRAP_CONTENT);
        row.addView(labelView, labelParams);

        EditText input = new EditText(this);
        input.setText(initialValue);
        input.setHint("RRGGBB");
        input.setHintTextColor(0xFF666666);
        input.setTextColor(0xFFFFFFFF);
        input.setBackgroundColor(0xFF252545);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        input.setPadding(dp(12), dp(8), dp(12), dp(8));
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
        row.addView(input, inputParams);

        parent.addView(row);
        return input;
    }

    private TextView createButton(String text, Runnable onClickListener) {
        TextView button = new TextView(this);
        button.setText(text);
        button.setTextColor(0xFF6366F1);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        button.setGravity(Gravity.CENTER);
        button.setBackgroundColor(0xFF0F0F1E);
        button.setPadding(dp(16), dp(10), dp(16), dp(10));
        button.setOnClickListener(v -> onClickListener.run());
        return button;
    }

    private void saveColors() {
        boolean allValid = true;

        allValid &= updateColor(titleBgInput, "Title Background", (hex) -> themeManager.setTitleBackgroundColor(hex));
        allValid &= updateColor(appBgInput, "App Background", (hex) -> themeManager.setAppBackgroundColor(hex));
        allValid &= updateColor(textPrimaryInput, "Text Primary", (hex) -> themeManager.setTextPrimaryColor(hex));
        allValid &= updateColor(textSecondaryInput, "Text Secondary", (hex) -> themeManager.setTextSecondaryColor(hex));
        allValid &= updateColor(surfaceInput, "Entry Box", (hex) -> themeManager.setSurfaceColor(hex));
        allValid &= updateColor(surfaceLightInput, "Task Box", (hex) -> themeManager.setSurfaceLightColor(hex));
        allValid &= updateColor(svgIconInput, "SVG Icons", (hex) -> themeManager.setSvgIconColor(hex));
        allValid &= updateColor(statusBarInput, "Status Bar", (hex) -> themeManager.setStatusBarColor(hex));

        if (allValid) {
            Toast.makeText(this, "Theme saved!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Invalid hex color(s)", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetToDefaults() {
        themeManager.resetToDefaults();
        Toast.makeText(this, "Theme reset to defaults!", Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }

    private boolean updateColor(EditText input, String fieldName, java.util.function.Function<String, Boolean> setter) {
        String hexColor = input.getText().toString().trim().toUpperCase();
        if (!setter.apply(hexColor)) {
            Toast.makeText(this, "Invalid: " + fieldName, Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }
}
