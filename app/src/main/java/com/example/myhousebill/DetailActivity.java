package com.example.myhousebill;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    TextView txtMonth, txtUnits, txtTotal;
    TextView txtRebate, txtFinal;

    Button btnEdit, btnDelete, btnBack;

    DatabaseHelper dbHelper;

    int billId;
    Bill selectedBill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        setTitle("MyHouseBill - Details");

        // Connect XML
        txtMonth = findViewById(R.id.txtMonth);
        txtUnits = findViewById(R.id.txtUnits);
        txtTotal = findViewById(R.id.txtTotal);
        txtRebate = findViewById(R.id.txtRebate);
        txtFinal = findViewById(R.id.txtFinal);

        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);

        dbHelper = new DatabaseHelper(this);

        // Receive bill ID
        billId = getIntent().getIntExtra("BILL_ID", -1);

        if (billId == -1) {
            Toast.makeText(this,
                    "Invalid bill record.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadBillDetails();

        // Edit button
        btnEdit.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DetailActivity.this,
                    EditActivity.class
            );

            intent.putExtra("BILL_ID", billId);

            startActivity(intent);
        });

        // Delete button
        btnDelete.setOnClickListener(v -> confirmDelete());

        // Back button
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadBillDetails() {

        selectedBill = dbHelper.getBillById(billId);

        if (selectedBill == null) {
            Toast.makeText(this,
                    "Bill not found.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtMonth.setText(selectedBill.getMonth());

        txtUnits.setText(
                selectedBill.getUnits() + " kWh"
        );

        txtTotal.setText(
                String.format(Locale.getDefault(),
                        "RM %.2f",
                        selectedBill.getTotalCharges())
        );

        txtRebate.setText(
                String.format(Locale.getDefault(),
                        "%.0f%%",
                        selectedBill.getRebate())
        );

        txtFinal.setText(
                String.format(Locale.getDefault(),
                        "RM %.2f",
                        selectedBill.getFinalCost())
        );
    }

    // Confirmation before deleting
    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage(
                        "Are you sure you want to delete this bill?"
                )
                .setPositiveButton("Yes", (dialog, which) -> {

                    boolean success =
                            dbHelper.deleteBill(billId);

                    if (success) {

                        Toast.makeText(
                                this,
                                "Bill deleted successfully!",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();

                    } else {

                        Toast.makeText(
                                this,
                                "Failed to delete bill.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null && billId != -1) {
            loadBillDetails();
        }
    }
}