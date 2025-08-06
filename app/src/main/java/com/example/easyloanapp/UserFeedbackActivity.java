package com.example.easyloanapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class UserFeedbackActivity extends AppCompatActivity {

    private EditText editName, editSubject, editMessage;
    private Button btnSubmit;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_feedback);

        db = FirebaseFirestore.getInstance();

        editName = findViewById(R.id.editName);
        editSubject = findViewById(R.id.editSubject);
        editMessage = findViewById(R.id.editMessage);
        btnSubmit = findViewById(R.id.btnSubmitFeedback);

        btnSubmit.setOnClickListener(v -> submitFeedback());
    }

    private void submitFeedback() {
        String name = editName.getText().toString().trim();
        String subject = editSubject.getText().toString().trim();
        String message = editMessage.getText().toString().trim();
        String userId = FirebaseAuth.getInstance().getCurrentUser() != null ?
                FirebaseAuth.getInstance().getCurrentUser().getUid() : "Anonymous";

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(subject) || TextUtils.isEmpty(message)) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> feedback = new HashMap<>();
        feedback.put("name", name);
        feedback.put("subject", subject);
        feedback.put("message", message);
        feedback.put("userId", userId);
        feedback.put("timestamp", System.currentTimeMillis());

        db.collection("feedback")
                .add(feedback)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Thank you for your feedback!", Toast.LENGTH_LONG).show();
                    editName.setText("");
                    editSubject.setText("");
                    editMessage.setText("");
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
