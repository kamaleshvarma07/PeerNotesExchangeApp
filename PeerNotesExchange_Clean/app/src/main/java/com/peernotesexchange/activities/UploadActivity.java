package com.peernotesexchange.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.snackbar.Snackbar;
import com.peernotesexchange.R;
import com.peernotesexchange.database.DatabaseHelper;
import com.peernotesexchange.database.SessionManager;
import com.peernotesexchange.databinding.ActivityUploadBinding;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class UploadActivity extends AppCompatActivity {

    private ActivityUploadBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private Uri selectedFileUri;
    private String selectedFileType;
    private String selectedFileName;

    private final ActivityResultLauncher<Intent> filePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedFileUri = result.getData().getData();
                    if (selectedFileUri != null) {
                        processSelectedFile(selectedFileUri);
                    }
                }
            });

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), permissions -> {
                boolean granted = true;
                for (Boolean val : permissions.values()) {
                    if (!val) { granted = false; break; }
                }
                if (granted) openFilePicker();
                else Toast.makeText(this, "Permission required to access files", Toast.LENGTH_SHORT).show();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUploadBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        binding.ivBack.setOnClickListener(v -> onBackPressed());
        binding.cardFileSelect.setOnClickListener(v -> checkPermissionAndOpenPicker());
        binding.btnUpload.setOnClickListener(v -> uploadNote());
    }

    private void checkPermissionAndOpenPicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED) {
                openFilePicker();
            } else {
                permissionLauncher.launch(new String[]{
                        Manifest.permission.READ_MEDIA_IMAGES
                });
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                openFilePicker();
            } else {
                permissionLauncher.launch(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE});
            }
        }
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "application/pdf", "image/jpeg", "image/png", "image/jpg"
        });
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        filePickerLauncher.launch(Intent.createChooser(intent, "Select Note File"));
    }

    private void processSelectedFile(Uri uri) {
        String mimeType = getContentResolver().getType(uri);
        selectedFileName = getFileName(uri);

        if (mimeType != null) {
            if (mimeType.equals("application/pdf")) {
                selectedFileType = "pdf";
                binding.ivFileIcon.setImageResource(R.drawable.ic_pdf);
                binding.tvFileType.setText("PDF Document");
            } else if (mimeType.startsWith("image/")) {
                selectedFileType = "image";
                binding.ivFileIcon.setImageResource(R.drawable.ic_image);
                binding.tvFileType.setText("Image File");
            } else {
                Toast.makeText(this, "Please select a PDF or image file", Toast.LENGTH_SHORT).show();
                selectedFileUri = null;
                return;
            }
        }

        binding.tvFileName.setText(selectedFileName);
        binding.tvFileSize.setText(getFileSize(uri));
        binding.layoutFilePreview.setVisibility(View.VISIBLE);
        binding.tvSelectFile.setVisibility(View.GONE);
        binding.ivUploadIcon.setVisibility(View.GONE);
    }

    private void uploadNote() {
        String title = binding.etTitle.getText().toString().trim();
        String description = binding.etDescription.getText().toString().trim();

        binding.tilTitle.setError(null);

        if (TextUtils.isEmpty(title)) {
            binding.tilTitle.setError("Title is required");
            return;
        }
        if (selectedFileUri == null) {
            Snackbar.make(binding.getRoot(), "Please select a file to upload", Snackbar.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnUpload.setEnabled(false);

        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            String savedPath = saveFileToInternalStorage(selectedFileUri, selectedFileName);

            if (savedPath != null) {
                boolean success = dbHelper.addNote(
                        title, description, savedPath,
                        selectedFileType, sessionManager.getUserId()
                );

                binding.progressBar.setVisibility(View.GONE);
                binding.btnUpload.setEnabled(true);

                if (success) {
                    Toast.makeText(this, "Note uploaded successfully! 🎉", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Snackbar.make(binding.getRoot(), "Upload failed. Please try again.",
                            Snackbar.LENGTH_LONG)
                            .setBackgroundTint(getColor(R.color.error_red))
                            .show();
                }
            } else {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnUpload.setEnabled(true);
                Snackbar.make(binding.getRoot(), "Failed to process file.",
                        Snackbar.LENGTH_LONG)
                        .setBackgroundTint(getColor(R.color.error_red))
                        .show();
            }
        }, 1000);
    }

    private String saveFileToInternalStorage(Uri uri, String fileName) {
        try {
            File dir = new File(getFilesDir(), "notes");
            if (!dir.exists()) dir.mkdirs();

            String safeName = System.currentTimeMillis() + "_" + fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
            File destFile = new File(dir, safeName);

            InputStream in = getContentResolver().openInputStream(uri);
            FileOutputStream out = new FileOutputStream(destFile);

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            in.close();
            out.close();
            return destFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String getFileName(Uri uri) {
        String result = "unknown_file";
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        if (cursor != null) {
            int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            if (nameIndex >= 0 && cursor.moveToFirst()) {
                result = cursor.getString(nameIndex);
            }
            cursor.close();
        }
        return result;
    }

    private String getFileSize(Uri uri) {
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        if (cursor != null) {
            int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
            if (sizeIndex >= 0 && cursor.moveToFirst()) {
                long size = cursor.getLong(sizeIndex);
                cursor.close();
                if (size < 1024) return size + " B";
                else if (size < 1024 * 1024) return (size / 1024) + " KB";
                else return String.format("%.1f MB", size / (1024.0 * 1024.0));
            }
            cursor.close();
        }
        return "Unknown size";
    }
}
