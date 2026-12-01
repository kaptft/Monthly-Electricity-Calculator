package com.example.individualassignment;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class RecordsActivity extends AppCompatActivity {

    ListView listViewRecords;

    DatabaseHelper databaseHelper;

    ArrayList<String> recordsList;
    ArrayList<Integer> recordIds;

    @Override
    protected void onResume() {
        super.onResume();
        displayRecords();
    }

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);

        listViewRecords = findViewById(R.id.listViewRecords);

        databaseHelper = new DatabaseHelper(this);

        recordsList = new ArrayList<>();
        recordIds = new ArrayList<>();

        displayRecords();
    }

    private void displayRecords() {

        recordsList.clear();
        recordIds.clear();

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor.getCount() == 0) {

            Toast.makeText(
                    this,
                    "No bill records found",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            while (cursor.moveToNext()) {

                int id = cursor.getInt(0);
                String month = cursor.getString(1);
                double finalCost = cursor.getDouble(5);

                recordIds.add(id);

                String record = String.format(
                        Locale.getDefault(),
                        "%s          RM %.2f",
                        month,
                        finalCost
                );

                recordsList.add(record);
            }
        }

        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                recordsList
        );

        listViewRecords.setAdapter(adapter);

        // Open Bill Details
        listViewRecords.setOnItemClickListener(
                (parent, view, position, id) -> {

                    int selectedId = recordIds.get(position);

                    Intent intent = new Intent(
                            RecordsActivity.this,
                            BillDetailsActivity.class
                    );

                    intent.putExtra("BILL_ID", selectedId);

                    startActivity(intent);
                }
        );
    }
}

