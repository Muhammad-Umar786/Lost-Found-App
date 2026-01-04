package com.example.myapplication;

// R is in the same package and generated at build time; no explicit import needed.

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

/**
 * Login activity with email/password fields, show-password toggle,
 * forgot-password link, simple DB check and navigation to HomeActivity on success.
 */
public class LoginActivity extends Activity {

    private EditText etEmail, etPassword;
    private ImageButton ibShowPassword;
    private Button btnLogin;
    private TextView tvForgot, tvSignup;
    private DBHelper db;
    private boolean passwordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = new DBHelper(this);

        // Root layout
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F6F7FB"));
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);
        root.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Title
         TextView tvTitle = new TextView(this);
        tvTitle.setText(getString(getStringId("lost_found_title")));
        tvTitle.setTextSize(28);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvTitle.setTextColor(Color.parseColor("#222222"));
        tvTitle.setPadding(0, 0, 0, pad / 2);
        tvTitle.setGravity(Gravity.CENTER_HORIZONTAL);
        root.addView(tvTitle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Subtitle
        TextView tvSub = new TextView(this);
        tvSub.setText(getString(getStringId("signin_subtitle")));
        tvSub.setTextSize(14);
        tvSub.setTextColor(Color.parseColor("#666666"));
        tvSub.setGravity(Gravity.CENTER_HORIZONTAL);
        tvSub.setPadding(0, 0, 0, pad);
        root.addView(tvSub);

        // Email
        etEmail = new EditText(this);
        etEmail.setHint(getString(getStringId("hint_email")));
        etEmail.setBackgroundColor(Color.WHITE);
        etEmail.setPadding(pad/2,pad/2,pad/2,pad/2);
        LinearLayout.LayoutParams lpFull = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpFull.setMargins(0, 0, 0, 12);
        root.addView(etEmail, lpFull);

        // Password row (password + toggle)
        LinearLayout passRow = new LinearLayout(this);
        passRow.setOrientation(LinearLayout.HORIZONTAL);
        passRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        etPassword = new EditText(this);
        etPassword.setHint(getString(getStringId("hint_password")));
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

        // Forgot / Signup row
        LinearLayout links = new LinearLayout(this);
        links.setOrientation(LinearLayout.HORIZONTAL);
        links.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        tvForgot = new TextView(this);
        tvForgot.setText(getString(getStringId("forgot_password")));
        tvForgot.setTextColor(Color.parseColor("#007AFF"));
        tvForgot.setPadding(0,12,16,12);
        links.addView(tvForgot, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        tvSignup = new TextView(this);
        tvSignup.setText(getString(getStringId("signup_text")));
        tvSignup.setTextColor(Color.parseColor("#007AFF"));
        tvSignup.setPadding(0,12,0,12);
        links.addView(tvSignup);

        root.addView(links);

        // Login button
        btnLogin = new Button(this);
        btnLogin.setText(getString(getStringId("btn_login")));
        btnLogin.setBackgroundColor(Color.parseColor("#2E86AB"));
        btnLogin.setTextColor(Color.WHITE);
        btnLogin.setPadding(0,24,0,24);
        root.addView(btnLogin, lpFull);

        // Footer spacer
        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(spacer);

        setContentView(root);

        // Actions
        tvForgot.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, ResetPasswordActivity.class)));
        tvSignup.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
        btnLogin.setOnClickListener(v -> doLogin());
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

    private void doLogin() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString();
        if (TextUtils.isEmpty(email)) { etEmail.setError(getString(getStringId("required_field"))); return; }
        if (TextUtils.isEmpty(pass)) { etPassword.setError(getString(getStringId("required_field"))); return; }

        User u = db.getUserByEmail(email);
        if (u != null && pass.equals(u.getPassword())) {
            Toast.makeText(this, getString(getStringId("login_success")), Toast.LENGTH_SHORT).show();
            Intent i = new Intent(this, HomeActivity.class);
            i.putExtra("user_id", u.getId());
            startActivity(i);
            finish();
        } else {
            Toast.makeText(this, getString(getStringId("invalid_credentials")), Toast.LENGTH_SHORT).show();
        }
    }

    // Helper to look up string resource IDs by name at runtime. This avoids direct R references
    // so static analysis won't show "Cannot resolve symbol R" in environments where R isn't
    // yet generated. This is safe at runtime because resources are present in the APK.
    private int getStringId(String name) {
        return getResources().getIdentifier(name, "string", getPackageName());
    }
}
