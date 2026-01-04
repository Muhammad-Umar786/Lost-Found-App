package com.example.myapplication;

import android.app.Activity;
import android.app.AlertDialog;  // ADD THIS IMPORT
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;  // ADD THIS IMPORT for ScaleType
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.myapplication.data.DBHelper;
import com.example.myapplication.model.Item;
import com.example.myapplication.model.User;

import java.util.List;

public class HomeActivity extends Activity {

    private DBHelper db;
    private EditText etSearch;
    private ImageButton ibSearch, ibProfile;
    private long userId = -1;
    private LinearLayout itemsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = new DBHelper(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int padding = (int)(16 * getResources().getDisplayMetrics().density);
        root.setPadding(padding,padding,padding,padding);
        root.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setBackgroundColor(Color.parseColor("#F6F7FB"));

        // Top app bar
        LinearLayout appBar = new LinearLayout(this);
        appBar.setOrientation(LinearLayout.HORIZONTAL);
        appBar.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        appBar.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText("Lost & Found");
        title.setTextSize(20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.parseColor("#222222"));
        LinearLayout.LayoutParams lpTitle = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        appBar.addView(title, lpTitle);

        ibSearch = new ImageButton(this);
        ibSearch.setImageResource(android.R.drawable.ic_menu_search);
        ibSearch.setBackgroundColor(Color.TRANSPARENT);
        appBar.addView(ibSearch);

        ibProfile = new ImageButton(this);
        ibProfile.setImageResource(android.R.drawable.ic_menu_myplaces);
        ibProfile.setBackgroundColor(Color.TRANSPARENT);
        appBar.addView(ibProfile);

        root.addView(appBar);

        // Create FAB for posting - FIXED VERSION
        ImageButton fabPost = new ImageButton(this);
        fabPost.setImageResource(android.R.drawable.ic_menu_add);
        fabPost.setBackgroundColor(Color.parseColor("#4ECDC4"));
        fabPost.setScaleType(ImageView.ScaleType.CENTER_INSIDE);  // ADDED THIS LINE

        LinearLayout.LayoutParams fabParams = new LinearLayout.LayoutParams(
                (int)(56 * getResources().getDisplayMetrics().density),
                (int)(56 * getResources().getDisplayMetrics().density)
        );
        fabParams.gravity = Gravity.END | Gravity.BOTTOM;
        fabParams.setMargins(0, 0, 16, 16);
        fabPost.setLayoutParams(fabParams);
        fabPost.setElevation(8);
        root.addView(fabPost);

        fabPost.setOnClickListener(v -> {
            // Show dialog with options
            showPostOptionsDialog();
        });

        // Welcome
        TextView tvWelcome = new TextView(this);
        tvWelcome.setTextSize(14);
        tvWelcome.setTextColor(Color.parseColor("#333333"));
        tvWelcome.setPadding(0,8,0,8);
        root.addView(tvWelcome);

        // Items list
        itemsContainer = new LinearLayout(this);
        itemsContainer.setOrientation(LinearLayout.VERTICAL);

        ScrollView sv = new ScrollView(this);
        sv.addView(itemsContainer);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        setContentView(root);

        // actions
        ibSearch.setOnClickListener(v -> {
            // focus on a simple inline search dialog (use default EditText prompt)
            showSearchPrompt();
        });

        ibProfile.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, ProfileActivity.class);
            i.putExtra("user_id", userId);
            startActivity(i);
        });

        if (getIntent() != null) {
            userId = getIntent().getLongExtra("user_id", -1);
            if (userId != -1) {
                User u = db.getUserById(userId);
                if (u != null) tvWelcome.setText("Welcome " + u.getName());
            }
        }

        loadItems();
    }

    private void showSearchPrompt() {
        // Simple search via launching an activity-like behavior: ask user with a temporary EditText at top
        if (itemsContainer.getChildCount() > 0 && itemsContainer.getChildAt(0) instanceof EditText) return;
        EditText edt = new EditText(this);
        edt.setHint("Search items...");
        edt.setSingleLine(true);
        itemsContainer.removeAllViews();
        itemsContainer.addView(edt, 0);
        edt.requestFocus();
        edt.setOnEditorActionListener((v, actionId, event) -> {
            String q = edt.getText().toString().trim();
            performSearch(q);
            return true;
        });
    }

    private void loadItems() {
        itemsContainer.removeAllViews();
        List<Item> items = db.getAllItems();
        for (Item it : items) {
            LinearLayout card = makeItemCard(it);
            itemsContainer.addView(card);
        }
    }

    private void performSearch(String q) {
        itemsContainer.removeAllViews();
        List<Item> items;
        if (q == null || q.length() == 0) items = db.getAllItems();
        else items = db.searchItems(q);
        for (Item it : items) {
            LinearLayout card = makeItemCard(it);
            itemsContainer.addView(card);
        }
        int count = items.size();
        if (count == 0) Toast.makeText(this, "No items found", Toast.LENGTH_SHORT).show();
        else Toast.makeText(this, count + " item(s) found", Toast.LENGTH_SHORT).show();
    }

    // ============ ADD THIS METHOD ============
    private void showPostOptionsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("What do you want to post?");

        builder.setItems(new String[]{"Lost Item", "Found Item"}, (dialog, which) -> {
            if (which == 0) {
                // Lost Item
                Intent intent = new Intent(HomeActivity.this, PostLostItemActivity.class);
                intent.putExtra("user_id", userId);
                startActivity(intent);
            } else {
                // Found Item
                Intent intent = new Intent(HomeActivity.this, PostFoundItemActivity.class);
                intent.putExtra("user_id", userId);
                startActivity(intent);
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
    // ============ END OF ADDED METHOD ============

    private LinearLayout makeItemCard(Item it) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20,20,20,20);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0,0,0,16);
        card.setLayoutParams(lp);
        card.setBackgroundColor(Color.WHITE);

        TextView tTitle = new TextView(this);
        tTitle.setText(it.getTitle());
        tTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tTitle.setTextColor(Color.parseColor("#222222"));
        card.addView(tTitle);

        TextView tLoc = new TextView(this);
        tLoc.setText(it.getLocation() == null ? "" : it.getLocation());
        tLoc.setTextColor(Color.parseColor("#666666"));
        card.addView(tLoc);

        TextView tDesc = new TextView(this);
        tDesc.setText(it.getDescription() == null ? "" : it.getDescription());
        tDesc.setTextColor(Color.parseColor("#444444"));
        card.addView(tDesc);

        card.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, ItemDetailActivity.class);
            i.putExtra("item_id", it.getId());
            i.putExtra("user_id", userId);
            startActivity(i);
        });

        return card;
    }
}