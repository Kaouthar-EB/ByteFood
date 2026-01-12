package com.warmth.restaurant.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.warmth.restaurant.R;

public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    /**
     * Sets up the bottom navigation behavior and UI state.
     * @param activeNavId The ID of the currently active navigation button (e.g., R.id.btnNavHome).
     */
    protected void setupBottomNavigation(int activeNavId) {
        // Set click listeners for all navigation buttons.
        // The FLAG_ACTIVITY_REORDER_TO_FRONT ensures that we don't create a new instance of an activity if it already exists in the stack.
        findViewById(R.id.btnNavHome).setOnClickListener(v -> 
            startActivity(new Intent(this, HomeActivity.class).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)));

        findViewById(R.id.btnNavMenu).setOnClickListener(v -> 
            startActivity(new Intent(this, MenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)));

        findViewById(R.id.btnNavFavorites).setOnClickListener(v -> 
            startActivity(new Intent(this, FavoritesActivity.class).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)));

        findViewById(R.id.btnNavCart).setOnClickListener(v -> 
            startActivity(new Intent(this, CartActivity.class).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)));

        // Update the visual state of all buttons
        updateNavUI(activeNavId);
    }

    private void updateNavUI(int activeNavId) {
        // Reset all buttons to their inactive state first
        setNavState(R.id.btnNavHome, false);
        setNavState(R.id.btnNavMenu, false);
        setNavState(R.id.btnNavFavorites, false);
        setNavState(R.id.btnNavCart, false);

        // Then, set the current one to be active
        setNavState(activeNavId, true);
    }

    /**
     * Helper method to change the visual state of a single navigation button.
     * This is safer as it finds each view by its specific ID.
     */
    private void setNavState(int navButtonId, boolean isActive) {
        // Determine which specific views to update based on the button ID
        int iconId = -1, textId = -1, indicatorId = -1;
        if (navButtonId == R.id.btnNavHome) {
            iconId = R.id.ivNavHome;
            textId = R.id.tvNavHome;
            indicatorId = R.id.indicatorNavHome;
        } else if (navButtonId == R.id.btnNavMenu) {
            iconId = R.id.ivNavMenu;
            textId = R.id.tvNavMenu;
            indicatorId = R.id.indicatorNavMenu;
        } else if (navButtonId == R.id.btnNavFavorites) {
            iconId = R.id.ivNavFavorites;
            textId = R.id.tvNavFavorites;
            indicatorId = R.id.indicatorNavFavorites;
        } else if (navButtonId == R.id.btnNavCart) {
            iconId = R.id.ivNavCart;
            textId = R.id.tvNavCart;
            indicatorId = R.id.indicatorNavCart;
        }

        if (iconId == -1) return; // Exit if the ID is not a valid nav button

        ImageView icon = findViewById(iconId);
        TextView text = findViewById(textId);
        View indicator = findViewById(indicatorId);

        if (icon == null || text == null || indicator == null) return; // Safety check

        // Set color and visibility based on the active state
        int color = ContextCompat.getColor(this, isActive ? R.color.primary_red : R.color.text_grey);
        icon.setColorFilter(color);
        text.setTextColor(color);
        indicator.setVisibility(isActive ? View.VISIBLE : View.GONE);
    }
}
