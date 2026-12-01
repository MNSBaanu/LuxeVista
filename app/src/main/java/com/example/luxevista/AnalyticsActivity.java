package com.example.luxevista;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.luxevista.models.BookingSummary;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class AnalyticsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        TextView summaryTextView = findViewById(R.id.summaryTextView);
        loadSummary(summary -> summaryTextView.setText(summary.toText()));
    }

    private void loadSummary(java.util.function.Consumer<BookingSummary> onLoaded) {
        FirebaseFirestore.getInstance().collection("bookings").get()
                .addOnSuccessListener(snapshots -> {
                    BookingSummary summary = new BookingSummary();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Double price = doc.getDouble("totalPrice");
                        summary.add(doc.getString("status"), price != null ? price : 0);
                    }
                    onLoaded.accept(summary);
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to load bookings", Toast.LENGTH_SHORT).show());
    }
}
