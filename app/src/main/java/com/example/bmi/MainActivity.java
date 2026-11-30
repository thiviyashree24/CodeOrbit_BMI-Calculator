package com.example.bmi;
import android.os.Bundle;
import android.content.Context;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private EditText etAge, etHeightCm, etWeight;
    private android.widget.RadioGroup rgGender;
    private TextView tvBMIResult, tvBMICategory, tvHealthTip;
    private Button btnCalculate, btnReset;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );
                    return insets;
                });
        initializeViews();
        btnCalculate.setOnClickListener(v -> calculateBMI());
        btnReset.setOnClickListener(v -> resetForm());
    }
    private void initializeViews() {
        rgGender = findViewById(R.id.rgGender);
        etAge = findViewById(R.id.etAge);
        etHeightCm = findViewById(R.id.etHeightCm);
        etWeight = findViewById(R.id.etWeight);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);
        tvBMIResult = findViewById(R.id.tvBMIResult);
        tvBMICategory = findViewById(R.id.tvBMICategory);
        tvHealthTip = findViewById(R.id.tvHealthTip);
    }
    private void calculateBMI() {
        if (rgGender.getCheckedRadioButtonId() == -1) {
            showInputError("Please select your gender");
            rgGender.requestFocus();
            return;
        }
        int selectedGenderId = rgGender.getCheckedRadioButtonId();
        android.widget.RadioButton selectedGender =
                findViewById(selectedGenderId);
        String gender = selectedGender.getText().toString();
        String ageText = etAge.getText().toString().trim();
        String heightText = etHeightCm.getText().toString().trim();
        String weightText = etWeight.getText().toString().trim();
        if (ageText.isEmpty()) {
            etAge.setError("Please enter your age");
            etAge.requestFocus();
            return;
        }
        if (heightText.isEmpty()) {
            etHeightCm.setError("Please enter your height");
            etHeightCm.requestFocus();
            return;
        }
        if (weightText.isEmpty()) {
            etWeight.setError("Please enter your weight");
            etWeight.requestFocus();
            return;
        }
        final int age;
        final double height;
        final double weight;
        try {
            age = Integer.parseInt(ageText);
            height = Double.parseDouble(heightText.replace(',', '.'));
            weight = Double.parseDouble(weightText.replace(',', '.'));
        } catch (NumberFormatException e) {
            showInputError("Please enter valid numbers");
            return;
        }
        if (age < 1 || age > 120) {
            etAge.setError("Enter an age between 1 and 120");
            etAge.requestFocus();
            return;
        }
        if (!Double.isFinite(height) || height <= 0) {
            etHeightCm.setError("Enter a valid height");
            etHeightCm.requestFocus();
            return;
        }
        if (!Double.isFinite(weight) || weight <= 0) {
            etWeight.setError("Enter a valid weight");
            etWeight.requestFocus();
            return;
        }
        double heightInMeters = height / 100.0;
        double bmi = weight / (heightInMeters * heightInMeters);
        if (!Double.isFinite(bmi)) {
            showInputError("Please check your measurements");
            return;
        }
        hideKeyboard();
        tvBMIResult.setText(String.format(Locale.US, "%.1f", bmi));
        if (age < 20) {
            tvBMICategory.setText("Age-specific assessment needed");
            tvHealthTip.setText(
                    "For people under 20, BMI is interpreted using " +
                    "age- and sex-specific growth charts. " +
                    "Please consult a healthcare professional."
            );
            tvBMICategory.setTextColor(
                    android.graphics.Color.parseColor("#477FA6"));
        } else if (bmi < 18.5) {
            tvBMICategory.setText("Underweight");
            tvHealthTip.setText(
                    "Consider discussing your nutritional needs " +
                    "with a healthcare professional."
            );
            tvBMICategory.setTextColor(
                    android.graphics.Color.parseColor("#78BDEB"));
        } else if (bmi < 25) {
            tvBMICategory.setText("Healthy Weight");
            tvHealthTip.setText(
                    "Keep following balanced eating habits " +
                    "and regular physical activity."
            );
            tvBMICategory.setTextColor(
                    android.graphics.Color.parseColor("#63A98C"));
        } else if (bmi < 30) {
            tvBMICategory.setText("Overweight");
            tvHealthTip.setText(
                    "Consider discussing healthy lifestyle " +
                    "goals with a healthcare professional."
            );
            tvBMICategory.setTextColor(
                    android.graphics.Color.parseColor("#E8A45F"));
        } else {
            tvBMICategory.setText("Obesity");
            tvHealthTip.setText(
                    "A healthcare professional can help you " +
                    "understand your results and discuss next steps."
            );
            tvBMICategory.setTextColor(
                    android.graphics.Color.parseColor("#E58A9E"));
        }
    }
    private void showBMIResultPopup(double bmi, int age) {
        String category = tvBMICategory.getText().toString();
        String advice = tvHealthTip.getText().toString();
        String result = String.format(Locale.US, "%.1f", bmi);
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("â˜ï¸ Your BMI Result")
                .setMessage(
                        "Your BMI: " + result +
                                "\n\n" + category +
                                "\n\n" + advice
                )
                .setPositiveButton("Close", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }
    private void showInputError(String message) {
        android.widget.Toast.makeText(
                this,
                message,
                android.widget.Toast.LENGTH_SHORT
        ).show();
    }
    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager imm =
                    (InputMethodManager) getSystemService(
                            Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
            view.clearFocus();
        }
    }
    private void resetForm() {
        rgGender.clearCheck();
        etAge.setText("");
        etHeightCm.setText("");
        etWeight.setText("");
        etAge.setError(null);
        etHeightCm.setError(null);
        etWeight.setError(null);
        tvBMIResult.setText("--");
        tvBMICategory.setText("Your result will appear here");
        tvBMICategory.setTextColor(
                android.graphics.Color.parseColor("#F09AB6"));
        tvHealthTip.setText(
                "Enter your details to discover your BMI."
        );
        etAge.requestFocus();
    }
}


