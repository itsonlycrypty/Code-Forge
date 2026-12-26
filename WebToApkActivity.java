package com.codeforge.apk;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class WebToApkActivity extends AppCompatActivity {

    private EditText etAppName;
    private EditText etUrl;
    private Button btnUploadIcon;
    private Button btnBuildWeb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_to_apk);

        etAppName = findViewById(R.id.etAppName);
        etUrl = findViewById(R.id.etUrl);
        btnUploadIcon = findViewById(R.id.btnUploadIcon);
        btnBuildWeb = findViewById(R.id.btnBuildWeb);

        btnUploadIcon.setOnClickListener(v -> {
            Toast.makeText(this, "Icon picker next", Toast.LENGTH_SHORT).show();
        });

        btnBuildWeb.setOnClickListener(v -> {
            String appName = etAppName.getText().toString().trim();
            String url = etUrl.getText().toString().trim();

            if (appName.isEmpty() || url.isEmpty()) {
                Toast.makeText(this, "Enter app name and URL", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Web APK build started...", Toast.LENGTH_SHORT).show();

            // NEXT:
            // Send appName + url + icon
            // to backend for WebView APK generation
        });
    }
}
