<<<<<<<< HEAD:app/src/main/java/com/example/Wandr/Utils/SwipeGestureListener.java
package com.example.Wandr.Utils;

import android.view.GestureDetector;
import android.view.MotionEvent;

/**
 * Simple swipe gesture detector that follows the Instagram/TikTok style
 * where swiping left/right navigates between screens
 */
public class SwipeGestureListener extends GestureDetector.SimpleOnGestureListener {
    private static final int SWIPE_THRESHOLD = 100;
    private static final int SWIPE_VELOCITY_THRESHOLD = 100;

    private final SwipeCallback callback;

    /**
     * Simple callback interface for swipe actions
     */
    public interface SwipeCallback {
        void onSwipeLeft();
        void onSwipeRight();
    }

    public SwipeGestureListener(SwipeCallback callback) {
        this.callback = callback;
    }

    @Override
    public boolean onDown(MotionEvent e) {
        return true;
    }

    @Override
    public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
        if (e1 == null || e2 == null) return false;

        float diffX = e2.getX() - e1.getX();
        float diffY = e2.getY() - e1.getY();

        // Only detect horizontal swipes (ignore mostly vertical swipes)
        if (Math.abs(diffX) > Math.abs(diffY)) {
            if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                if (diffX > 0) {
                    // Right swipe
                    if (callback != null) {
                        callback.onSwipeRight();
                    }
                } else {
                    // Left swipe
                    if (callback != null) {
                        callback.onSwipeLeft();
                    }
                }
                return true;
            }
        }

        return false;
    }
}
========
 
>>>>>>>> 60c8c3aeddd6979a9fc8ebd5976b5853df2b024f:app/src/main/java/com/example/Wandr/SwipeGestureListener.java
