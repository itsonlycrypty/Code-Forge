package com.codeforge.apk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnCodeBuild = findViewById(R.id.btnCodeBuild);
        Button btnWebToApk = findViewById(R.id.btnWebToApk);

        btnCodeBuild.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CodeBuildActivity.class);
            startActivity(intent);
        });

        btnWebToApk.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, WebToApkActivity.class);
            startActivity(intent);
        });
    }
}
