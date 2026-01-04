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
import com.example.myapplication.model.User;

public class ProfileActivity extends Activity {

    private EditText etName, etContact, etPic;
    private Button btnSave;
    private DBHelper db;
    private long userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = new DBHelper(this);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int)(24 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);
        layout.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        etName = new EditText(this);
        etName.setHint("Name");
        layout.addView(etName, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        etContact = new EditText(this);
        etContact.setHint("Contact");
        layout.addView(etContact, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        etPic = new EditText(this);
        etPic.setHint("Profile Pic URL");
        layout.addView(etPic, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        btnSave = new Button(this);
        btnSave.setText("Save");
        layout.addView(btnSave, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(layout);

        if (getIntent() != null) {
            userId = getIntent().getLongExtra("user_id", -1);
        }

        if (userId != -1) {
            User u = db.getUserById(userId);
            if (u != null) {
                etName.setText(u.getName());
                etContact.setText(u.getContact());
                etPic.setText(u.getProfilePic());
            }
        }

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etName.getText().toString().trim();
                String contact = etContact.getText().toString().trim();
                String pic = etPic.getText().toString().trim();
                if (TextUtils.isEmpty(name)) { etName.setError("Required"); return; }
                User u = new User();
                u.setId(userId);
                u.setName(name);
                u.setContact(contact);
                u.setProfilePic(pic);
                boolean ok = db.updateUser(u);
                if (ok) {
                    Toast.makeText(ProfileActivity.this, "Profile updated", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(ProfileActivity.this, "Failed to update", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
