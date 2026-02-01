package com.example.studyspotfinder;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Toolbar back
        MaterialToolbar toolbar = findViewById(R.id.aboutToolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // GitHub button
        findViewById(R.id.btnGithub).setOnClickListener(v -> {
            startActivity(new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://github.com/YOUR_GITHUB_LINK")
            ));
        });
    }
}
