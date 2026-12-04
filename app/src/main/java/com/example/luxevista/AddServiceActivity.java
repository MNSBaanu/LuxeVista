package com.example.luxevista;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.luxevista.models.Service;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;


public class AddServiceActivity extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;
    private ImageView serviceImageView;
    private EditText nameEditText, categoryEditText, priceEditText, durationEditText, descriptionEditText;
    private CheckBox isAvailableCheckBox;
    private Button saveButton;
    private Uri imageUri;
    private Service existingService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_service);

        serviceImageView = findViewById(R.id.serviceImageView);
        nameEditText = findViewById(R.id.nameEditText);
        categoryEditText = findViewById(R.id.categoryEditText);
        priceEditText = findViewById(R.id.priceEditText);
        durationEditText = findViewById(R.id.durationEditText);
        descriptionEditText = findViewById(R.id.descriptionEditText);
        isAvailableCheckBox = findViewById(R.id.isAvailableCheckBox);
        saveButton = findViewById(R.id.saveButton);

        existingService = (Service) getIntent().getSerializableExtra("service");
        if (existingService != null) {
            nameEditText.setText(existingService.getName());
            categoryEditText.setText(existingService.getCategory());
            priceEditText.setText(String.valueOf(existingService.getPrice()));
            durationEditText.setText(String.valueOf(existingService.getDuration()));
            descriptionEditText.setText(existingService.getDescription());
            isAvailableCheckBox.setChecked(existingService.isAvailable());
            if (existingService.getImageUrl() != null && !existingService.getImageUrl().isEmpty()) {
                Glide.with(this)
                    .load(existingService.getImageUrl())
                    .placeholder(R.drawable.placeholder_image)
                    .into(serviceImageView);
            }
        }

        serviceImageView.setOnClickListener(v -> openImagePicker());
        saveButton.setOnClickListener(v -> saveService());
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
            serviceImageView.setImageURI(imageUri);
        }
    }

    private void saveService() {
        String name = nameEditText.getText().toString().trim();
        String category = categoryEditText.getText().toString().trim();
        String priceStr = priceEditText.getText().toString().trim();
        String durationStr = durationEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();
        boolean isAvailable = isAvailableCheckBox.isChecked();

        if (name.isEmpty() || category.isEmpty() || priceStr.isEmpty() || durationStr.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        int duration;
        try {
            price = Double.parseDouble(priceStr);
            duration = Integer.parseInt(durationStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter a valid price and duration", Toast.LENGTH_SHORT).show();
            return;
        }
        if (price <= 0 || duration <= 0) {
            Toast.makeText(this, "Price and duration must be greater than zero", Toast.LENGTH_SHORT).show();
            return;
        }
        Service service = new Service();
        service.setName(name);
        service.setCategory(category);
        service.setPrice(price);
        service.setDuration(duration);
        service.setDescription(description);
        service.setAvailable(isAvailable);

        saveButton.setEnabled(false);
        if (imageUri != null) {
            uploadImage(service);
        } else if (existingService != null && existingService.getImageUrl() != null) {
            service.setImageUrl(existingService.getImageUrl());
            saveServiceToFirestore(service);
        } else {
            saveButton.setEnabled(true);
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
        }
    }

    private void uploadImage(Service service) {
        new Thread(() -> {
            try {
                String uploadedUrl = CloudinaryUploader.upload(getApplicationContext(), imageUri);
                service.setImageUrl(uploadedUrl);
                runOnUiThread(() -> saveServiceToFirestore(service));
            } catch (Exception e) {
                runOnUiThread(() -> {
                    saveButton.setEnabled(true);
                    Toast.makeText(this, "Failed to upload image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void saveServiceToFirestore(Service service) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        if (existingService != null) {
            DocumentReference ref = db.collection("services").document(existingService.getId());
            db.runTransaction(transaction -> {
                // An item held by a booking stays unavailable until that booking ends
                if (transaction.get(ref).getString("heldBy") != null) {
                    service.setAvailable(false);
                }
                transaction.set(ref, service, SetOptions.merge());
                return null;
            })
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Service saved successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    saveButton.setEnabled(true);
                    Toast.makeText(this, "Failed to save service", Toast.LENGTH_SHORT).show();
                });
        } else {
            db.collection("services")
                .add(service)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Service added successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    saveButton.setEnabled(true);
                    Toast.makeText(this, "Failed to add service", Toast.LENGTH_SHORT).show();
                });
        }
    }
} 