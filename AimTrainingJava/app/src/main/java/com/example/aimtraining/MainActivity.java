package com.example.aimtraining;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

public class MainActivity extends Activity {
    private AimTrainingView trainingView;
    private TextView smoothLabel, fovLabel, scoreText, statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        trainingView = findViewById(R.id.trainingView);
        smoothLabel = findViewById(R.id.smoothLabel);
        fovLabel = findViewById(R.id.fovLabel);
        scoreText = findViewById(R.id.scoreText);
        statusText = findViewById(R.id.statusText);

        Switch aimSwitch = findViewById(R.id.aimSwitch);
        Switch headSwitch = findViewById(R.id.headSwitch);
        SeekBar smoothSeek = findViewById(R.id.smoothSeek);
        SeekBar fovSeek = findViewById(R.id.fovSeek);
        Button resetButton = findViewById(R.id.resetButton);

        aimSwitch.setOnCheckedChangeListener((button, checked) -> {
            trainingView.setAimAssistEnabled(checked);
            statusText.setText(checked ? "● PRACTICE ON" : "● MANUAL");
            statusText.setTextColor(checked ? 0xFF39E58C : 0xFFFFC857);
        });

        headSwitch.setOnCheckedChangeListener((button, checked) ->
                trainingView.setHeadOnly(checked));

        smoothSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                smoothLabel.setText("Aim Smoothness: " + progress + "%");
                trainingView.setSmoothness(progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        fovSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int value = 20 + progress;
                fovLabel.setText("Practice FOV: " + value);
                trainingView.setPracticeFov(value);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        trainingView.setOnScoreChangedListener(hits ->
                scoreText.setText("HITS " + hits));

        resetButton.setOnClickListener(v -> {
            trainingView.resetTraining();
            scoreText.setText("HITS 0");
            aimSwitch.setChecked(true);
            headSwitch.setChecked(false);
            smoothSeek.setProgress(50);
            fovSeek.setProgress(55);
        });
    }

    @Override protected void onPause() {
        super.onPause();
        if (trainingView != null) trainingView.pause();
    }

    @Override protected void onResume() {
        super.onResume();
        if (trainingView != null) trainingView.resume();
    }
}
