package com.example.luxevista;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.luxevista.adapters.*;
import com.example.luxevista.models.*;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.search.SearchView;
import com.google.firebase.auth.FirebaseAuth;
import com.example.luxevista.models.Booking;
import com.google.firebase.firestore.AggregateSource;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private SearchView searchView;
    private RecyclerView managementRecycler, activityRecycler;
    private FloatingActionButton fab;
    private final List<ManagementItem> managementItems = new ArrayList<>();
    private final List<ActivityItem> activityItems = new ArrayList<>();
    private ManagementAdapter managementAdapter;
    private ActivityAdapter activityAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Initialize views
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        searchView = findViewById(R.id.searchView);
        managementRecycler = findViewById(R.id.managementRecycler);
        activityRecycler = findViewById(R.id.activityRecycler);
        fab = findViewById(R.id.fab);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        // Setup toolbar
        toolbar.setNavigationOnClickListener(v -> {
            // Handle navigation icon click (drawer menu)
        });

        // Setup search view
        searchView.clearFocus();
        searchView.getEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Filter data as user types
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Setup management sections
        // Subtitles are filled in with live counts from Firestore in refreshDashboard()
        managementItems.add(new ManagementItem("Rooms", R.drawable.ic_room, "", AdminRoomActivity.class));
        managementItems.add(new ManagementItem("Services", R.drawable.ic_service, "", AdminServiceActivity.class));
        managementItems.add(new ManagementItem("Attractions", R.drawable.ic_attraction, "", AdminAttractionActivity.class));
        managementItems.add(new ManagementItem("Bookings", R.drawable.ic_booking, "", AdminBookingActivity.class));
        managementItems.add(new ManagementItem("Guests", R.drawable.ic_guest, "", AdminGuestActivity.class));
        managementItems.add(new ManagementItem("Reports", R.drawable.ic_report, "Booking summary", ReportsActivity.class));

        managementAdapter = new ManagementAdapter(managementItems, item -> {
            startActivity(new Intent(this, item.getTargetActivity()));
        });
        managementRecycler.setLayoutManager(new GridLayoutManager(this, 2));
        managementRecycler.setAdapter(managementAdapter);

        // Recent activity is the latest bookings, loaded in refreshDashboard()
        activityAdapter = new ActivityAdapter(activityItems);
        activityRecycler.setLayoutManager(new LinearLayoutManager(this));
        activityRecycler.setAdapter(activityAdapter);

        // Setup FAB
        fab.setOnClickListener(v -> {
            // Show options for what to add
        });

        // Setup bottom navigation
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                // Already here
                return true;
            } else if (id == R.id.nav_analytics) {
                startActivity(new Intent(this, AnalyticsActivity.class));
                return true;
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }
            return false;
        });

        // Handle quick action cards
        findViewById(R.id.cardAddRoom).setOnClickListener(v -> {
            startActivity(new Intent(this, AddRoomActivity.class));
        });

        findViewById(R.id.cardAddService).setOnClickListener(v -> {
            startActivity(new Intent(this, AddServiceActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void refreshDashboard() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        showCount(db.collection("rooms"), 0, " rooms");
        showCount(db.collection("services"), 1, " services");
        showCount(db.collection("attractions"), 2, " attractions");
        showCount(db.collection("bookings").whereEqualTo("status", Booking.STATUS_PENDING), 3, " pending");
        showCount(db.collection("users").whereEqualTo("role", "Guest"), 4, " guests");

        db.collection("bookings")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(4)
                .get()
                .addOnSuccessListener(snapshots -> {
                    SimpleDateFormat format = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
                    activityItems.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Booking booking = doc.toObject(Booking.class);
                        if (booking == null) continue;
                        String when = booking.getCreatedAt() != null ? format.format(booking.getCreatedAt()) : "";
                        activityItems.add(new ActivityItem(
                                booking.getItemName() + " \u2013 " + booking.getStatus(), when, R.drawable.ic_booking));
                    }
                    activityAdapter.notifyDataSetChanged();
                });
    }

    private void showCount(Query query, int itemIndex, String suffix) {
        query.count().get(AggregateSource.SERVER)
                .addOnSuccessListener(result -> {
                    managementItems.get(itemIndex).setSubtitle(result.getCount() + suffix);
                    managementAdapter.notifyItemChanged(itemIndex);
                });
    }
}
