package com.example.myapplication;

import android.app.Activity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.example.myapplication.data.DBHelper;
import com.example.myapplication.model.Item;

public class PostFoundItemActivity extends Activity {

    private EditText etTitle, etDesc, etContact;
    private Button btnPost;
    private DBHelper db;
    private long userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = new DBHelper(this);

        if (getIntent() != null) {
            userId = getIntent().getLongExtra("user_id", -1);
        }

        // Programmatic layout to avoid reliance on generated R resources
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (24 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);
        layout.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        etTitle = new EditText(this);
        etTitle.setHint("Title");
        layout.addView(etTitle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        etDesc = new EditText(this);
        etDesc.setHint("Description");
        layout.addView(etDesc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        etContact = new EditText(this);
        etContact.setHint("Contact info");
        layout.addView(etContact, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        btnPost = new Button(this);
        btnPost.setText("Post Found Item");
        layout.addView(btnPost, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(layout);

        btnPost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doPost();
            }
        });
    }

    private void doPost() {
        if (etTitle == null || etDesc == null || etContact == null || db == null) {
            Toast.makeText(this, "View not initialized", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = etTitle.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        String contact = etContact.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Required");
            return;
        }

        Item it = new Item();
        it.setTitle(title);
        it.setDescription(desc);
        it.setContact(contact);
        it.setType("found");
        it.setOwnerId(userId);

        long id = db.insertItem(it);
        if (id > 0) {
            Toast.makeText(this, "Found item posted", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to post", Toast.LENGTH_SHORT).show();
        }
    }
}
