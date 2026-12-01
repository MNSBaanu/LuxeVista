package com.example.luxevista;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // If already logged in, route by the role stored in Firestore (same source as LoginActivity)
        if (FirebaseManager.getInstance().isUserLoggedIn()) {
            String uid = FirebaseManager.getInstance().getCurrentUserId();
            FirebaseManager.getInstance().getFirestore()
                    .collection("users").document(uid)
                    .get()
                    .addOnSuccessListener(document -> {
                        String role = document.getString("role");
                        Class<?> target = "Admin".equals(role) ? AdminActivity.class : HomeActivity.class;
                        startActivity(new Intent(MainActivity.this, target));
                        finish();
                    })
                    .addOnFailureListener(e ->
                            // Could not confirm the role: stay on this screen and let the user log in again
                            Toast.makeText(MainActivity.this, "Could not load your profile. Please log in.", Toast.LENGTH_SHORT).show());
        }

        Button loginButton = findViewById(R.id.loginButton);
        TextView signUpText = findViewById(R.id.signUpText);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            }
        });

        signUpText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, RegisterActivity.class));
            }
        });
    }
}
