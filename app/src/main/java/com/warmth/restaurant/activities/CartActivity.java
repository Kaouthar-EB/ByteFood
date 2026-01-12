package com.warmth.restaurant.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.warmth.restaurant.R;
import com.warmth.restaurant.adapters.CartAdapter;
import com.warmth.restaurant.models.CartItem;
import com.warmth.restaurant.models.User;
import com.warmth.restaurant.network.ApiClient;
import com.warmth.restaurant.network.ApiService;
import com.warmth.restaurant.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartActivity extends BaseActivity implements CartAdapter.OnCartItemInteractionListener {
    private RecyclerView recyclerView;
    private TextView tvSubtotal, tvDelivery, tvTotal, tvClearCart;
    private Button btnPlaceOrder;
    private CartAdapter cartAdapter;
    private SessionManager sessionManager;
    private ApiService apiService;

    private static final double DELIVERY_FEE = 2.99;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        sessionManager = new SessionManager(this);
        apiService = ApiClient.getClient().create(ApiService.class); // Keep for placeOrder

        initViews();
        setupRecyclerView();
        updateTotal();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvDelivery = findViewById(R.id.tvDelivery);
        tvTotal = findViewById(R.id.tvTotal);
        tvClearCart = findViewById(R.id.tvClearCart);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        ImageButton btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
        tvClearCart.setOnClickListener(v -> clearCart());
        btnPlaceOrder.setOnClickListener(v -> showPlaceOrderDialog());
        tvDelivery.setText(String.format("$%.2f", DELIVERY_FEE));

        setupBottomNavigation(R.id.btnNavCart);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(this, HomeActivity.cartItems, this);
        recyclerView.setAdapter(cartAdapter);
    }

    private void updateTotal() {
        double subtotal = 0;
        for (CartItem item : HomeActivity.cartItems) {
            subtotal += item.getSubtotal();
        }

        double total = subtotal + (HomeActivity.cartItems.isEmpty() ? 0 : DELIVERY_FEE);

        tvSubtotal.setText(String.format("$%.2f", subtotal));
        tvTotal.setText(String.format("$%.2f", total));

        btnPlaceOrder.setText(String.format("Commander • $%.2f", total));
        btnPlaceOrder.setEnabled(!HomeActivity.cartItems.isEmpty());
    }

    // --- Reverted to simple list manipulation ---
    @Override
    public void onIncrement(CartItem item) {
        item.incrementQuantity();
        cartAdapter.notifyDataSetChanged();
        updateTotal();
    }

    @Override
    public void onDecrement(CartItem item) {
        item.decrementQuantity();
        if (item.getQuantity() == 0) {
            HomeActivity.cartItems.remove(item);
        }
        cartAdapter.notifyDataSetChanged();
        updateTotal();
    }

    @Override
    public void onDelete(CartItem item) {
        HomeActivity.cartItems.remove(item);
        cartAdapter.notifyDataSetChanged();
        updateTotal();
    }

    private void clearCart() {
        if (!HomeActivity.cartItems.isEmpty()) {
            HomeActivity.cartItems.clear();
            cartAdapter.notifyDataSetChanged();
            updateTotal();
        }
    }

    // The Place Order functionality will still use the API
    private void showPlaceOrderDialog() {
        if (HomeActivity.cartItems.isEmpty()) {
            Toast.makeText(this, "Votre panier est vide", Toast.LENGTH_SHORT).show();
            return;
        }
        User user = sessionManager.getUserDetails();
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_place_order, null);

        EditText etAddress = view.findViewById(R.id.etAddress);
        EditText etPhone = view.findViewById(R.id.etPhone);
        EditText etNotes = view.findViewById(R.id.etNotes);

        if (user.getAddress() != null) etAddress.setText(user.getAddress());
        if (user.getPhone() != null) etPhone.setText(user.getPhone());

        new AlertDialog.Builder(this)
            .setTitle("Confirmer la commande")
            .setView(view)
            .setPositiveButton("Commander", (dialog, which) -> {
                String address = etAddress.getText().toString();
                String phone = etPhone.getText().toString();
                String notes = etNotes.getText().toString();
                if (address.isEmpty() || phone.isEmpty()) {
                    Toast.makeText(this, "L'adresse et le téléphone sont requis", Toast.LENGTH_SHORT).show();
                    return;
                }
                placeOrder(user.getUserId(), address, phone, notes);
            })
            .setNegativeButton("Annuler", null)
            .show();
    }

    private void placeOrder(int userId, String address, String phone, String notes) {
        JsonObject orderData = new JsonObject();
        orderData.addProperty("user_id", userId);
        orderData.addProperty("delivery_address", address);
        orderData.addProperty("phone", phone);
        orderData.addProperty("notes", notes);

        double subtotal = 0;
        JsonArray itemsArray = new JsonArray();
        for (CartItem item : HomeActivity.cartItems) {
            JsonObject itemObj = new JsonObject();
            itemObj.addProperty("item_id", item.getMenuItem().getItemId());
            itemObj.addProperty("quantity", item.getQuantity());
            itemObj.addProperty("price", item.getMenuItem().getPrice());
            itemsArray.add(itemObj);
            subtotal += item.getSubtotal();
        }

        orderData.addProperty("total_amount", subtotal + DELIVERY_FEE);
        orderData.add("items", itemsArray);

        apiService.placeOrder(orderData).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null && response.body().get("success").getAsBoolean()) {
                    Toast.makeText(CartActivity.this, "Commande passée avec succès !", Toast.LENGTH_LONG).show();
                    HomeActivity.cartItems.clear(); // Clear local cart
                    finish();
                } else {
                    Toast.makeText(CartActivity.this, "Échec de la commande", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(CartActivity.this, "Erreur réseau: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
