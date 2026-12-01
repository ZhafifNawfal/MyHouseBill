package com.example.myhousebill;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditActivity extends AppCompatActivity {

    Spinner spinnerEditMonth;
    EditText edtEditUnits;
    SeekBar seekEditRebate;
    TextView txtEditRebate;

    Button btnUpdate, btnCancel;

    DatabaseHelper dbHelper;

    int billId;
    Bill selectedBill;

    String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit);

        setTitle("MyHouseBill - Edit");

        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        edtEditUnits = findViewById(R.id.edtEditUnits);
        seekEditRebate = findViewById(R.id.seekEditRebate);
        txtEditRebate = findViewById(R.id.txtEditRebate);

        btnUpdate = findViewById(R.id.btnUpdate);
        btnCancel = findViewById(R.id.btnCancel);

        dbHelper = new DatabaseHelper(this);

        // Setup month spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerEditMonth.setAdapter(adapter);

        // Receive bill ID
        billId = getIntent().getIntExtra("BILL_ID", -1);

        selectedBill = dbHelper.getBillById(billId);

        if (selectedBill == null) {
            Toast.makeText(this,
                    "Bill not found.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Display existing data
        spinnerEditMonth.setSelection(
                java.util.Arrays.asList(months)
                        .indexOf(selectedBill.getMonth())
        );

        edtEditUnits.setText(
                String.valueOf(selectedBill.getUnits())
        );

        seekEditRebate.setProgress(
                (int) selectedBill.getRebate()
        );

        txtEditRebate.setText(
                "Rebate: " + seekEditRebate.getProgress() + "%"
        );

        // Rebate slider
        seekEditRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        txtEditRebate.setText(
                                "Rebate: " + progress + "%"
                        );
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        btnUpdate.setOnClickListener(v -> updateBill());

        btnCancel.setOnClickListener(v -> finish());
    }

    private double calculateCharges(int units) {

        if (units <= 200) {
            return units * 0.218;
        }

        if (units <= 300) {
            return (200 * 0.218)
                    + ((units - 200) * 0.334);
        }

        if (units <= 600) {
            return (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);
        }

        return (200 * 0.218)
                + (100 * 0.334)
                + (300 * 0.516)
                + ((units - 600) * 0.546);
    }

    private void updateBill() {

        String input = edtEditUnits.getText().toString().trim();

        if (input.isEmpty()) {
            edtEditUnits.setError("Please enter electricity units.");
            edtEditUnits.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            edtEditUnits.setError("Please enter a valid number.");
            return;
        }

        if (units < 1 || units > 1000) {
            edtEditUnits.setError(
                    "Units must be between 1 and 1000."
            );
            return;
        }

        String month = spinnerEditMonth.getSelectedItem().toString();

        double rebate = seekEditRebate.getProgress();

        double total = calculateCharges(units);

        double finalCost = total - (total * rebate / 100.0);

        Bill updatedBill = new Bill(
                billId,
                month,
                units,
                total,
                rebate,
                finalCost
        );

        boolean success = dbHelper.updateBill(updatedBill);

        if (success) {

            Toast.makeText(
                    this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Failed to update bill.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}