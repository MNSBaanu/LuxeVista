package com.example.luxevista;

import android.content.Context;
import android.net.Uri;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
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

    /**
     * Blocking call: run it off the main thread. Copies the picked image to a temporary file,
     * uploads it and always deletes the temporary file. Returns the secure URL of the image.
     */
    public static String upload(Context context, Uri imageUri) throws Exception {
        File tempFile = copyToTempFile(context, imageUri);
        try {
            return upload(tempFile);
        } finally {
            //noinspection ResultOfMethodCallIgnored
            tempFile.delete();
        }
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

    private static File copyToTempFile(Context context, Uri uri) throws IOException {
        File tempFile = File.createTempFile("upload", ".jpg", context.getCacheDir());
        try (InputStream in = context.getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(tempFile)) {
            if (in == null) {
                throw new IOException("Could not read the selected image.");
            }
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) > 0) {
                out.write(buffer, 0, len);
            }
        } catch (IOException e) {
            //noinspection ResultOfMethodCallIgnored
            tempFile.delete();
            throw e;
        }
        return tempFile;
    }
}
