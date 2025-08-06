package com.example.easyloanapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class ContactActivity extends AppCompatActivity {

    private EditText editSubject, editMessage;
    private Button btnCall, btnSms, btnSendForm;
    private final String SUPPORT_NUMBER = "+255625508855"; // Replace with real number

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact);

        editSubject = findViewById(R.id.editSubject);
        editMessage = findViewById(R.id.editMessage);
        btnCall = findViewById(R.id.btnCall);
        btnSms = findViewById(R.id.btnSms);
        btnSendForm = findViewById(R.id.btnSendContact);

        btnCall.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + SUPPORT_NUMBER));
            startActivity(intent);
        });

        btnSms.setOnClickListener(v -> {
            Intent smsIntent = new Intent(Intent.ACTION_SENDTO);
            smsIntent.setData(Uri.parse("smsto:" + SUPPORT_NUMBER));
            smsIntent.putExtra("sms_body", "Hello, I need help with...");
            startActivity(smsIntent);
        });

        btnSendForm.setOnClickListener(v -> {
            // Use your existing Firestore code to send form message
            Toast.makeText(this, "Sending to support...", Toast.LENGTH_SHORT).show();
        });
    }
}
