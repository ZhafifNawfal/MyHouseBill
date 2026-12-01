package com.example.myhousebill;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;


public class MainActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;
    Spinner spinnerMonth;
    EditText edtUnits;
    SeekBar seekRebate;

    TextView txtRebate;
    TextView txtTotal;
    TextView txtFinal;

    LinearLayout layoutResult;

    Button btnCalculate;
    Button btnSave;
    Button btnHistory;
    Button btnAbout;

    double totalCharges = 0;
    double finalCost = 0;

    int units = 0;
    int rebate = 0;

    String selectedMonth = "";

    boolean isCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("MyHouseBill");

        dbHelper = new DatabaseHelper(this);

        // Connect XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        edtUnits = findViewById(R.id.edtUnits);
        seekRebate = findViewById(R.id.seekRebate);

        txtRebate = findViewById(R.id.txtRebate);
        txtTotal = findViewById(R.id.txtTotal);
        txtFinal = findViewById(R.id.txtFinal);

        layoutResult = findViewById(R.id.layoutResult);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        // Month selection
        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        months
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Rebate slider
        seekRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        txtRebate.setText(progress + "%");

                        if (fromUser) {
                            isCalculated = false;
                            layoutResult.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        // Calculate button
        btnCalculate.setOnClickListener(v -> calculateBill());

        // Save button (database will be connected later)
        btnSave.setOnClickListener(v -> {

            if (!isCalculated) {

                Toast.makeText(
                        this,
                        "Please calculate the bill first.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            Bill bill = new Bill(
                    0,
                    selectedMonth,
                    units,
                    totalCharges,
                    rebate,
                    finalCost
            );

            boolean success = dbHelper.insertBill(bill);

            if (success) {

                Toast.makeText(
                        this,
                        "Bill saved successfully!",
                        Toast.LENGTH_LONG
                ).show();

                btnSave.setEnabled(true);
                btnSave.setText("Bill Saved");

            } else {

                Toast.makeText(
                        this,
                        "Failed to save bill.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // Navigation buttons
        btnHistory.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );

            startActivity(intent);
        });

        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });

        // Input changes invalidate old calculation
        edtUnits.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                isCalculated = false;
                layoutResult.setVisibility(View.GONE);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        spinnerMonth.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        isCalculated = false;
                        layoutResult.setVisibility(View.GONE);
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                });
    }

    // Electricity charge calculation
    private double calculateCharges(int units) {

        double total = 0;

        if (units <= 200) {

            total = units * 0.218;

        } else if (units <= 300) {

            total = (200 * 0.218)
                    + ((units - 200) * 0.334);

        } else if (units <= 600) {

            total = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);

        } else {

            total = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        return total;
    }

    // Calculate bill and display result
    private void calculateBill() {

        String input = edtUnits.getText().toString().trim();

        // Check empty input
        if (input.isEmpty()) {

            edtUnits.setError("Please enter electricity units.");
            edtUnits.requestFocus();
            return;
        }

        units = Integer.parseInt(input);

        // Check valid units
        if (units < 1 || units > 1000) {

            edtUnits.setError(
                    "Units must be between 1 and 1000."
            );

            return;
        }

        selectedMonth = spinnerMonth.getSelectedItem().toString();

        rebate = seekRebate.getProgress();

        totalCharges = calculateCharges(units);

        finalCost = totalCharges -
                (totalCharges * rebate / 100.0);

        // Display results
        txtTotal.setText(
                String.format(
                        Locale.getDefault(),
                        "Total Charges: RM %.2f",
                        totalCharges
                )
        );

        txtFinal.setText(
                String.format(
                        Locale.getDefault(),
                        "Final Cost: RM %.2f",
                        finalCost
                )
        );

        layoutResult.setVisibility(View.VISIBLE);

        isCalculated = true;

        Toast.makeText(
                this,
                "Bill calculated successfully!",
                Toast.LENGTH_SHORT
        ).show();
    }
}