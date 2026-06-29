package com.example.tictactoe5x5;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private LinearLayout layoutEmpty; // Đã đổi từ TextView sang LinearLayout cho khớp XML
    private Button btnClear;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        layoutEmpty = findViewById(R.id.tvEmpty);
        btnClear = findViewById(R.id.btnClear);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadHistory();

        btnClear.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Xóa lịch sử")
                        .setMessage("Bạn có chắc muốn xóa toàn bộ lịch sử không?")
                        .setPositiveButton("Xóa", (dialog, which) -> {
                            dbHelper.clearHistory();
                            loadHistory();
                        })
                        .setNegativeButton("Hủy", null)
                        .show()
        );
    }

    private void loadHistory() {
        List<DatabaseHelper.MatchRecord> records = dbHelper.getAllMatches();
        if (records.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
            btnClear.setEnabled(false);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
            btnClear.setEnabled(true);
            recyclerView.setAdapter(new HistoryAdapter(records));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dbHelper.close();
    }
}