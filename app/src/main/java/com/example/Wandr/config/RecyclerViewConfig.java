package com.example.Wandr.config;

import android.content.Context;
import android.util.TypedValue;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.R;

public class RecyclerViewConfig {
    // Grid configurations
    public static final int EXPLORE_GRID_SPAN_COUNT = 2;
    public static final int EXPLORE_GRID_HEIGHT_COUNT = 3;

    /**
     * Calculates the height for a grid item based on screen height and desired number of rows
     * @param context The context to get resources
     * @param recyclerView The RecyclerView to measure
     * @return The calculated height in pixels
     */
    public static int calculateGridItemHeight(Context context, RecyclerView recyclerView) {
        // Get the height of the RecyclerView
        int recyclerViewHeight = recyclerView.getHeight();
        
        // Get the item spacing and margins from dimens.xml
        int itemSpacing = context.getResources().getDimensionPixelSize(R.dimen.item_spacing);
        int itemMargin = context.getResources().getDimensionPixelSize(R.dimen.item_margin);
        
        // Calculate total spacing between items
        int totalSpacing = itemSpacing * (EXPLORE_GRID_HEIGHT_COUNT - 1);
        int totalMargins = itemMargin * 2; // Top and bottom margins
        
        // Calculate available space for items
        int availableSpace = recyclerViewHeight - totalSpacing - totalMargins;
        
        // Calculate height for each item
        return availableSpace / EXPLORE_GRID_HEIGHT_COUNT;
    }

    /**
     * Sets up the RecyclerView for the explore page with a 2x3 grid layout
     * @param recyclerView The RecyclerView to configure
     * @param context The context to get resources
     */
    public static void setupExploreRecyclerView(RecyclerView recyclerView, Context context) {
        // Create GridLayoutManager with 2 columns
        GridLayoutManager layoutManager = new GridLayoutManager(context, EXPLORE_GRID_SPAN_COUNT);
        recyclerView.setLayoutManager(layoutManager);

        // Add item decoration with proper spacing
        int spacing = context.getResources().getDimensionPixelSize(R.dimen.grid_spacing);
        int margin = context.getResources().getDimensionPixelSize(R.dimen.grid_margin);
        
        recyclerView.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(android.graphics.Rect outRect, android.view.View view,
                                     RecyclerView parent, RecyclerView.State state) {
                outRect.left = spacing;
                outRect.right = spacing;
                outRect.top = spacing;
                outRect.bottom = spacing;
            }
        });

        // Set fixed size for better performance
        recyclerView.setHasFixedSize(true);
    }

    // Grid configurations
    private static final int GRID_SPAN_COUNT = 2;
    
    // Convert dp to pixels
    private static int dpToPx(Context context, float dp) {
        return (int) TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            context.getResources().getDisplayMetrics()
        );
    }

    // Calculate item height based on screen height
    private static float calculateItemHeight(Context context) {
        int screenHeight = context.getResources().getDisplayMetrics().heightPixels;
        int itemSpacing = context.getResources().getDimensionPixelSize(R.dimen.item_spacing);
        int itemMargin = context.getResources().getDimensionPixelSize(R.dimen.item_margin);
        int totalSpacing = itemSpacing * (EXPLORE_GRID_HEIGHT_COUNT - 1);
        int totalMargins = itemMargin * 2;
        return (screenHeight - totalSpacing - totalMargins) / (float) EXPLORE_GRID_HEIGHT_COUNT;
    }

    // Standard item decoration for grid layouts
    public static RecyclerView.ItemDecoration getGridItemDecoration(Context context) {
        int spacing = context.getResources().getDimensionPixelSize(R.dimen.item_spacing);
        return new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(android.graphics.Rect outRect, android.view.View view,
                                     RecyclerView parent, RecyclerView.State state) {
                outRect.left = spacing;
                outRect.right = spacing;
                outRect.top = spacing;
                outRect.bottom = spacing;
            }
        };
    }

    // Standard item decoration for list layouts
    public static RecyclerView.ItemDecoration getListItemDecoration(Context context) {
        int spacing = context.getResources().getDimensionPixelSize(R.dimen.item_spacing);
        return new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(android.graphics.Rect outRect, android.view.View view,
                                     RecyclerView parent, RecyclerView.State state) {
                outRect.bottom = spacing;
            }
        };
    }

    // Standard grid layout manager
    public static GridLayoutManager getGridLayoutManager(Context context) {
        return new GridLayoutManager(context, GRID_SPAN_COUNT);
    }

    // Standard linear layout manager
    public static LinearLayoutManager getLinearLayoutManager(Context context) {
        return new LinearLayoutManager(context);
    }

    // Standard horizontal linear layout manager
    public static LinearLayoutManager getHorizontalLinearLayoutManager(Context context) {
        return new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false);
    }

    // Standard item dimensions
    public static class ItemDimensions {
        public static int getHeight(Context context) {
            return context.getResources().getDimensionPixelSize(R.dimen.item_height);
        }

        public static int getWidth(Context context) {
            return context.getResources().getDimensionPixelSize(R.dimen.item_width);
        }

        public static int getSpacing(Context context) {
            return context.getResources().getDimensionPixelSize(R.dimen.item_spacing);
        }

        public static int getMargin(Context context) {
            return context.getResources().getDimensionPixelSize(R.dimen.item_margin);
        }

        // Explore page specific dimensions
        public static int getExploreItemHeight(Context context) {
            return (int) calculateItemHeight(context);
        }
    }

    // Standard RecyclerView setup
    public static void setupRecyclerView(RecyclerView recyclerView, Context context, boolean isGrid) {
        // Set layout manager
        recyclerView.setLayoutManager(isGrid ? 
            getGridLayoutManager(context) : 
            getLinearLayoutManager(context));

        // Add item decoration
        recyclerView.addItemDecoration(isGrid ? 
            getGridItemDecoration(context) : 
            getListItemDecoration(context));

        // Set fixed size for better performance
        recyclerView.setHasFixedSize(true);
    }

    // Standard horizontal RecyclerView setup
    public static void setupHorizontalRecyclerView(RecyclerView recyclerView, Context context) {
        recyclerView.setLayoutManager(getHorizontalLinearLayoutManager(context));
        recyclerView.addItemDecoration(getListItemDecoration(context));
        recyclerView.setHasFixedSize(true);
    }
} 