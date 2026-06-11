package com.example.aolmobileprogramming;

import android.net.Uri;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

public class ImageUtil {

    public static void load(ImageView imageView, String uriString) {

        if (uriString == null || uriString.isEmpty()) {
            imageView.setVisibility(ImageView.GONE);
            return;
        }

        try {

            Uri uri = Uri.parse(uriString);

            Glide.with(imageView.getContext())
                    .load(uri)
                    .fitCenter()
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(imageView);

        } catch (Exception e) {

            imageView.setImageResource(
                    android.R.drawable.ic_menu_report_image
            );
        }
    }
}