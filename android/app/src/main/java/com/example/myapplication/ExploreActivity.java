package com.example.myapplication;

import android.os.Bundle;
import android.content.Intent;
import android.widget.TextView;
import android.widget.ImageView;
import android.graphics.Color;
import android.content.Intent;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class ExploreActivity extends AppCompatActivity {

    private TextView btnFavMilo, btnFavLuna, btnFavBuddy;
    private TextView btnFavCoco, btnFavBruno, btnFavMochi;

    private boolean miloFavourite = false;
    private boolean lunaFavourite = false;
    private boolean buddyFavourite = false;
    private boolean cocoFavourite = false;
    private boolean brunoFavourite = false;
    private boolean mochiFavourite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explore);

        // Open Report Form
        TextView btnReportNow = findViewById(R.id.btnReportNow);

        btnReportNow.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ExploreActivity.this,
                    activity_report.class
            );
            startActivity(intent);
        });

// Open About Page from profile icon
        ImageView btnAboutProfile = findViewById(R.id.btnAboutProfile);

        btnAboutProfile.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ExploreActivity.this,
                    AboutActivity.class
            );
            startActivity(intent);
        });
        btnFavMilo = findViewById(R.id.btnFavMilo);
        btnFavLuna = findViewById(R.id.btnFavLuna);
        btnFavBuddy = findViewById(R.id.btnFavBuddy);
        btnFavCoco = findViewById(R.id.btnFavCoco);
        btnFavBruno = findViewById(R.id.btnFavBruno);
        btnFavMochi = findViewById(R.id.btnFavMochi);

        setupFavourite(btnFavMilo, 0);
        setupFavourite(btnFavLuna, 1);
        setupFavourite(btnFavBuddy, 2);
        setupFavourite(btnFavCoco, 3);
        setupFavourite(btnFavBruno, 4);
        setupFavourite(btnFavMochi, 5);

    }

    private void setupFavourite(TextView button, int petIndex) {

        button.setOnClickListener(v -> {

            boolean isFavourite;

            switch (petIndex) {
                case 0:
                    miloFavourite = !miloFavourite;
                    isFavourite = miloFavourite;
                    break;

                case 1:
                    lunaFavourite = !lunaFavourite;
                    isFavourite = lunaFavourite;
                    break;

                case 2:
                    buddyFavourite = !buddyFavourite;
                    isFavourite = buddyFavourite;
                    break;

                case 3:
                    cocoFavourite = !cocoFavourite;
                    isFavourite = cocoFavourite;
                    break;

                case 4:
                    brunoFavourite = !brunoFavourite;
                    isFavourite = brunoFavourite;
                    break;

                default:
                    mochiFavourite = !mochiFavourite;
                    isFavourite = mochiFavourite;
                    break;
            }

            updateFavourite(button, isFavourite);
        });
    }

    private void updateFavourite(TextView button, boolean isFavourite) {

        if (isFavourite) {
            button.setText("♥");
            button.setTextColor(Color.RED);
        } else {
            button.setText("♡");
            button.setTextColor(Color.rgb(24, 60, 37));
        }
    }
}
