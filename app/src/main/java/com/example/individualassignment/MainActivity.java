package com.example.individualassignment;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnits, etRebate;
    TextView tvTotalCharges, tvFinalCost;
    Button btnCalculate, btnRecords, btnAbout;

    DatabaseHelper databaseHelper;

    int units, rebate;
    double totalCharges, finalCost;
    String selectedMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Original Edge-to-Edge code
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });

        databaseHelper = new DatabaseHelper(this);

        // Connect XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        etRebate = findViewById(R.id.etRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnRecords = findViewById(R.id.btnRecords);
        btnAbout = findViewById(R.id.btnAbout);

        String[] months = {
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerMonth.setAdapter(adapter);

        btnCalculate.setOnClickListener(v -> calculateBill());

        btnRecords.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this, RecordsActivity.class);
            startActivity(intent);
        });

        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });
    }

    private void calculateBill() {

        String unitsInput = etUnits.getText().toString().trim();
        String rebateInput = etRebate.getText().toString().trim();

        if (unitsInput.isEmpty()) {
            etUnits.setError("Please enter electricity units");
            return;
        }

        if (rebateInput.isEmpty()) {
            etRebate.setError("Please enter rebate percentage");
            return;
        }

        try {
            units = Integer.parseInt(unitsInput);
            rebate = Integer.parseInt(rebateInput);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Enter units between 1 and 1000");
            return;
        }

        if (rebate < 0 || rebate > 5) {
            etRebate.setError("Rebate must be between 0% and 5%");
            return;
        }

        selectedMonth = spinnerMonth.getSelectedItem().toString();

        if (units <= 200) {
            totalCharges = units * 0.218;
        } else if (units <= 300) {
            totalCharges = (200 * 0.218)
                    + ((units - 200) * 0.334);
        } else if (units <= 600) {
            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);
        } else {
            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        finalCost = totalCharges
                - (totalCharges * rebate / 100.0);

        tvTotalCharges.setText(String.format(
                Locale.getDefault(), "RM %.2f", totalCharges));

        tvFinalCost.setText(String.format(
                Locale.getDefault(), "RM %.2f", finalCost));

        boolean inserted = databaseHelper.insertBill(
                selectedMonth, units, totalCharges, rebate, finalCost);

        if (inserted) {
            Toast.makeText(this,
                    "Bill calculated and saved successfully!",
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this,
                    "Failed to save bill!",
                    Toast.LENGTH_SHORT).show();
        }
    }
}