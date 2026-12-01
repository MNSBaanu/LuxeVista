package com.example.luxevista;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import java.io.File;
import java.util.Map;

/**
 * Uploads images to Cloudinary with an unsigned upload preset.
 *
 * The API secret must never ship inside the APK, so the app only knows the cloud name
 * and the name of an unsigned preset (both set in local.properties). Restrict that preset
 * in the Cloudinary dashboard (allowed formats, max file size, fixed folder).
 */
public final class CloudinaryUploader {

    private CloudinaryUploader() {
    }

    /** Blocking call: run it off the main thread. Returns the secure URL of the uploaded image. */
    public static String upload(File file) throws Exception {
        if (BuildConfig.CLOUDINARY_CLOUD_NAME.isEmpty() || BuildConfig.CLOUDINARY_UPLOAD_PRESET.isEmpty()) {
            throw new IllegalStateException(
                    "Cloudinary is not configured. Set cloudinary.cloud_name and cloudinary.upload_preset in local.properties.");
        }
        Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", BuildConfig.CLOUDINARY_CLOUD_NAME
        ));
        Map result = cloudinary.uploader().unsignedUpload(
                file, BuildConfig.CLOUDINARY_UPLOAD_PRESET, ObjectUtils.emptyMap());
        return (String) result.get("secure_url");
    }
}
