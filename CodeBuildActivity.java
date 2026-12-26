package com.codeforge.apk;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CodeBuildActivity extends AppCompatActivity {

    private EditText etProjectName;
    private EditText etPackageName;
    private EditText etCode;
    private Button btnUploadFiles;
    private Button btnBuild;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_code_build);

        etProjectName = findViewById(R.id.etProjectName);
        etPackageName = findViewById(R.id.etPackageName);
        etCode = findViewById(R.id.etCode);
        btnUploadFiles = findViewById(R.id.btnUploadFiles);
        btnBuild = findViewById(R.id.btnBuild);

        btnUploadFiles.setOnClickListener(v -> {
            Toast.makeText(this, "File picker next", Toast.LENGTH_SHORT).show();
        });

        btnBuild.setOnClickListener(v -> {
            String projectName = etProjectName.getText().toString().trim();
            String packageName = etPackageName.getText().toString().trim();
            String code = etCode.getText().toString().trim();

            if (projectName.isEmpty() || packageName.isEmpty() || code.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Build started...", Toast.LENGTH_SHORT).show();

            // NEXT:
            // Send projectName, packageName, code + files
            // to your backend / GitHub Actions
        });
    }
}
