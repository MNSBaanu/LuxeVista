package com.example.luxevista;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.luxevista.models.Room;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.UUID;

public class AddRoomActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private ImageView roomImageView;
    private EditText nameEditText;
    private EditText typeEditText;
    private EditText priceEditText;
    private EditText descriptionEditText;
    private EditText maxOccupancyEditText;
    private CheckBox hasOceanViewCheckBox;
    private CheckBox isAvailableCheckBox;
    private Button saveButton;
    private Uri imageUri;
    private Room existingRoom;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_room);

        // Initialize views
        roomImageView = findViewById(R.id.roomImageView);
        nameEditText = findViewById(R.id.nameEditText);
        typeEditText = findViewById(R.id.typeEditText);
        priceEditText = findViewById(R.id.priceEditText);
        descriptionEditText = findViewById(R.id.descriptionEditText);
        maxOccupancyEditText = findViewById(R.id.maxOccupancyEditText);
        hasOceanViewCheckBox = findViewById(R.id.hasOceanViewCheckBox);
        isAvailableCheckBox = findViewById(R.id.isAvailableCheckBox);
        saveButton = findViewById(R.id.saveButton);

        // Check if editing existing room
        existingRoom = (Room) getIntent().getSerializableExtra("room");
        if (existingRoom != null) {
            nameEditText.setText(existingRoom.getName());
            typeEditText.setText(existingRoom.getType());
            priceEditText.setText(String.valueOf(existingRoom.getPricePerNight()));
            descriptionEditText.setText(existingRoom.getDescription());
            maxOccupancyEditText.setText(String.valueOf(existingRoom.getMaxOccupancy()));
            hasOceanViewCheckBox.setChecked(existingRoom.isHasOceanView());
            isAvailableCheckBox.setChecked(existingRoom.isAvailable());

            if (existingRoom.getImageUrl() != null && !existingRoom.getImageUrl().isEmpty()) {
                Glide.with(this)
                    .load(existingRoom.getImageUrl())
                    .placeholder(R.drawable.placeholder_image)
                    .into(roomImageView);
            }
        }

        // Set up click listeners
        roomImageView.setOnClickListener(v -> openImagePicker());
        saveButton.setOnClickListener(v -> saveRoom());
    }

    private void openImagePicker() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            roomImageView.setImageURI(imageUri);
        }
    }

    private void saveRoom() {
        String name = nameEditText.getText().toString().trim();
        String type = typeEditText.getText().toString().trim();
        String priceStr = priceEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();
        String maxOccupancyStr = maxOccupancyEditText.getText().toString().trim();
        boolean hasOceanView = hasOceanViewCheckBox.isChecked();
        boolean isAvailable = isAvailableCheckBox.isChecked();

        if (name.isEmpty() || type.isEmpty() || priceStr.isEmpty() || description.isEmpty() || maxOccupancyStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        int maxOccupancy;
        try {
            price = Double.parseDouble(priceStr);
            maxOccupancy = Integer.parseInt(maxOccupancyStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter a valid price and number of guests", Toast.LENGTH_SHORT).show();
            return;
        }
        if (price <= 0 || maxOccupancy <= 0) {
            Toast.makeText(this, "Price and number of guests must be greater than zero", Toast.LENGTH_SHORT).show();
            return;
        }
        Room room = new Room();
        room.setName(name);
        room.setType(type);
        room.setPricePerNight(price);
        room.setDescription(description);
        room.setMaxOccupancy(maxOccupancy);
        room.setHasOceanView(hasOceanView);
        room.setAvailable(isAvailable);

        saveButton.setEnabled(false);
        if (imageUri != null) {
            uploadImage(room);
        } else if (existingRoom != null && existingRoom.getImageUrl() != null) {
            room.setImageUrl(existingRoom.getImageUrl());
            saveRoomToFirebase(room);
        } else {
            saveButton.setEnabled(true);
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
        }
    }

    private void uploadImage(Room room) {
        new Thread(() -> {
            try {
                String uploadedUrl = CloudinaryUploader.upload(getApplicationContext(), imageUri);
                room.setImageUrl(uploadedUrl);
                runOnUiThread(() -> saveRoomToFirebase(room));
            } catch (Exception e) {
                runOnUiThread(() -> {
                    saveButton.setEnabled(true);
                    Toast.makeText(this, "Failed to upload image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void saveRoomToFirebase(Room room) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        if (existingRoom != null) {
            DocumentReference ref = db.collection("rooms").document(existingRoom.getId());
            db.runTransaction(transaction -> {
                // An item held by a booking stays unavailable until that booking ends
                if (transaction.get(ref).getString("heldBy") != null) {
                    room.setAvailable(false);
                }
                transaction.set(ref, room, SetOptions.merge());
                return null;
            })
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Room saved successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    saveButton.setEnabled(true);
                    Toast.makeText(this, "Failed to save room", Toast.LENGTH_SHORT).show();
                });
        } else {
            db.collection("rooms")
                .add(room)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Room added successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    saveButton.setEnabled(true);
                    Toast.makeText(this, "Failed to add room", Toast.LENGTH_SHORT).show();
                });
        }
    }
} 