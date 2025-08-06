package com.example.easyloanapp;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.*;
import com.google.firebase.storage.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 1;
    private static final int CAPTURE_IMAGE = 2;

    private ImageView imgProfile;
    private EditText edtName, edtEmail, edtCurrentPassword, edtNewPassword;
    private Button btnUpdateProfile, btnPickGallery, btnPickCamera;
    private ProgressBar progressBar;

    private FirebaseUser currentUser;
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private Uri imageUri;
    private String userId;
    private String currentEmail;
    private String currentName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initializeViews();
        setupFirebase();
        loadUserData();
        setupClickListeners();
    }

    private void initializeViews() {
        imgProfile = findViewById(R.id.imgProfile);
        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtCurrentPassword = findViewById(R.id.edtCurrentPassword);
        edtNewPassword = findViewById(R.id.edtNewPassword);
        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);
        btnPickGallery = findViewById(R.id.btnGallery);
        btnPickCamera = findViewById(R.id.btnCamera);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupFirebase() {
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        if (currentUser != null) {
            userId = currentUser.getUid();
            currentEmail = currentUser.getEmail();
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupClickListeners() {
        btnPickGallery.setOnClickListener(v -> openGallery());
        btnPickCamera.setOnClickListener(v -> openCamera());
        btnUpdateProfile.setOnClickListener(v -> validateAndUpdateProfile());
    }

    private void loadUserData() {
        showProgress(true);
        db.collection("users").document(userId)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        currentName = document.getString("name");
                        edtName.setText(currentName);
                        edtEmail.setText(currentEmail);
                        String profileUrl = document.getString("profileUrl");
                        if (profileUrl != null && !profileUrl.isEmpty()) {
                            Glide.with(this)
                                .load(profileUrl)
                                .placeholder(R.drawable.ic_profile)
                                .error(R.drawable.ic_profile)
                                .into(imgProfile);
                        }
                    }
                    showProgress(false);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    showProgress(false);
                });
    }

    private void openGallery() {
        Intent pick = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(pick, PICK_IMAGE);
    }

    private void openCamera() {
        Intent camera = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(camera, CAPTURE_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == PICK_IMAGE && data != null) {
                imageUri = data.getData();
                imgProfile.setImageURI(imageUri);
            } else if (requestCode == CAPTURE_IMAGE && data != null) {
                Bitmap photo = (Bitmap) data.getExtras().get("data");
                imgProfile.setImageBitmap(photo);
                imageUri = Uri.parse(MediaStore.Images.Media.insertImage(getContentResolver(), photo, "profile", null));
            }
        }
    }

    private void validateAndUpdateProfile() {
        String name = edtName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String currentPassword = edtCurrentPassword.getText().toString().trim();
        String newPassword = edtNewPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            edtName.setError("Name is required");
            return;
        }

        if (TextUtils.isEmpty(email)) {
            edtEmail.setError("Email is required");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Enter a valid email address");
            return;
        }

        // Check if password is being changed
        if (!TextUtils.isEmpty(newPassword)) {
            if (TextUtils.isEmpty(currentPassword)) {
                edtCurrentPassword.setError("Current password is required to set new password");
                return;
            }
            if (newPassword.length() < 6) {
                edtNewPassword.setError("New password must be at least 6 characters");
                return;
            }
        }

        showProgress(true);
        verifyAndUpdateProfile(name, email, currentPassword, newPassword);
    }

    private void verifyAndUpdateProfile(String name, String email, String currentPassword, String newPassword) {
        // First verify current password if provided
        if (!TextUtils.isEmpty(currentPassword)) {
            AuthCredential credential = EmailAuthProvider.getCredential(currentEmail, currentPassword);
            currentUser.reauthenticate(credential)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        updateProfile(name, email, newPassword);
                    } else {
                        showProgress(false);
                        Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT).show();
                    }
                });
        } else {
            updateProfile(name, email, newPassword);
        }
    }

    private void updateProfile(String name, String email, String newPassword) {
        // Update email if changed
        if (!currentEmail.equals(email)) {
            currentUser.updateEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        updatePasswordAndProfile(name, email, newPassword);
                    } else {
                        showProgress(false);
                        Toast.makeText(this, "Failed to update email: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
        } else {
            updatePasswordAndProfile(name, email, newPassword);
        }
    }

    private void updatePasswordAndProfile(String name, String email, String newPassword) {
        if (!TextUtils.isEmpty(newPassword)) {
            currentUser.updatePassword(newPassword)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        saveUserData(name, email);
                    } else {
                        showProgress(false);
                        Toast.makeText(this, "Failed to update password: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
        } else {
            saveUserData(name, email);
        }
    }

    private void saveUserData(String name, String email) {
        if (imageUri != null) {
            uploadProfileImage(name, email);
        } else {
            updateFirestoreData(name, email, null);
        }
    }

    private void uploadProfileImage(String name, String email) {
        if (imageUri == null) {
            updateFirestoreData(name, email, null);
            return;
        }

        // Create a reference to the user's profile image
        StorageReference storageRef = storage.getReference()
                .child("users")
                .child(userId)
                .child("profile.jpg");

        // Upload the image
        storageRef.putFile(imageUri)
                .addOnProgressListener(snapshot -> {
                    // Show upload progress
                    double progress = (100.0 * snapshot.getBytesTransferred()) / snapshot.getTotalByteCount();
                    Toast.makeText(this, "Uploading: " + (int) progress + "%", Toast.LENGTH_SHORT).show();
                })
                .addOnSuccessListener(taskSnapshot -> {
                    // Get the download URL
                    storageRef.getDownloadUrl()
                            .addOnSuccessListener(uri -> {
                                String downloadUrl = uri.toString();
                                updateFirestoreData(name, email, downloadUrl);
                            })
                            .addOnFailureListener(e -> {
                                showProgress(false);
                                Toast.makeText(this, "Failed to get image URL: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    showProgress(false);
                    Toast.makeText(this, "Failed to upload image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateFirestoreData(String name, String email, String imageUrl) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("name", name);
        userMap.put("email", email);
        if (imageUrl != null && !imageUrl.isEmpty()) {
            userMap.put("profileUrl", imageUrl);
        }

        db.collection("users").document(userId)
                .set(userMap, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    showProgress(false);
                    Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                    edtCurrentPassword.setText("");
                    edtNewPassword.setText("");
                    currentEmail = email;
                    currentName = name;
                    
                    // Update the profile image in the UI
                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        Glide.with(this)
                            .load(imageUrl)
                            .placeholder(R.drawable.ic_profile)
                            .error(R.drawable.ic_profile)
                            .into(imgProfile);
                    }
                })
                .addOnFailureListener(e -> {
                    showProgress(false);
                    Toast.makeText(this, "Failed to update profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnUpdateProfile.setEnabled(!show);
        btnPickGallery.setEnabled(!show);
        btnPickCamera.setEnabled(!show);
    }
}
