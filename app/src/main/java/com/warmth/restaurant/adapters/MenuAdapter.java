package com.warmth.restaurant.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.warmth.restaurant.R;
import com.warmth.restaurant.activities.FoodDetailActivity;
import com.warmth.restaurant.activities.HomeActivity;
import com.warmth.restaurant.models.MenuItem;
import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {
    private Context context;
    private List<MenuItem> menuItems;
    private OnMenuItemClickListener listener;
    private boolean isPopular;

    public interface OnMenuItemClickListener {
        void onAddToCart(MenuItem menuItem);
    }

    // Simplified constructor
    public MenuAdapter(Context context, List<MenuItem> menuItems, OnMenuItemClickListener listener) {
        this(context, menuItems, listener, false);
    }

    // Secondary constructor for popular items
    public MenuAdapter(Context context, List<MenuItem> menuItems, OnMenuItemClickListener listener, boolean isPopular) {
        this.context = context;
        this.menuItems = menuItems;
        this.listener = listener;
        this.isPopular = isPopular;
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = isPopular ? R.layout.item_popular : R.layout.item_menu;
        View view = LayoutInflater.from(context).inflate(layoutId, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        MenuItem item = menuItems.get(position);

        holder.tvName.setText(item.getName());
        holder.tvPrice.setText(String.format("$%.2f", item.getPrice()));

        if (holder.tvTime != null) {
            holder.tvTime.setText("15-20 min");
        }

        Glide.with(context)
                .load(item.getImageUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(holder.ivImage);

        holder.ivImage.setOnClickListener(v -> {
            Intent intent = new Intent(context, FoodDetailActivity.class);
            intent.putExtra("menuItem", item); // Pass the serializable object
            context.startActivity(intent);
        });

        holder.btnAddToCart.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAddToCart(item);
            }
        });

        // --- Reverted Favorite Logic ---
        updateFavoriteIcon(holder.btnFavorite, item);

        holder.btnFavorite.setOnClickListener(v -> {
            // Use the static list from HomeActivity again
            if (HomeActivity.favoriteItems.contains(item)) {
                HomeActivity.favoriteItems.remove(item);
                Toast.makeText(context, item.getName() + " retiré des favoris", Toast.LENGTH_SHORT).show();
            } else {
                HomeActivity.favoriteItems.add(item);
                Toast.makeText(context, item.getName() + " ajouté aux favoris", Toast.LENGTH_SHORT).show();
            }
            // Visually update the icon immediately
            updateFavoriteIcon(holder.btnFavorite, item);

            // If the listener is in FavoritesActivity, notify it to update itself
            if (context instanceof FavoritesActivity) {
                ((FavoritesActivity) context).onFavoriteChanged();
            }
        });
    }

    // This method now relies on the static list from HomeActivity
    private void updateFavoriteIcon(ImageButton btn, MenuItem item) {
        if (HomeActivity.favoriteItems != null && HomeActivity.favoriteItems.contains(item)) {
            btn.setColorFilter(ContextCompat.getColor(context, R.color.primary_red));
        } else {
            btn.setColorFilter(ContextCompat.getColor(context, R.color.text_white));
        }
    }

    @Override
    public int getItemCount() {
        return menuItems.size();
    }

    static class MenuViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvPrice, tvTime;
        ImageButton btnAddToCart, btnFavorite;

        public MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.imgFood);
            tvName = itemView.findViewById(R.id.tvFoodName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvTime = itemView.findViewById(R.id.tvTime);
            btnAddToCart = itemView.findViewById(R.id.btnAdd);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
        }
    }
}
