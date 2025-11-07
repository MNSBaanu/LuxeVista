package com.example.luxevista;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.luxevista.adapters.AdminServiceAdapter;
import com.example.luxevista.models.Service;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminServiceActivity extends AppCompatActivity {
    private RecyclerView servicesRecyclerView;
    private AdminServiceAdapter serviceAdapter;
    private List<Service> serviceList;
    private ImageView backButton;
    private FloatingActionButton addServiceButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_service);

        servicesRecyclerView = findViewById(R.id.servicesRecyclerView);
        backButton = findViewById(R.id.backButton);
        addServiceButton = findViewById(R.id.addServiceButton);

        serviceList = new ArrayList<>();
        serviceAdapter = new AdminServiceAdapter(serviceList, this);
        servicesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        servicesRecyclerView.setAdapter(serviceAdapter);

        // For demo/testing, load sample services with local images
        loadDemoServices();
        // loadServices(); // Uncomment this and comment out loadDemoServices() to use Firebase

        backButton.setOnClickListener(v -> finish());
        addServiceButton.setOnClickListener(v -> {
            Intent intent = new Intent(AdminServiceActivity.this, AddServiceActivity.class);
            startActivity(intent);
        });
    }

    private void loadServices() {
        FirebaseFirestore.getInstance()
            .collection("services")
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                serviceList.clear();
                for (QueryDocumentSnapshot snapshot : queryDocumentSnapshots) {
                    Service service = snapshot.toObject(Service.class);
                    service.setId(snapshot.getId());

                    // Assign local image based on service name
                    switch (service.getName()) {
                        case "Laundry":
                            service.setImageResId(R.drawable.service_laundry);
                            break;
                        case "Spa":
                            service.setImageResId(R.drawable.service_spa);
                            break;
                        case "Airport Pickup":
                            service.setImageResId(R.drawable.service_airportpickup);
                            break;
                        case "Breakfast Buffet":
                            service.setImageResId(R.drawable.service_breakfastbuffet);
                            break;
                        case "Room Cleaning":
                            service.setImageResId(R.drawable.service_roomcleaning);
                            break;
                        default:
                            service.setImageResId(R.drawable.placeholder_image);
                            break;
                    }

                    serviceList.add(service);
                }
                serviceAdapter.notifyDataSetChanged();
            })
            .addOnFailureListener(e -> {
                Toast.makeText(AdminServiceActivity.this, "Failed to load services", Toast.LENGTH_SHORT).show();
            });
    }

    private void loadDemoServices() {
        serviceList.clear();
        serviceList.add(new Service("S002", "Laundry", "Laundry and ironing service.", R.drawable.service_laundry, 1500, "Housekeeping", 180, true));
        serviceList.add(new Service("S003", "Spa", "Relaxing spa treatments.", R.drawable.service_spa, 5000, "Wellness", 60, true));
        serviceList.add(new Service("S004", "Airport Pickup", "Pickup and drop from airport.", R.drawable.service_airportpickup, 3000, "Transport", 90, true));
        serviceList.add(new Service("S005", "Breakfast Buffet", "All-you-can-eat breakfast.", R.drawable.service_breakfastbuffet, 10000, "Dining", 60, true));
        serviceList.add(new Service("S001", "Room Cleaning", "Daily room cleaning service.", R.drawable.service_roomcleaning, 2000, "Housekeeping", 60, true));
        serviceAdapter.notifyDataSetChanged();
    }
} 