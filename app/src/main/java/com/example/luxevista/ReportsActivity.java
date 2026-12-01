package com.example.luxevista;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.luxevista.models.BookingSummary;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class ReportsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        TextView summaryTextView = findViewById(R.id.summaryTextView);
        Button shareButton = findViewById(R.id.shareButton);
        loadSummary(summary -> {
            String report = "LuxeVista booking report\n\n" + summary.toText();
            summaryTextView.setText(summary.toText());
            shareButton.setEnabled(true);
            shareButton.setOnClickListener(v -> {
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("text/plain");
                send.putExtra(Intent.EXTRA_SUBJECT, "LuxeVista booking report");
                send.putExtra(Intent.EXTRA_TEXT, report);
                startActivity(Intent.createChooser(send, "Share report"));
            });
        });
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
