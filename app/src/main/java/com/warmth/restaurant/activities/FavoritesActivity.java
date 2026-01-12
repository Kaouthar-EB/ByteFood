package com.warmth.restaurant.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.warmth.restaurant.R;
import com.warmth.restaurant.adapters.MenuAdapter;
import com.warmth.restaurant.models.CartItem;
import com.warmth.restaurant.models.MenuItem;

public class FavoritesActivity extends BaseActivity implements MenuAdapter.OnMenuItemClickListener {

    private RecyclerView recyclerView;
    private MenuAdapter favoritesAdapter;
    private LinearLayout layoutEmptyFavorites;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initViews();
        setupRecyclerView();
        updateEmptyState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the adapter in case a favorite was removed
        if (favoritesAdapter != null) {
            favoritesAdapter.notifyDataSetChanged();
        }
        updateEmptyState();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewFavorites);
        layoutEmptyFavorites = findViewById(R.id.layoutEmptyFavorites);
        Button btnExploreMenu = findViewById(R.id.btnExploreMenu);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnExploreMenu.setOnClickListener(v -> {
            Intent intent = new Intent(FavoritesActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        });

        setupBottomNavigation(R.id.btnNavFavorites);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        // The adapter now simply displays the static list from HomeActivity
        favoritesAdapter = new MenuAdapter(this, HomeActivity.favoriteItems, this);
        recyclerView.setAdapter(favoritesAdapter);
    }

    private void updateEmptyState() {
        if (HomeActivity.favoriteItems.isEmpty()) {
            layoutEmptyFavorites.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            layoutEmptyFavorites.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onAddToCart(MenuItem menuItem) {
        boolean found = false;
        for (CartItem item : HomeActivity.cartItems) {
            if (item.getMenuItem().getItemId() == menuItem.getItemId()) {
                item.incrementQuantity();
                found = true;
                break;
            }
        }
        if (!found) {
            HomeActivity.cartItems.add(new CartItem(menuItem, 1));
        }
        Toast.makeText(this, menuItem.getName() + " a été ajouté au panier", Toast.LENGTH_SHORT).show();
    }
    
    // This method is called by the adapter when a favorite is toggled
    public void onFavoriteChanged() {
        updateEmptyState();
    }
}
