package com.warmth.restaurant.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.warmth.restaurant.R;
import com.warmth.restaurant.adapters.MenuAdapter;
import com.warmth.restaurant.models.CartItem;
import com.warmth.restaurant.models.MenuItem;
import com.warmth.restaurant.models.User;
import com.warmth.restaurant.network.ApiClient;
import com.warmth.restaurant.network.ApiService;
import com.warmth.restaurant.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends BaseActivity implements MenuAdapter.OnMenuItemClickListener {
    private RecyclerView recyclerView;
    private RecyclerView rvPopular;
    private ProgressBar progressBar;
    private TextView tvWelcome, tvQuestion, tvCatTitle, tvAllDishesTitle;
    private LinearLayout layoutPopularTitle;
    private HorizontalScrollView hsvCategories;
    private EditText etSearch;
    private ImageButton btnBackSearch;
    private Button btnLogout;

    private MenuAdapter menuAdapter;
    private MenuAdapter popularAdapter;

    private List<MenuItem> allMenuItems;
    private List<MenuItem> displayedMenuItems;
    private List<MenuItem> popularMenuItems;

    // --- Lists are now static again ---
    public static List<CartItem> cartItems = new ArrayList<>();
    public static List<MenuItem> favoriteItems = new ArrayList<>();

    private SessionManager sessionManager;
    private ApiService apiService;

    private LinearLayout btnCatAll, btnCatPizza, btnCatBurger, btnCatDessert, btnCatPasta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initViews();
        sessionManager = new SessionManager(this);
        apiService = ApiClient.getClient().create(ApiService.class);

        allMenuItems = new ArrayList<>();
        displayedMenuItems = new ArrayList<>();
        popularMenuItems = new ArrayList<>();

        User user = sessionManager.getUserDetails();
        if (user != null && user.getFullName() != null) {
            tvWelcome.setText("Bonjour 👋\nHello, " + user.getFullName());
        } else {
             tvWelcome.setText("Bonjour 👋\nHello, Guest");
        }

        setupRecyclerView();
        setupPopularRecyclerView();
        setupBottomNavigation(R.id.btnNavHome);
        setupCategories();
        setupSearch();
        
        loadMenuItems();

        updateCategoryUI("All");

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        rvPopular = findViewById(R.id.rvPopular);
        progressBar = findViewById(R.id.progressBar);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvCatTitle = findViewById(R.id.tvCatTitle);
        tvAllDishesTitle = findViewById(R.id.tvAllDishesTitle);
        layoutPopularTitle = findViewById(R.id.layoutPopularTitle);
        hsvCategories = findViewById(R.id.hsvCategories);
        etSearch = findViewById(R.id.etSearch);
        btnBackSearch = findViewById(R.id.btnBackSearch);
        btnLogout = findViewById(R.id.btnLogout);

        btnCatAll = findViewById(R.id.btnCatAll);
        btnCatPizza = findViewById(R.id.btnCatPizza);
        btnCatBurger = findViewById(R.id.btnCatBurger);
        btnCatDessert = findViewById(R.id.btnCatDessert);
        btnCatPasta = findViewById(R.id.btnCatPasta);
    }

    private void setupCategories() {
        btnCatAll.setOnClickListener(v -> { filterMenu("All"); updateCategoryUI("All"); });
        btnCatPizza.setOnClickListener(v -> { filterMenu("Pizza"); updateCategoryUI("Pizza"); });
        btnCatBurger.setOnClickListener(v -> { filterMenu("Burger"); updateCategoryUI("Burger"); });
        btnCatDessert.setOnClickListener(v -> { filterMenu("Dessert"); updateCategoryUI("Dessert"); });
        btnCatPasta.setOnClickListener(v -> { filterMenu("Pasta"); updateCategoryUI("Pasta"); });
    }

    private void updateCategoryUI(String selectedCategory) {
        // Simplified and removed reference to Fries
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                boolean isSearching = s.length() > 0;
                toggleSectionsVisibility(!isSearching);
                filterMenuBySearch(s.toString());
                btnBackSearch.setVisibility(isSearching ? View.VISIBLE : View.GONE);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        btnBackSearch.setOnClickListener(v -> etSearch.setText(""));
    }

    private void toggleSectionsVisibility(boolean show) {
        int visibility = show ? View.VISIBLE : View.GONE;
        tvWelcome.setVisibility(visibility);
        tvQuestion.setVisibility(visibility);
        layoutPopularTitle.setVisibility(visibility);
        rvPopular.setVisibility(visibility);
        tvCatTitle.setVisibility(visibility);
        hsvCategories.setVisibility(visibility);
        tvAllDishesTitle.setVisibility(View.VISIBLE);
    }

    private void filterMenu(String category) {
        displayedMenuItems.clear();
        if (category.equals("All")) {
            displayedMenuItems.addAll(allMenuItems);
        } else {
            for (MenuItem item : allMenuItems) {
                if (category.equalsIgnoreCase(item.getCategory())) {
                    displayedMenuItems.add(item);
                }
            }
        }
        menuAdapter.notifyDataSetChanged();
        tvAllDishesTitle.setText(category.equals("All") ? "Nos Plats" : category);
    }

    private void filterMenuBySearch(String query) {
        displayedMenuItems.clear();
        if (query.isEmpty()) {
            displayedMenuItems.addAll(allMenuItems);
        } else {
            for (MenuItem item : allMenuItems) {
                if (item.getName().toLowerCase().contains(query.toLowerCase())) {
                    displayedMenuItems.add(item);
                }
            }
        }
        menuAdapter.notifyDataSetChanged();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.setNestedScrollingEnabled(false);
        menuAdapter = new MenuAdapter(this, displayedMenuItems, this);
        recyclerView.setAdapter(menuAdapter);
    }

    private void setupPopularRecyclerView() {
        rvPopular.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        popularAdapter = new MenuAdapter(this, popularMenuItems, this, true);
        rvPopular.setAdapter(popularAdapter);
    }

    private void loadMenuItems() {
        progressBar.setVisibility(View.VISIBLE);
        apiService.getMenu(null).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().get("success").getAsBoolean()) {
                    JsonArray data = response.body().getAsJsonArray("data");
                    Gson gson = new Gson();
                    allMenuItems.clear();
                    for (int i = 0; i < data.size(); i++) {
                        allMenuItems.add(gson.fromJson(data.get(i), MenuItem.class));
                    }
                    filterMenu("All");
                    populatePopularItems();
                } else {
                    Toast.makeText(HomeActivity.this, "Failed to load menu", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(HomeActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populatePopularItems() {
        popularMenuItems.clear();
        if (allMenuItems.size() >= 4) {
            popularMenuItems.add(allMenuItems.get(0));
            popularMenuItems.add(allMenuItems.get(1));
            popularMenuItems.add(allMenuItems.get(2));
            popularMenuItems.add(allMenuItems.get(3));
        } else {
            popularMenuItems.addAll(allMenuItems);
        }
        if(popularAdapter != null) popularAdapter.notifyDataSetChanged();
    }

    @Override
    public void onAddToCart(MenuItem menuItem) {
        // Reverted to simple static list logic
        boolean found = false;
        for (CartItem item : cartItems) {
            if (item.getMenuItem().getItemId() == menuItem.getItemId()) {
                item.incrementQuantity();
                found = true;
                break;
            }
        }
        if (!found) {
            cartItems.add(new CartItem(menuItem, 1));
        }
        Toast.makeText(this, menuItem.getName() + " a été ajouté au panier", Toast.LENGTH_SHORT).show();
    }
    
    // No longer need onFavoriteChanged as the adapter handles it directly with the static list
}
