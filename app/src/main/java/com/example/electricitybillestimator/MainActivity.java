package com.example.electricitybillestimator;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnits;
    SeekBar seekRebate;
    TextView tvRebateValue, tvTotalCharges, tvFinalCost;
    LinearLayout layoutResult;
    Button btnCalculate, btnHistory, btnAbout;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("⚡ Bill Estimator");

        db = new DatabaseHelper(this);
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekRebate = findViewById(R.id.seekRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        layoutResult = findViewById(R.id.layoutResult);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                tvRebateValue.setText("Rebate: " + progress + "%");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        btnCalculate.setOnClickListener(v -> calculate());
        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        btnAbout.setOnClickListener(v -> startActivity(new Intent(this, AboutActivity.class)));
    }

    private void calculate() {
        String unitsStr = etUnits.getText().toString().trim();

        // Validation
        if (unitsStr.isEmpty()) {
            etUnits.setError("Please enter the number of units used.");
            etUnits.requestFocus();
            return;
        }

        double units = Double.parseDouble(unitsStr);
        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh.");
            etUnits.requestFocus();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        int rebatePercent = seekRebate.getProgress();

        // Block calculation
        double total = 0;
        double remaining = units;

        if (remaining > 0) {
            double block1 = Math.min(remaining, 200);
            total += block1 * 0.218;
            remaining -= block1;
        }
        if (remaining > 0) {
            double block2 = Math.min(remaining, 100);
            total += block2 * 0.334;
            remaining -= block2;
        }
        if (remaining > 0) {
            double block3 = Math.min(remaining, 300);
            total += block3 * 0.516;
            remaining -= block3;
        }
        if (remaining > 0) {
            total += remaining * 0.546;
        }

        double finalCost = total - (total * (rebatePercent / 100.0));

        // Show result
        tvTotalCharges.setText(String.format("RM %.2f", total));
        tvFinalCost.setText(String.format("RM %.2f", finalCost));
        layoutResult.setVisibility(View.VISIBLE);

        // Save to DB
        db.insertRecord(month, units, total, rebatePercent, finalCost);
        Toast.makeText(this, "✅ Saved to database!", Toast.LENGTH_SHORT).show();
    }
}