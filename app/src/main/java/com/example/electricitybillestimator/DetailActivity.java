package com.example.electricitybillestimator;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnits;
    SeekBar seekRebate;
    TextView tvRebateValue, tvTotalCharges, tvFinalCost;
    Button btnUpdate, btnDelete;
    DatabaseHelper db;
    int recordId;
    String[] months = {"January","February","March","April","May","June",
            "July","August","September","October","November","December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        setTitle("📄 Bill Detail");

        db = new DatabaseHelper(this);
        recordId = getIntent().getIntExtra("record_id", -1);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekRebate = findViewById(R.id.seekRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        BillRecord r = db.getRecord(recordId);
        if (r != null) {
            // Set spinner
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, months);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerMonth.setAdapter(adapter);
            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(r.getMonth())) spinnerMonth.setSelection(i);
            }

            etUnits.setText(String.valueOf(r.getUnits()));
            seekRebate.setProgress((int) r.getRebatePercent());
            tvRebateValue.setText("Rebate: " + (int) r.getRebatePercent() + "%");
            tvTotalCharges.setText(String.format("RM %.2f", r.getTotalCharges()));
            tvFinalCost.setText(String.format("RM %.2f", r.getFinalCost()));
        }

        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                tvRebateValue.setText("Rebate: " + p + "%");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void updateRecord() {
        String unitsStr = etUnits.getText().toString().trim();
        if (unitsStr.isEmpty()) { etUnits.setError("Required"); return; }
        double units = Double.parseDouble(unitsStr);
        if (units < 1 || units > 1000) { etUnits.setError("Must be 1–1000"); return; }

        String month = spinnerMonth.getSelectedItem().toString();
        int rebate = seekRebate.getProgress();
        double total = calculateTotal(units);
        double finalCost = total - (total * rebate / 100.0);

        db.updateRecord(recordId, month, units, total, rebate, finalCost);
        tvTotalCharges.setText(String.format("RM %.2f", total));
        tvFinalCost.setText(String.format("RM %.2f", finalCost));
        Toast.makeText(this, "✅ Record updated!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private double calculateTotal(double units) {
        double total = 0, remaining = units;
        if (remaining > 0) { double b = Math.min(remaining, 200); total += b * 0.218; remaining -= b; }
        if (remaining > 0) { double b = Math.min(remaining, 100); total += b * 0.334; remaining -= b; }
        if (remaining > 0) { double b = Math.min(remaining, 300); total += b * 0.516; remaining -= b; }
        if (remaining > 0) { total += remaining * 0.546; }
        return total;
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (d, w) -> {
                    db.deleteRecord(recordId);
                    Toast.makeText(this, "🗑️ Record deleted.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
