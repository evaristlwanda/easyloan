package com.example.easyloanapp;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class NotificationSenderActivity extends AppCompatActivity {

    private EditText editTitle, editMessage, editTargetUserId;
    private Button btnSend;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_sender);

        db = FirebaseFirestore.getInstance();

        editTitle = findViewById(R.id.editTitle);
        editMessage = findViewById(R.id.editMessage);
        editTargetUserId = findViewById(R.id.editTargetUserId); // or leave blank for ALL
        btnSend = findViewById(R.id.btnSendNotification);

        btnSend.setOnClickListener(v -> sendNotification());
    }

    private void sendNotification() {
        String title = editTitle.getText().toString().trim();
        String message = editMessage.getText().toString().trim();
        String userId = editTargetUserId.getText().toString().trim();

        if (title.isEmpty() || message.isEmpty()) {
            Toast.makeText(this, "Title and message required", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> notification = new HashMap<>();
        notification.put("title", title);
        notification.put("message", message);
        notification.put("userId", userId.isEmpty() ? "ALL" : userId); // "ALL" for global
        notification.put("timestamp", System.currentTimeMillis());

        db.collection("notifications")
                .add(notification)
                .addOnSuccessListener(doc -> {
                    Toast.makeText(this, "Notification sent!", Toast.LENGTH_LONG).show();
                    editTitle.setText("");
                    editMessage.setText("");
                    editTargetUserId.setText("");
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
