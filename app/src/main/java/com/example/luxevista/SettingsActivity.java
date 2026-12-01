package com.example.luxevista;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        TextView accountTextView = findViewById(R.id.accountTextView);
        String email = FirebaseManager.getInstance().getCurrentUser() != null
                ? FirebaseManager.getInstance().getCurrentUser().getEmail() : "-";
        accountTextView.setText("Signed in as\n" + email + "\n\nApp version " + BuildConfig.VERSION_NAME);

        findViewById(R.id.logoutButton).setOnClickListener(v -> {
            FirebaseManager.getInstance().signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
