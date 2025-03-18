package com.example.Wandr.utils;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.Wandr.R;

public class ActivityPageUIHelper {

    /**
     * Creates a tag view for the activity tags section
     */
    public static TextView createTagView(Context context, String tag) {
        TextView tagView = new TextView(context);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(8, 0, 8, 0);
        tagView.setLayoutParams(params);
        tagView.setText(tag);
        tagView.setPadding(16, 8, 16, 8);
        tagView.setBackgroundResource(android.R.drawable.btn_default_small);
        return tagView;
    }

    /**
     * Creates a rating star based on whether it should be filled or not
     */
    public static ImageView createRatingStar(Context context, boolean filled) {
        ImageView star = new ImageView(context);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                48, 48);
        star.setLayoutParams(params);

        if (filled) {
            star.setImageResource(android.R.drawable.btn_star_big_on);
        } else {
            star.setImageResource(android.R.drawable.btn_star_big_off);
        }

        return star;
    }

    /**
     * Creates a price indicator (dollar sign) based on whether it should be filled or not
     */
    public static TextView createPriceIndicator(Context context, boolean filled) {
        TextView priceView = new TextView(context);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        priceView.setLayoutParams(params);
        priceView.setText("$");
        priceView.setTextSize(18);

        if (filled) {
            priceView.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
        } else {
            priceView.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray));
        }

        return priceView;
    }

    /**
     * Populates the rating container with stars based on the rating value
     */
    public static void setRatingStars(Context context, LinearLayout container, double rating) {
        container.removeAllViews();
        int filledStars = (int) rating;
        boolean hasHalfStar = (rating - filledStars) >= 0.5;

        // Add filled stars
        for (int i = 0; i < filledStars; i++) {
            container.addView(createRatingStar(context, true));
        }

        // Add half star if needed
        if (hasHalfStar) {
            // For simplicity, we're using the full star (you'd need a custom half-star drawable)
            ImageView halfStar = createRatingStar(context, true);
            halfStar.setAlpha(0.5f);
            container.addView(halfStar);
            filledStars++;
        }

        // Add empty stars to complete 5
        for (int i = filledStars; i < 5; i++) {
            container.addView(createRatingStar(context, false));
        }
    }

    /**
     * Populates the price container with dollar signs based on the price value
     */
    public static void setPriceIndicators(Context context, LinearLayout container, double price) {
        container.removeAllViews();

        // Determine how many dollar signs to fill based on price range
        // For this example: <20 = 1 filled, <50 = 2 filled, >=50 = 3 filled
        int filledSigns;
        if (price < 20) {
            filledSigns = 1;
        } else if (price < 50) {
            filledSigns = 2;
        } else {
            filledSigns = 3;
        }

        // Add filled dollar signs
        for (int i = 0; i < filledSigns; i++) {
            container.addView(createPriceIndicator(context, true));
        }

        // Add empty dollar signs to complete 3
        for (int i = filledSigns; i < 3; i++) {
            container.addView(createPriceIndicator(context, false));
        }
    }
}