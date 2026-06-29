package com.example.tictactoe5x5;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class ModeSelectActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mode_select);

        CardView btnPvp     = findViewById(R.id.btnPvp);
        CardView btnPvAi    = findViewById(R.id.btnPvAi);
        CardView btnHistory = findViewById(R.id.btnHistory);

        // PvP: hiện dialog nhập tên trước khi vào game
        btnPvp.setOnClickListener(v -> showNameDialog());

        // PvAI: vào thẳng, tên mặc định "Bạn" và "Máy" được xử lý trong MainActivity
        btnPvAi.setOnClickListener(v -> startGame(MainActivity.MODE_PVAI, null, null));

        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
    }

    /** Hiện dialog nhập tên 2 người chơi cho chế độ PvP. */
    private void showNameDialog() {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_player_names, null);

        EditText etX = dialogView.findViewById(R.id.etPlayerX);
        EditText etO = dialogView.findViewById(R.id.etPlayerO);

        // Đọc tên đã lưu lần trước từ SharedPreferences
        android.content.SharedPreferences prefs =
                getSharedPreferences("player_names", MODE_PRIVATE);
        etX.setText(prefs.getString("name_x", ""));
        etO.setText(prefs.getString("name_o", ""));

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)
                .setPositiveButton("Bắt đầu", (dialog, which) -> {
                    String nameX = etX.getText().toString().trim();
                    String nameO = etO.getText().toString().trim();

                    // Tên mặc định nếu để trống
                    if (TextUtils.isEmpty(nameX)) nameX = "Người chơi X";
                    if (TextUtils.isEmpty(nameO)) nameO = "Người chơi O";

                    // Lưu lại tên cho lần sau
                    prefs.edit()
                            .putString("name_x", nameX)
                            .putString("name_o", nameO)
                            .apply();

                    startGame(MainActivity.MODE_PVP, nameX, nameO);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void startGame(int mode, String nameX, String nameO) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(MainActivity.EXTRA_GAME_MODE, mode);
        if (nameX != null) intent.putExtra(MainActivity.EXTRA_NAME_X, nameX);
        if (nameO != null) intent.putExtra(MainActivity.EXTRA_NAME_O, nameO);
        startActivity(intent);
    }
}