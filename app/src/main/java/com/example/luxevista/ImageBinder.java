package com.example.luxevista;

import android.content.Context;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

/** Shows an uploaded image when there is one, otherwise a bundled drawable, otherwise a placeholder. */
public final class ImageBinder {

    private ImageBinder() {
    }

    public static void bind(Context context, ImageView view, String imageUrl, int fallbackResId) {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.placeholder_image)
                    .error(fallbackResId != 0 ? fallbackResId : R.drawable.placeholder_image)
                    .into(view);
        } else if (fallbackResId != 0) {
            Glide.with(context)
                    .load(fallbackResId)
                    .placeholder(R.drawable.placeholder_image)
                    .into(view);
        } else {
            view.setImageResource(R.drawable.placeholder_image);
        }
    }
}
