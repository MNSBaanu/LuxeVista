package com.example.luxevista;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.luxevista.adapters.AdminRoomAdapter;
import com.example.luxevista.models.Room;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminRoomActivity extends AppCompatActivity {

    private RecyclerView roomsRecyclerView;
    private AdminRoomAdapter roomAdapter;
    private List<Room> roomList;
    private ImageView backButton;
    private FloatingActionButton addRoomButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_room);

        // Initialize views
        roomsRecyclerView = findViewById(R.id.roomsRecyclerView);
        backButton = findViewById(R.id.backButton);
        addRoomButton = findViewById(R.id.addRoomButton);

        // Setup RecyclerView
        roomList = new ArrayList<>();
        roomAdapter = new AdminRoomAdapter(roomList, this);
        roomsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        roomsRecyclerView.setAdapter(roomAdapter);

        // Load demo rooms with local images
        // loadDemoRooms();
        loadRooms(); // Now loading rooms from Firebase

        // Set up click listeners
        backButton.setOnClickListener(v -> finish());

        addRoomButton.setOnClickListener(v -> {
            Intent intent = new Intent(AdminRoomActivity.this, AddRoomActivity.class);
            startActivity(intent);
        });
    }

    private void loadRooms() {
        FirebaseFirestore.getInstance()
            .collection("rooms")
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                roomList.clear();
                for (QueryDocumentSnapshot snapshot : queryDocumentSnapshots) {
                    Room room = snapshot.toObject(Room.class);
                    room.setId(snapshot.getId());
                    roomList.add(room);
                }
                roomAdapter.notifyDataSetChanged();
            })
            .addOnFailureListener(e -> {
                Toast.makeText(AdminRoomActivity.this, "Failed to load rooms", Toast.LENGTH_SHORT).show();
            });
    }

    private void loadDemoRooms() {
        roomList.clear();
        roomList.add(new Room("1", "Deluxe Room", "Spacious room with luxury amenities", R.drawable.room_delux, 15000, "Deluxe", true, 2, true));
        roomList.add(new Room("2", "Single Room", "Cozy room for solo travelers", R.drawable.room_single, 8000, "Single", false, 1, true));
        roomList.add(new Room("3", "Executive Room", "Premium room for business guests", R.drawable.room_executive, 20000, "Executive", true, 2, true));
        roomList.add(new Room("4", "Standard Room", "Comfortable and affordable", R.drawable.room_standard, 10000, "Standard", false, 2, true));
        roomList.add(new Room("5", "Family Room", "Spacious room for families", R.drawable.room_family, 18000, "Family", true, 4, true));
        roomAdapter.notifyDataSetChanged();
    }
} 