package com.example.luxevista.fragments;

import com.example.luxevista.CloudinaryUploader;
import com.example.luxevista.models.Booking;
import com.example.luxevista.models.BookingStatus;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.example.luxevista.FirebaseManager;
import com.example.luxevista.LoginActivity;
import com.example.luxevista.R;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;
import java.io.*;
import java.util.*;

public class ProfileFragment extends Fragment {

    private static final int PICK_IMAGE_REQUEST = 100;
    private ImageView profileImageView;
    private TextView usernameTextView, emailTextView, totalTextView, confirmedTextView, cancelledTextView;
    private Button logoutButton;

    private FirebaseUser currentUser;
    private FirebaseFirestore firestore;
    private DocumentReference userDocRef;
    private ListenerRegistration bookingsListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        profileImageView = view.findViewById(R.id.profileImageView);
        usernameTextView = view.findViewById(R.id.usernameTextView);
        emailTextView = view.findViewById(R.id.emailTextView);
        totalTextView = view.findViewById(R.id.totalBookingsTextView);
        confirmedTextView = view.findViewById(R.id.confirmedBookingsTextView);
        cancelledTextView = view.findViewById(R.id.cancelledBookingsTextView);
        logoutButton = view.findViewById(R.id.logoutButton);

        currentUser = FirebaseManager.getInstance().getCurrentUser();
        if (currentUser == null) {
            // Signed out: go back to the login screen instead of crashing
            startActivity(new Intent(getActivity(), LoginActivity.class));
            requireActivity().finish();
            return view;
        }
        firestore = FirebaseFirestore.getInstance();
        userDocRef = firestore.collection("users").document(currentUser.getUid());

        loadUserData();
        loadBookingSummary();

        logoutButton.setOnClickListener(v -> {
            FirebaseManager.getInstance().signOut();
            startActivity(new Intent(getActivity(), LoginActivity.class));
            requireActivity().finish();
        });

        profileImageView.setOnClickListener(v -> openImagePicker());

        return view;
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Image"), PICK_IMAGE_REQUEST);
    }

    private void loadUserData() {
        emailTextView.setText(currentUser.getEmail());

        userDocRef.get().addOnSuccessListener(documentSnapshot -> {
            if (!isAdded()) return;
            if (documentSnapshot.exists()) {
                String username = documentSnapshot.getString("username");
                String imageUrl = documentSnapshot.getString("imageUrl");

                usernameTextView.setText(username != null ? username : "Username");

                if (imageUrl != null && !imageUrl.isEmpty()) {
                    Glide.with(requireContext()).load(imageUrl).into(profileImageView);
                }
            }
        });
    }

    private void loadBookingSummary() {
        bookingsListener = firestore.collection("bookings")
                .whereEqualTo("userId", currentUser.getUid())
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;

                    int total = 0, confirmed = 0, cancelled = 0;

                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        total++;
                        String status = doc.getString("status");
                        if (BookingStatus.isApproved(status) || Booking.STATUS_COMPLETED.equals(status)) confirmed++;
                        if (Booking.STATUS_CANCELLED.equals(status)) cancelled++;
                    }

                    totalTextView.setText("Total Bookings: " + total);
                    confirmedTextView.setText("Confirmed: " + confirmed);
                    cancelledTextView.setText("Cancelled: " + cancelled);
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (bookingsListener != null) {
            bookingsListener.remove();
            bookingsListener = null;
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            uploadToCloudinary(data.getData());
        }
    }

    private void uploadToCloudinary(Uri imageUri) {
        // Grab these now: the fragment may be detached by the time the upload finishes
        final android.app.Activity activity = getActivity();
        if (activity == null) return;
        final Context appContext = activity.getApplicationContext();

        new Thread(() -> {
            try {
                String uploadedUrl = CloudinaryUploader.upload(appContext, imageUri);
                activity.runOnUiThread(() -> userDocRef.update("imageUrl", uploadedUrl)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(appContext, "Upload successful", Toast.LENGTH_SHORT).show();
                            if (!isAdded()) return;
                            Glide.with(requireContext()).load(uploadedUrl).into(profileImageView);
                        })
                        .addOnFailureListener(e -> Toast.makeText(appContext,
                                "Could not save your photo: " + e.getMessage(), Toast.LENGTH_LONG).show()));
            } catch (Exception e) {
                activity.runOnUiThread(() ->
                        Toast.makeText(appContext, "Upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }
}
