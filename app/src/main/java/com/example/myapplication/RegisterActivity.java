package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.PasswordTransformationMethod;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.myapplication.data.DBHelper;
import com.example.myapplication.model.User;

public class RegisterActivity extends Activity {

    private EditText etName, etEmail, etPassword, etContact;
    private ImageButton ibShowPassword;
    private Button btnRegister;
    private DBHelper db;
    private boolean passwordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = new DBHelper(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F6F7FB"));
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);
        root.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView tvTitle = new TextView(this);
        tvTitle.setText("Create Account");
        tvTitle.setTextSize(24);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvTitle.setTextColor(Color.parseColor("#222222"));
        tvTitle.setGravity(Gravity.CENTER_HORIZONTAL);
        root.addView(tvTitle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView tvSub = new TextView(this);
        tvSub.setText("Register to access the app");
        tvSub.setTextSize(14);
        tvSub.setTextColor(Color.parseColor("#666666"));
        tvSub.setGravity(Gravity.CENTER_HORIZONTAL);
        tvSub.setPadding(0,8,0,16);
        root.addView(tvSub);

        LinearLayout.LayoutParams lpFull = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpFull.setMargins(0, 0, 0, 12);

        etName = new EditText(this);
        etName.setHint("Full name");
        etName.setBackgroundColor(Color.WHITE);
        etName.setPadding(pad/2,pad/2,pad/2,pad/2);
        root.addView(etName, lpFull);

        etEmail = new EditText(this);
        etEmail.setHint("Email");
        etEmail.setBackgroundColor(Color.WHITE);
        etEmail.setPadding(pad/2,pad/2,pad/2,pad/2);
        root.addView(etEmail, lpFull);

        // Password row with toggle
        LinearLayout passRow = new LinearLayout(this);
        passRow.setOrientation(LinearLayout.HORIZONTAL);
        passRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        etPassword = new EditText(this);
        etPassword.setHint("Password");
        etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
        etPassword.setBackgroundColor(Color.WHITE);
        etPassword.setPadding(pad/2,pad/2,pad/2,pad/2);
        LinearLayout.LayoutParams lpPass = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        passRow.addView(etPassword, lpPass);

        ibShowPassword = new ImageButton(this);
        ibShowPassword.setImageResource(android.R.drawable.ic_menu_view);
        ibShowPassword.setBackgroundColor(Color.TRANSPARENT);
        int iconSize = (int)(36 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams lpIcon = new LinearLayout.LayoutParams(iconSize, iconSize);
        lpIcon.setMargins(12,0,0,0);
        passRow.addView(ibShowPassword, lpIcon);

        root.addView(passRow, lpFull);

        ibShowPassword.setOnClickListener(v -> togglePasswordVisibility());

        etContact = new EditText(this);
        etContact.setHint("Contact (optional)");
        etContact.setBackgroundColor(Color.WHITE);
        etContact.setPadding(pad/2,pad/2,pad/2,pad/2);
        root.addView(etContact, lpFull);

        btnRegister = new Button(this);
        btnRegister.setText("Create account");
        btnRegister.setBackgroundColor(Color.parseColor("#2E86AB"));
        btnRegister.setTextColor(Color.WHITE);
        root.addView(btnRegister, lpFull);

        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(spacer);

        setContentView(root);

        btnRegister.setOnClickListener(v -> doRegister());
    }

    private void togglePasswordVisibility() {
        if (!passwordVisible) {
            etPassword.setTransformationMethod(null);
            passwordVisible = true;
        } else {
            etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            passwordVisible = false;
        }
        etPassword.setSelection(etPassword.getText().length());
    }

    private void doRegister() {
        if (etName == null || etEmail == null || etPassword == null) {
            Toast.makeText(this, "View not initialized", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString();
        String contact = etContact.getText().toString().trim();

        if (TextUtils.isEmpty(name)) { etName.setError("Required"); return; }
        if (TextUtils.isEmpty(email)) { etEmail.setError("Required"); return; }
        if (TextUtils.isEmpty(pass)) { etPassword.setError("Required"); return; }

        User existing = db.getUserByEmail(email);
        if (existing != null) {
            Toast.makeText(this, "Email already registered", Toast.LENGTH_SHORT).show();
            return;
        }

        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(pass);
        u.setContact(contact);
        long id = db.insertUser(u);
        if (id > 0) {
            Toast.makeText(this, "Registered successfully", Toast.LENGTH_SHORT).show();
            Intent i = new Intent(this, HomeActivity.class);
            i.putExtra("user_id", id);
            startActivity(i);
            finish();
        } else {
            Toast.makeText(this, "Failed to register", Toast.LENGTH_SHORT).show();
        }
    }
}
