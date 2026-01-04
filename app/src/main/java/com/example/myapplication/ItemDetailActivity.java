package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.myapplication.data.DBHelper;
import com.example.myapplication.model.Item;
import com.example.myapplication.model.User;

import java.util.List;

public class ItemDetailActivity extends Activity {

    private TextView tvTitle, tvType, tvDesc, tvContact, tvLocation, tvMatchesTitle;
    private Button btnMessage, btnMatches, btnDelete;
    private DBHelper db;
    private long itemId = -1;
    private long userId = -1;
    private Item item;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = new DBHelper(this);

        if (getIntent() != null) {
            itemId = getIntent().getLongExtra("item_id", -1);
            userId = getIntent().getLongExtra("user_id", -1);
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int padding = (int)(16 * getResources().getDisplayMetrics().density);
        root.setPadding(padding,padding,padding,padding);
        root.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        tvTitle = new TextView(this);
        tvType = new TextView(this);
        tvDesc = new TextView(this);
        tvContact = new TextView(this);
        tvLocation = new TextView(this);
        tvMatchesTitle = new TextView(this);

        btnMessage = new Button(this);
        btnMessage.setText("Message Owner");
        btnMatches = new Button(this);
        btnMatches.setText("Show Matches");
        btnDelete = new Button(this);
        btnDelete.setText("Delete Item");

        root.addView(tvTitle);
        root.addView(tvType);
        root.addView(tvDesc);
        root.addView(tvContact);
        root.addView(tvLocation);
        root.addView(btnMessage);
        root.addView(btnMatches);
        root.addView(btnDelete);
        root.addView(tvMatchesTitle);

        ScrollView sv = new ScrollView(this);
        sv.addView(root);
        setContentView(sv);

        btnMessage.setOnClickListener(v -> {
            if (item != null) {
                if (userId == -1) {
                    Toast.makeText(ItemDetailActivity.this, "Please login to message the owner", Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent i = new Intent(ItemDetailActivity.this, ChatActivity.class);
                i.putExtra("item_id", item.getId());
                i.putExtra("to_user", item.getOwnerId());
                i.putExtra("from_user", userId);
                startActivity(i);
            }
        });

        btnMatches.setOnClickListener(v -> {
            if (item != null) showMatches();
        });

        btnDelete.setOnClickListener(v -> {
            if (item != null) {
                boolean ok = db.removeItem(item.getId());
                if (ok) {
                    Toast.makeText(this, "Item removed", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to remove", Toast.LENGTH_SHORT).show();
                }
            }
        });

        if (itemId != -1) loadItem();
    }

    private void loadItem() {
        item = db.getItemById(itemId);
        if (item == null) {
            Toast.makeText(this, "Item not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        tvTitle.setText(item.getTitle());
        tvType.setText(item.getType());
        tvDesc.setText(item.getDescription());
        tvContact.setText("Contact: " + item.getContact());
        tvLocation.setText("Location: " + item.getLocation());

        if (userId == item.getOwnerId()) {
            btnDelete.setVisibility(View.VISIBLE);
        } else {
            User u = db.getUserById(userId);
            if (u != null && u.isAdmin()) btnDelete.setVisibility(View.VISIBLE);
            else btnDelete.setVisibility(View.GONE);
        }
    }

    private void showMatches() {
        List<Item> matches = db.findMatchesForItem(item);
        if (matches == null || matches.isEmpty()) {
            Toast.makeText(this, "No matches found", Toast.LENGTH_SHORT).show();
            tvMatchesTitle.setText("");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Matches:\n");
        for (Item it : matches) {
            sb.append(it.getTitle()).append(" - ").append(it.getLocation()).append("\n");
        }
        tvMatchesTitle.setText(sb.toString());
    }
}
