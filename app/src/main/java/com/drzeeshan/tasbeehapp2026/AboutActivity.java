package com.drzeeshan.tasbeehapp2026;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_about);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btnBackAbout).setOnClickListener(v -> finish());

        findViewById(R.id.rowWebsite).setOnClickListener(v -> openUrl("https://codewithdrzeeshanbhatti.com/"));
        findViewById(R.id.rowPlayStore).setOnClickListener(v -> openUrl("https://play.google.com/store/apps/developer?id=Dr.+Zeeshan+Bhatti"));
        findViewById(R.id.rowYouTube).setOnClickListener(v -> openUrl("https://www.youtube.com/@CodeWithZeeshanBhatti"));

        findViewById(R.id.btnContact).setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_SENDTO);
            intent.setData(android.net.Uri.parse("mailto:zeeshan.bhatti@usindh.edu.pk"));
            intent.putExtra(android.content.Intent.EXTRA_SUBJECT, "Query regarding Age Calculator App");
            try {
                startActivity(android.content.Intent.createChooser(intent, "Send Email"));
            } catch (android.content.ActivityNotFoundException ex) {
                // No email app installed
            }
        });
    }

    private void openUrl(String url) {
        android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url));
        startActivity(intent);
    }

    private void applyUserPreferences() {
        android.content.SharedPreferences prefs = getSharedPreferences("AgeCalcPrefs", MODE_PRIVATE);
        float scale = prefs.getFloat("fontScale", 1.0f);
        android.content.res.Configuration config = getResources().getConfiguration();
        config.fontScale = scale;
        android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
        getResources().updateConfiguration(config, metrics);
    }

}