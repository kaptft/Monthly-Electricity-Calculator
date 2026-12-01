package com.example.individualassignment;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillDetailsActivity extends AppCompatActivity {

    EditText etDetailMonth;
    EditText etDetailUnits;
    EditText etDetailRebate;

    TextView tvDetailTotal;
    TextView tvDetailFinal;

    Button btnUpdateBill;
    Button btnDeleteBill;

    DatabaseHelper databaseHelper;

    int billId;

    double totalCharges;
    double finalCost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        databaseHelper = new DatabaseHelper(this);

        // Connect XML components
        etDetailMonth = findViewById(R.id.etDetailMonth);
        etDetailUnits = findViewById(R.id.etDetailUnits);
        etDetailRebate = findViewById(R.id.etDetailRebate);

        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);

        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);

        // Get selected bill ID
        billId = getIntent().getIntExtra("BILL_ID", -1);

        if (billId == -1) {
            Toast.makeText(this,
                    "Invalid bill record",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadBillDetails();

        btnUpdateBill.setOnClickListener(v -> updateBill());

        btnDeleteBill.setOnClickListener(v -> confirmDelete());
    }

    // Load selected bill
    private void loadBillDetails() {

        Cursor cursor = databaseHelper.getBillById(billId);

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(1);
                int units = cursor.getInt(2);
                double total = cursor.getDouble(3);
                int rebate = cursor.getInt(4);
                double finalAmount = cursor.getDouble(5);

                etDetailMonth.setText(month);
                etDetailUnits.setText(String.valueOf(units));
                etDetailRebate.setText(String.valueOf(rebate));

                tvDetailTotal.setText(String.format(
                        Locale.getDefault(), "RM %.2f", total));

                tvDetailFinal.setText(String.format(
                        Locale.getDefault(), "RM %.2f", finalAmount));

            } else {

                Toast.makeText(this,
                        "Bill record not found",
                        Toast.LENGTH_SHORT).show();

                finish();
            }

            cursor.close();

        } else {

            Toast.makeText(this,
                    "Unable to load bill details",
                    Toast.LENGTH_SHORT).show();

            finish();
        }
    }

    // Calculate electricity charges
    private double calculateCharges(int units) {

        if (units <= 200) {
            return units * 0.218;

        } else if (units <= 300) {
            return (200 * 0.218)
                    + ((units - 200) * 0.334);

        } else if (units <= 600) {
            return (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);

        } else {
            return (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }
    }

    // Update bill
    private void updateBill() {

        String month = etDetailMonth.getText().toString().trim();
        String unitsInput = etDetailUnits.getText().toString().trim();
        String rebateInput = etDetailRebate.getText().toString().trim();

        if (month.isEmpty()) {
            etDetailMonth.setError("Enter month");
            return;
        }

        if (unitsInput.isEmpty()) {
            etDetailUnits.setError("Enter electricity units");
            return;
        }

        if (rebateInput.isEmpty()) {
            etDetailRebate.setError("Enter rebate");
            return;
        }

        int units;
        int rebate;

        try {
            units = Integer.parseInt(unitsInput);
            rebate = Integer.parseInt(rebateInput);

        } catch (NumberFormatException e) {

            Toast.makeText(this,
                    "Enter valid numbers",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (units < 1 || units > 1000) {
            etDetailUnits.setError("Units must be 1 to 1000");
            return;
        }

        if (rebate < 0 || rebate > 5) {
            etDetailRebate.setError("Rebate must be 0 to 5");
            return;
        }

        totalCharges = calculateCharges(units);

        finalCost = totalCharges
                - (totalCharges * rebate / 100.0);

        boolean updated = databaseHelper.updateBill(
                billId,
                month,
                units,
                totalCharges,
                rebate,
                finalCost
        );

        if (updated) {

            tvDetailTotal.setText(String.format(
                    Locale.getDefault(), "RM %.2f", totalCharges));

            tvDetailFinal.setText(String.format(
                    Locale.getDefault(), "RM %.2f", finalCost));

            Toast.makeText(this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT).show();

        } else {

            Toast.makeText(this,
                    "Failed to update bill!",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Confirm before deleting
    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill?")

                .setPositiveButton("Yes", (dialog, which) -> {

                    boolean deleted =
                            databaseHelper.deleteBill(billId);

                    if (deleted) {

                        Toast.makeText(this,
                                "Bill deleted successfully!",
                                Toast.LENGTH_SHORT).show();

                        finish();

                    } else {

                        Toast.makeText(this,
                                "Failed to delete bill!",
                                Toast.LENGTH_SHORT).show();
                    }
                })

                .setNegativeButton("No", null)
                .show();
    }
}
