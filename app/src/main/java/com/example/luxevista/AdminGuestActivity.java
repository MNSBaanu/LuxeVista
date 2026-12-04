package com.example.luxevista;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class AdminGuestActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_guest);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        TextView emptyTextView = findViewById(R.id.emptyTextView);
        ListView listView = findViewById(R.id.guestsListView);
        List<String> rows = new ArrayList<>();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows);
        listView.setAdapter(adapter);

        FirebaseFirestore.getInstance().collection("users")
                .whereEqualTo("role", "Guest")
                .get()
                .addOnSuccessListener(snapshots -> {
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        String name = doc.getString("username");
                        String email = doc.getString("email");
                        rows.add((name != null ? name : "Guest") + "\n" + (email != null ? email : ""));
                    }
                    rows.sort(String.CASE_INSENSITIVE_ORDER);
                    adapter.notifyDataSetChanged();
                    emptyTextView.setText(rows.isEmpty() ? "No guests yet." : rows.size() + " guests");
                })
                .addOnFailureListener(e -> {
                    emptyTextView.setText("Could not load guests.");
                    Toast.makeText(this, "Failed to load guests", Toast.LENGTH_SHORT).show();
                });
    }
}
