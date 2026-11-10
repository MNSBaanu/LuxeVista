package com.example.luxevista.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.luxevista.R;
import com.example.luxevista.adapters.AttractionAdapter;
import com.example.luxevista.models.Attraction;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AttractionsFragment extends Fragment {

    private RecyclerView attractionsRecyclerView;
    private AttractionAdapter attractionAdapter;
    private List<Attraction> attractionList;
    private DatabaseReference attractionsRef;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_attractions, container, false);

        // Initialize RecyclerView
        attractionsRecyclerView = view.findViewById(R.id.attractionsRecyclerView);
        attractionsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        // Initialize attraction list and adapter
        attractionList = new ArrayList<>();
        attractionAdapter = new AttractionAdapter(getContext(), attractionList);
        attractionsRecyclerView.setAdapter(attractionAdapter);
        
        // Load attractions from Firebase
        loadAttractions();

        return view;
    }

    private void loadAttractions() {
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("attractions")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    attractionList.clear();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                        Attraction attraction = doc.toObject(Attraction.class);
                        // Set imageResId based on title or location (case-insensitive, trimmed)
                        String title = attraction.getTitle() != null ? attraction.getTitle().trim().toLowerCase() : "";
                        String location = attraction.getLocation() != null ? attraction.getLocation().trim().toLowerCase() : "";
                        if (title.contains("infinity") || location.contains("infinity")) {
                            attraction.setImageResId(R.drawable.attraction_infinitypool);
                        } else if (title.contains("beach") || location.contains("beach")) {
                            attraction.setImageResId(R.drawable.attraction_privatebeach);
                        } else if (title.contains("fitness") || location.contains("fitness")) {
                            attraction.setImageResId(R.drawable.attraction_fitnesscenter);
                        } else if (title.contains("kids") || location.contains("kids")) {
                            attraction.setImageResId(R.drawable.attraction_kidsplayarea);
                        } else if (title.contains("rooftop") || location.contains("rooftop")) {
                            attraction.setImageResId(R.drawable.attraction_rooftoprestaurant);
                        } else {
                            attraction.setImageResId(R.drawable.placeholder_image);
                        }
                        attractionList.add(attraction);
                    }
                    attractionAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    // Handle Firestore read failure
                });
    }
}
