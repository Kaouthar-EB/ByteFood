package com.warmth.restaurant.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.warmth.restaurant.R;
import com.warmth.restaurant.adapters.MenuAdapter;
import com.warmth.restaurant.models.MenuItem;
import com.warmth.restaurant.network.ApiClient;
import com.warmth.restaurant.network.ApiService;
import com.warmth.restaurant.utils.SessionManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MenuActivity extends BaseActivity implements MenuAdapter.OnMenuItemClickListener {

    private RecyclerView recyclerView;
    private MenuAdapter menuAdapter;
    private SessionManager sessionManager;
    private ApiService apiService;
    private List<MenuItem> menuOfTheDayItems;
    private List<MenuItem> favoriteItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        sessionManager = new SessionManager(this);
        apiService = ApiClient.getClient().create(ApiService.class);
        menuOfTheDayItems = new ArrayList<>();
        favoriteItems = new ArrayList<>();

        initViews();
        setupRecyclerView();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void initViews() {
        ImageButton btnLogout = findViewById(R.id.btnLogout);
        recyclerView = findViewById(R.id.recyclerViewMenu);
        
        btnLogout.setOnClickListener(v -> showLogoutDialog());
        
        setupBottomNavigation(R.id.btnNavMenu);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    sessionManager.logout();
                    Intent intent = new Intent(MenuActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        menuAdapter = new MenuAdapter(this, menuOfTheDayItems, favoriteItems, this);
        recyclerView.setAdapter(menuAdapter);
    }

    private void loadData() {
        loadFullMenuAndSelectDailyItems();
        if (sessionManager.isLoggedIn()) {
            loadFavorites();
        }
    }

    private void loadFullMenuAndSelectDailyItems() {
        apiService.getMenu(null).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null && response.body().get("success").getAsBoolean()) {
                    JsonArray data = response.body().getAsJsonArray("data");
                    Gson gson = new Gson();
                    List<MenuItem> allItems = new ArrayList<>();
                    for (int i = 0; i < data.size(); i++) {
                        allItems.add(gson.fromJson(data.get(i), MenuItem.class));
                    }
                    
                    // --- Logic for Menu of the Day ---
                    // Get popular items (assuming first 4 are popular as in HomeActivity)
                    List<MenuItem> popularItems = allItems.stream().limit(4).collect(Collectors.toList());
                    
                    // Get items that are NOT popular
                    List<MenuItem> nonPopularItems = allItems.stream()
                                                            .filter(item -> !popularItems.contains(item))
                                                            .collect(Collectors.toList());
                    
                    // Shuffle and pick 4 for the menu of the day
                    Collections.shuffle(nonPopularItems);
                    menuOfTheDayItems.clear();
                    menuOfTheDayItems.addAll(nonPopularItems.stream().limit(4).collect(Collectors.toList()));
                    
                    menuAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(MenuActivity.this, "Failed to load menu", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(MenuActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadFavorites() {
        int userId = sessionManager.getUserDetails().getUserId();
        apiService.getFavorites(userId).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null && response.body().get("success").getAsBoolean()) {
                    JsonArray data = response.body().getAsJsonArray("data");
                    Gson gson = new Gson();
                    favoriteItems.clear();
                    for (int i = 0; i < data.size(); i++) {
                        favoriteItems.add(gson.fromJson(data.get(i), MenuItem.class));
                    }
                    menuAdapter.setFavoriteItems(favoriteItems);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) { }
        });
    }

    @Override
    public void onAddToCart(MenuItem menuItem) {
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, "Veuillez vous connecter pour ajouter au panier", Toast.LENGTH_SHORT).show();
            return;
        }
        int userId = sessionManager.getUserDetails().getUserId();
        JsonObject cartData = new JsonObject();
        cartData.addProperty("user_id", userId);
        cartData.addProperty("item_id", menuItem.getItemId());
        cartData.addProperty("quantity", 1);

        apiService.addToCart(cartData).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body().get("success").getAsBoolean()) {
                    Toast.makeText(MenuActivity.this, menuItem.getName() + " a été ajouté au panier", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MenuActivity.this, "Échec de l'ajout au panier", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(MenuActivity.this, "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onFavoriteChanged() {
        if (sessionManager.isLoggedIn()) {
            loadFavorites();
        }
    }
}
