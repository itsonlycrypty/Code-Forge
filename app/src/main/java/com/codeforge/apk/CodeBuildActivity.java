package com.codeforge.apk;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class CodeBuildActivity extends AppCompatActivity {

    private EditText etProjectName;
    private EditText etPackageName;
    private EditText etCode;
    private Button btnUploadFiles;
    private Button btnBuild;

    private Uri selectedFileUri;

    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_code_build);

        etProjectName = findViewById(R.id.etProjectName);
        etPackageName = findViewById(R.id.etPackageName);
        etCode = findViewById(R.id.etCode);
        btnUploadFiles = findViewById(R.id.btnUploadFiles);
        btnBuild = findViewById(R.id.btnBuild);

        ActivityResultLauncher<Intent> filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        selectedFileUri = result.getData().getData();
                        Toast.makeText(this, "File selected", Toast.LENGTH_SHORT).show();
                    }
                });

        btnUploadFiles.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            filePickerLauncher.launch(Intent.createChooser(intent, "Select Project File"));
        });

        btnBuild.setOnClickListener(v -> {
            String projectName = etProjectName.getText().toString().trim();
            String packageName = etPackageName.getText().toString().trim();
            String code = etCode.getText().toString().trim();

            if (projectName.isEmpty() || packageName.isEmpty() || code.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Uploading project…", Toast.LENGTH_SHORT).show();

            new Thread(() -> {
                try {
                    MultipartBody.Builder builder = new MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart("project_name", projectName)
                            .addFormDataPart("package_name", packageName)
                            .addFormDataPart("code", code);

                    if (selectedFileUri != null) {
                        File file = new File(getCacheDir(), "project.zip");

                        FileInputStream inputStream = new FileInputStream(
                                getContentResolver().openFileDescriptor(selectedFileUri, "r").getFileDescriptor()
                        );

                        FileOutputStream outputStream = new FileOutputStream(file);

                        byte[] buffer = new byte[4096];
                        int read;

                        while ((read = inputStream.read(buffer)) != -1) {
                            outputStream.write(buffer, 0, read);
                        }

                        inputStream.close();
                        outputStream.close();

                        builder.addFormDataPart(
                                "project_file",
                                file.getName(),
                                RequestBody
