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
import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private SearchView searchView;
    private RecyclerView managementRecycler, activityRecycler;
    private FloatingActionButton fab;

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
        List<ManagementItem> managementItems = new ArrayList<>();
        managementItems.add(new ManagementItem("Rooms", R.drawable.ic_room, "102 rooms", AdminRoomActivity.class));
        managementItems.add(new ManagementItem("Services", R.drawable.ic_service, "24 services", AdminServiceActivity.class));
        managementItems.add(new ManagementItem("Attractions", R.drawable.ic_attraction, "15 attractions", AdminAttractionActivity.class));
        managementItems.add(new ManagementItem("Bookings", R.drawable.ic_booking, "24 today", AdminBookingActivity.class));
        managementItems.add(new ManagementItem("Guests", R.drawable.ic_guest, "42 checked-in", AdminGuestActivity.class));
        managementItems.add(new ManagementItem("Reports", R.drawable.ic_report, "Generate reports", ReportsActivity.class));

        ManagementAdapter managementAdapter = new ManagementAdapter(managementItems, item -> {
            startActivity(new Intent(this, item.getTargetActivity()));
        });
        managementRecycler.setLayoutManager(new GridLayoutManager(this, 2));
        managementRecycler.setAdapter(managementAdapter);

        // Setup recent activity
        List<ActivityItem> activityItems = new ArrayList<>();
        activityItems.add(new ActivityItem("New booking #4592", "10 mins ago", R.drawable.ic_booking));
        activityItems.add(new ActivityItem("Room 205 checked in", "25 mins ago", R.drawable.ic_room));
        activityItems.add(new ActivityItem("Spa service requested", "1 hour ago", R.drawable.ic_service));
        activityItems.add(new ActivityItem("New attraction added", "2 hours ago", R.drawable.ic_attraction));

        ActivityAdapter activityAdapter = new ActivityAdapter(activityItems);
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
}