package com.example.myapplication;

import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.widget.LinearLayout;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        ImageButton btnBackExplore = findViewById(R.id.btnBackExplore);

        btnBackExplore.setOnClickListener(v -> finish());

        LinearLayout btnGithub = findViewById(R.id.btnGithub);

        btnGithub.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://github.com/alianaanatasha-web/PawsMap.git")
            );

            startActivity(intent);
        });
    }
}
