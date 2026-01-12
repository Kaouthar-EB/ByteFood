package com.warmth.restaurant.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.gson.JsonObject;
import com.warmth.restaurant.R;
import com.warmth.restaurant.models.MenuItem;
import com.warmth.restaurant.network.ApiClient;
import com.warmth.restaurant.network.ApiService;
import com.warmth.restaurant.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FoodDetailActivity extends AppCompatActivity {

    private ImageView imgFood;
    private TextView tvName, tvPrice, tvDescription, tvQuantity, tvTotalPrice;
    private ImageButton btnPlus, btnMinus, btnBack, btnFavoriteDetail;
    private Button btnAddToCart;

    private int quantity = 1;
    private double basePrice = 0.0;
    private MenuItem currentItem;
    private ApiService apiService;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        apiService = ApiClient.getClient().create(ApiService.class);
        sessionManager = new SessionManager(this);

        initViews();
        retrieveData();
        setupListeners();
    }

    private void initViews() {
        imgFood = findViewById(R.id.detailImage);
        tvName = findViewById(R.id.detailName);
        tvPrice = findViewById(R.id.detailPrice);
        tvDescription = findViewById(R.id.detailDescription);
        tvQuantity = findViewById(R.id.tvQuantity);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        btnPlus = findViewById(R.id.btnPlus);
        btnMinus = findViewById(R.id.btnMinus);
        btnBack = findViewById(R.id.btnBack);
        btnFavoriteDetail = findViewById(R.id.btnFavoriteDetail);
        btnAddToCart = findViewById(R.id.btnAddToCartDetail);
    }

    private void retrieveData() {
        if (getIntent() != null && getIntent().hasExtra("menuItem")) {
            currentItem = (MenuItem) getIntent().getSerializableExtra("menuItem");
            basePrice = currentItem.getPrice();

            tvName.setText(currentItem.getName());
            tvDescription.setText(currentItem.getDescription());
            tvPrice.setText(String.format("$%.2f", basePrice));

            Glide.with(this)
                    .load(currentItem.getImageUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(imgFood);

            updatePrice();
        } else {
            Toast.makeText(this, "Impossible de charger les détails de l'article.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnPlus.setOnClickListener(v -> {
            quantity++;
            updatePrice();
        });

        btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                updatePrice();
            }
        });

        btnFavoriteDetail.setOnClickListener(v -> toggleFavorite());

        btnAddToCart.setOnClickListener(v -> addToCart());
    }

    private void updatePrice() {
        tvQuantity.setText(String.valueOf(quantity));
        double total = basePrice * quantity;
        tvTotalPrice.setText(String.format("$%.2f", total));
    }

    private void addToCart() {
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, "Veuillez vous connecter pour ajouter au panier", Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = sessionManager.getUserDetails().getUserId();
        JsonObject cartData = new JsonObject();
        cartData.addProperty("user_id", userId);
        cartData.addProperty("item_id", currentItem.getItemId());
        cartData.addProperty("quantity", quantity);

        apiService.addToCart(cartData).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body().get("success").getAsBoolean()) {
                    Toast.makeText(FoodDetailActivity.this, "Ajouté au panier !", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(FoodDetailActivity.this, "Échec de l'ajout au panier", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(FoodDetailActivity.this, "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleFavorite() {
        // TODO: Implement favorite toggling with API call, similar to MenuAdapter
        Toast.makeText(this, "La fonctionnalité des favoris sera bientôt disponible !", Toast.LENGTH_SHORT).show();
    }
}
