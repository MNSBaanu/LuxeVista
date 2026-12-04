package com.example.luxevista;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.luxevista.adapters.AdminBookingAdapter;
import com.example.luxevista.models.Booking;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AdminBookingActivity extends AppCompatActivity {

    private RecyclerView bookingsRecyclerView;
    private AdminBookingAdapter bookingAdapter;
    private List<Booking> bookingList;
    private ImageView backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_booking);

        // Initialize views
        bookingsRecyclerView = findViewById(R.id.bookingsRecyclerView);
        backButton = findViewById(R.id.backButton);

        // Setup RecyclerView
        bookingList = new ArrayList<>();
        bookingAdapter = new AdminBookingAdapter(bookingList, this);
        bookingsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        bookingsRecyclerView.setAdapter(bookingAdapter);

        // Set up click listeners
        backButton.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookings();
    }

    private void loadBookings() {
        FirebaseFirestore.getInstance()
                .collection("bookings")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bookingList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Booking booking = document.toObject(Booking.class);
                        booking.setId(document.getId());
                        bookingList.add(booking);
                    }
                    // Newest first; bookings without a creation time go last
                    bookingList.sort(Comparator.comparing(Booking::getCreatedAt,
                            Comparator.nullsLast(Comparator.reverseOrder())));
                    bookingAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load bookings", Toast.LENGTH_SHORT).show();
                });
    }

    public void updateBookingStatus(String bookingId, String status) {
        // Rejecting or checking out also frees the room/service, in the same transaction
        BookingRepository.updateStatus(bookingId, status, true)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Booking " + status + " successfully", Toast.LENGTH_SHORT).show();
                    loadBookings();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to update booking status: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
