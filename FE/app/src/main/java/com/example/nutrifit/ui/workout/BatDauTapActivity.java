package com.example.nutrifit.ui.workout;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.nutrifit.R;
import com.google.android.material.button.MaterialButton;
import java.util.Locale;

public class BatDauTapActivity extends AppCompatActivity {

    private TextView tvTimer, tvBaiTapName;
    private ProgressBar timerProgress;
    private CountDownTimer countDownTimer;
    private long timeLeftInMillis = 45000; // 45 giây

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.bat_dau_bai_tap);

        tvTimer = findViewById(R.id.tvTimer);
        tvBaiTapName = findViewById(R.id.tvBaiTapName);
        timerProgress = findViewById(R.id.timerProgress);
        MaterialButton btnHoanThanh = findViewById(R.id.btnHoanThanh);

        // Lấy tên bài tập từ Intent
        String workoutName = getIntent().getStringExtra("WORKOUT_NAME");
        if (workoutName != null) {
            tvBaiTapName.setText(workoutName);
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        startTimer();

        btnHoanThanh.setOnClickListener(v -> {
            Toast.makeText(this, "Tuyệt vời! Bạn đã hoàn thành hiệp này.", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateCountDownText();
            }

            @Override
            public void onFinish() {
                tvTimer.setText("00:00");
                if (timerProgress != null) timerProgress.setProgress(0);
                Toast.makeText(BatDauTapActivity.this, "Hết giờ! Nghỉ ngơi chút nhé.", Toast.LENGTH_SHORT).show();
            }
        }.start();
    }

    private void updateCountDownText() {
        int seconds = (int) (timeLeftInMillis / 1000);
        String timeLeftFormatted = String.format(Locale.getDefault(), "00:%02d", seconds);
        tvTimer.setText(timeLeftFormatted);
        if (timerProgress != null) {
            timerProgress.setProgress(seconds);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
