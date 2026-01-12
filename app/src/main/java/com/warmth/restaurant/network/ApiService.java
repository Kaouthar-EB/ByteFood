package com.warmth.restaurant.network;

import com.warmth.restaurant.models.User;
import com.google.gson.JsonObject;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Query;

public interface ApiService {

    @POST("api/login.php")
    Call<JsonObject> login(@Body User user);

    @POST("api/register.php")
    Call<JsonObject> register(@Body User user);

    @GET("api/get_menu.php")
    Call<JsonObject> getMenu(@Query("category") String category);

    @POST("api/place_order.php")
    Call<JsonObject> placeOrder(@Body JsonObject orderData);

    @GET("api/get_orders.php")
    Call<JsonObject> getOrders(@Query("user_id") int userId);

    // Favorites
    @GET("api/get_favorites.php")
    Call<JsonObject> getFavorites(@Query("user_id") int userId);

    @POST("api/add_to_favorites.php")
    Call<JsonObject> addToFavorites(@Body JsonObject favoriteData);

    @DELETE("api/remove_from_favorites.php")
    Call<JsonObject> removeFromFavorites(@Query("user_id") int userId, @Query("item_id") int itemId);

    // Cart
    @GET("api/get_cart.php")
    Call<JsonObject> getCart(@Query("user_id") int userId);

    @POST("api/add_to_cart.php")
    Call<JsonObject> addToCart(@Body JsonObject cartData);

    @PUT("api/update_cart_item.php")
    Call<JsonObject> updateCartItem(@Body JsonObject cartData);

    @DELETE("api/remove_from_cart.php")
    Call<JsonObject> removeFromCart(@Query("user_id") int userId, @Query("item_id") int itemId);
}
