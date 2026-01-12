package com.warmth.restaurant.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.warmth.restaurant.R;
import com.warmth.restaurant.adapters.OrderHistoryAdapter;
import com.warmth.restaurant.models.Order;
import com.warmth.restaurant.models.User;
import com.warmth.restaurant.network.ApiClient;
import com.warmth.restaurant.network.ApiService;
import com.warmth.restaurant.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderHistoryActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private OrderHistoryAdapter adapter;
    private List<Order> orderList;
    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        
        sessionManager = new SessionManager(this);
        apiService = ApiClient.getClient().create(ApiService.class);
        orderList = new ArrayList<>();

        setupRecyclerView();
        loadOrders();
        
        getSupportActionBar().setTitle("Order History");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderHistoryAdapter(this, orderList);
        recyclerView.setAdapter(adapter);
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadOrders() {
        User user = sessionManager.getUserDetails();
        progressBar.setVisibility(View.VISIBLE);

        Call<JsonObject> call = apiService.getOrders(user.getUserId());
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    JsonObject jsonResponse = response.body();
                    if (jsonResponse.get("success").getAsBoolean()) {
                        JsonArray data = jsonResponse.getAsJsonArray("data");
                        Gson gson = new Gson();
                        orderList.clear();
                        for (int i = 0; i < data.size(); i++) {
                            orderList.add(gson.fromJson(data.get(i), Order.class));
                        }
                        adapter.notifyDataSetChanged();
                    }
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(OrderHistoryActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
