package com.example.luxevista;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.luxevista.models.Attraction;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;

public class AddAttractionActivity extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;
    private ImageView attractionImageView;
    private EditText titleEditText, locationEditText, descriptionEditText, detailsEditText;
    private Button saveButton;
    private Uri imageUri;
    private Attraction existingAttraction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_attraction);

        attractionImageView = findViewById(R.id.attractionImageView);
        titleEditText = findViewById(R.id.titleEditText);
        locationEditText = findViewById(R.id.locationEditText);
        descriptionEditText = findViewById(R.id.descriptionEditText);
        detailsEditText = findViewById(R.id.detailsEditText);
        saveButton = findViewById(R.id.saveButton);

        existingAttraction = (Attraction) getIntent().getSerializableExtra("attraction");
        if (existingAttraction != null) {
            titleEditText.setText(existingAttraction.getTitle());
            locationEditText.setText(existingAttraction.getLocation());
            descriptionEditText.setText(existingAttraction.getDescription());
            detailsEditText.setText(existingAttraction.getDetails());
            if (existingAttraction.getImageURL() != null && !existingAttraction.getImageURL().isEmpty()) {
                Glide.with(this)
                    .load(existingAttraction.getImageURL())
                    .placeholder(R.drawable.placeholder_image)
                    .into(attractionImageView);
            }
        }

        attractionImageView.setOnClickListener(v -> openImagePicker());
        saveButton.setOnClickListener(v -> saveAttraction());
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
            attractionImageView.setImageURI(imageUri);
        }
    }

    private void saveAttraction() {
        String title = titleEditText.getText().toString().trim();
        String location = locationEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();
        String details = detailsEditText.getText().toString().trim();

        if (title.isEmpty() || location.isEmpty() || description.isEmpty() || details.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Attraction attraction = new Attraction();
        if (existingAttraction != null && existingAttraction.getAttractionID() != null) {
            attraction.setAttractionID(existingAttraction.getAttractionID());
        }
        attraction.setTitle(title);
        attraction.setLocation(location);
        attraction.setDescription(description);
        attraction.setDetails(details);

        if (imageUri != null) {
            uploadImage(attraction);
        } else if (existingAttraction != null && existingAttraction.getImageURL() != null) {
            attraction.setImageURL(existingAttraction.getImageURL());
            saveAttractionToFirestore(attraction);
        } else {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
        }
    }

    private void uploadImage(Attraction attraction) {
        new Thread(() -> {
            try {
                File tempFile = createTempFileFromUri(imageUri);
                Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
                        "cloud_name", BuildConfig.CLOUDINARY_CLOUD_NAME,
                        "api_key", BuildConfig.CLOUDINARY_API_KEY,
                        "api_secret", BuildConfig.CLOUDINARY_API_SECRET
                ));
                Map uploadResult = cloudinary.uploader().upload(tempFile, ObjectUtils.emptyMap());
                String uploadedUrl = (String) uploadResult.get("secure_url");
                attraction.setImageURL(uploadedUrl);
                runOnUiThread(() -> saveAttractionToFirestore(attraction));
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Failed to upload image: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private File createTempFileFromUri(Uri uri) throws IOException {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        File tempFile = File.createTempFile("upload", ".jpg", getCacheDir());
        OutputStream outputStream = new FileOutputStream(tempFile);
        byte[] buffer = new byte[1024];
        int len;
        while ((len = inputStream.read(buffer)) > 0) outputStream.write(buffer, 0, len);
        outputStream.close();
        inputStream.close();
        return tempFile;
    }

    private void saveAttractionToFirestore(Attraction attraction) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        if (existingAttraction != null && existingAttraction.getAttractionID() != null) {
            db.collection("attractions").document(existingAttraction.getAttractionID())
                .set(attraction)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Attraction saved successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to save attraction", Toast.LENGTH_SHORT).show();
                });
        } else {
            db.collection("attractions")
                .add(attraction)
                .addOnSuccessListener(documentReference -> {
                    // Set the attractionID to the document ID
                    String newId = documentReference.getId();
                    attraction.setAttractionID(newId);
                    documentReference.set(attraction);
                    Toast.makeText(this, "Attraction added successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to add attraction", Toast.LENGTH_SHORT).show();
                });
        }
    }
} 