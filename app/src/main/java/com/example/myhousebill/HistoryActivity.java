package com.example.myhousebill;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    TextView txtEmpty;
    Button btnBack;

    DatabaseHelper dbHelper;

    ArrayList<Bill> billList;
    ArrayList<String> displayList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        setTitle("MyHouseBill - History");

        listViewBills = findViewById(R.id.listViewBills);
        txtEmpty = findViewById(R.id.txtEmpty);
        btnBack = findViewById(R.id.btnBack);

        dbHelper = new DatabaseHelper(this);

        btnBack.setOnClickListener(v -> finish());

        loadBills();

        // Click an item to view its details
        listViewBills.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Bill selectedBill = billList.get(position);

                    Intent intent = new Intent(
                            HistoryActivity.this,
                            DetailActivity.class
                    );

                    intent.putExtra(
                            "BILL_ID",
                            selectedBill.getId()
                    );

                    startActivity(intent);
                }
        );
    }

    private void loadBills() {

        billList = dbHelper.getAllBills();

        displayList = new ArrayList<>();

        for (Bill bill : billList) {

            String item = String.format(
                    Locale.getDefault(),
                    "%s                    RM %.2f",
                    bill.getMonth(),
                    bill.getFinalCost()
            );

            displayList.add(item);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayList
        );

        listViewBills.setAdapter(adapter);

        // Display empty message if no records
        if (billList.isEmpty()) {

            txtEmpty.setVisibility(View.VISIBLE);
            listViewBills.setVisibility(View.GONE);

        } else {

            txtEmpty.setVisibility(View.GONE);
            listViewBills.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null) {
            loadBills();
        }
    }
}