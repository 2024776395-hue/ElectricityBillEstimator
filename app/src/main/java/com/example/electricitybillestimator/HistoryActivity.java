package com.example.electricitybillestimator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    ListView listView;
    DatabaseHelper db;
    List<BillRecord> records;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        setTitle("📋 Bill History");

        db = new DatabaseHelper(this);
        listView = findViewById(R.id.listViewBills);
        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData(); // Refresh after edit/delete
    }

    private void loadData() {
        records = db.getAllRecords();

        if (records.isEmpty()) {
            Toast.makeText(this, "No records yet. Calculate a bill first.", Toast.LENGTH_LONG).show();
        }

        SimpleAdapter adapter = new SimpleAdapter(this,
                getListData(),
                R.layout.list_item,
                new String[]{"month", "final"},
                new int[]{R.id.tvItemMonth, R.id.tvItemFinalCost});

        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            BillRecord r = records.get(position);
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("record_id", r.getId());
            startActivity(intent);
        });
    }

    private List<java.util.HashMap<String, String>> getListData() {
        List<java.util.HashMap<String, String>> list = new ArrayList<>();
        for (BillRecord r : records) {
            java.util.HashMap<String, String> map = new java.util.HashMap<>();
            map.put("month", r.getMonth());
            map.put("final", String.format("RM %.2f", r.getFinalCost()));
            list.add(map);
        }
        return list;
    }
}
