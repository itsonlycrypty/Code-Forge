package com.codeforge.apk;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.gson.Gson;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class BuildStatusActivity extends AppCompatActivity {

    public static final String EXTRA_BUILD_ID = "build_id";
    public static final String EXTRA_APK_URL = "apk_url";

    private TextView tvStatus;
    private ProgressBar progressBar;
    private Button btnDownloadApk;

    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();

    private String buildId;
    private String apkUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_build_status);

        tvStatus = findViewById(R.id.tvStatus);
        progressBar = findViewById(R.id.progressBar);
        btnDownloadApk = findViewById(R.id.btnDownloadApk);

        buildId = getIntent().getStringExtra(EXTRA_BUILD_ID);
        apkUrl = getIntent().getStringExtra(EXTRA_APK_URL);

        tvStatus.setText("Building…");
        progressBar.setIndeterminate(true);
        btnDownloadApk.setEnabled(false);

        btnDownloadApk.setOnClickListener(v -> downloadAndInstallApk());

        checkBuildStatus();
    }

    private void checkBuildStatus() {
        new Thread(() -> {
            try {
                String statusUrl = "https://your-backend.com/api/build-status?build_id=" + buildId;

                Request request = new Request.Builder()
                        .url(statusUrl)
                        .build();

                Response response = client.newCall(request).execute();

                if (response.isSuccessful() && response.body() != null) {
                    String json = response.body().string();
                    BuildResponse buildResponse = gson.fromJson(json, BuildResponse.class);

                    runOnUiThread(() -> {
                        if ("success".equalsIgnoreCase(buildResponse.status)) {
                            tvStatus.setText("Success!");
                            progressBar.setIndeterminate(false);
                            btnDownloadApk.setEnabled(true);
                            apkUrl = buildResponse.apkUrl;
                        } else if ("failed".equalsIgnoreCase(buildResponse.status)) {
                            tvStatus.setText("Failed: " + buildResponse.message);
                            progressBar.setIndeterminate(false);
                            btnDownloadApk.setEnabled(false);
                        } else {
                            tvStatus.setText("Building…");
                        }
                    });
                }

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Status check failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void downloadAndInstallApk() {
        if (apkUrl == null || apkUrl.isEmpty()) {
            Toast.makeText(this, "APK URL not available", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                Response response = client.newCall(
                        new Request.Builder().url(apkUrl).build()
                ).execute();

                if (!response.isSuccessful() || response.body() == null) {
                    runOnUiThread(() ->
                            Toast.makeText(this, "Download failed", Toast.LENGTH_SHORT).show());
                    return;
                }

                InputStream inputStream = response.body().byteStream();

                File apkFile = new File(
                        getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                        "CodeForgeBuild.apk"
                );

                FileOutputStream outputStream = new FileOutputStream(apkFile);

                byte[] buffer = new byte[4096];
                int read;

                while ((read = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, read);
                }

                outputStream.close();
                inputStream.close();

                runOnUiThread(() -> {
                    Toast.makeText(this, "APK downloaded", Toast.LENGTH_SHORT).show();
                    installApk(apkFile);
                });

            } catch (IOException e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Download failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void installApk(File apkFile) {
        Intent intent = new Intent(Intent.ACTION_VIEW);

        Uri apkUri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                apkFile
        );

        intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        startActivity(intent);
    }

    public static class BuildResponse {
        public String status;
        public String message;
        public String buildId;
        public String apkUrl;
    }
}
