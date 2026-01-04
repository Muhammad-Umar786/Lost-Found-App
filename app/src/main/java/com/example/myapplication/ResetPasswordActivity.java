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
import android.widget.ProgressBar;
import android.widget.Toast;

import com.example.myapplication.data.DBHelper;

public class ResetPasswordActivity extends Activity {
    private EditText etEmail, etNewPassword, etConfirmPassword;
    private Button btnReset;
    private ProgressBar progress;
    private DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // initialize DB helper
        db = new DBHelper(this);

        // Create a simple programmatic layout so we don't depend on R / XML resources
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        layout.setPadding(24, 24, 24, 24);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        etEmail = new EditText(this);
        etEmail.setHint("Email");
        layout.addView(etEmail, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        etNewPassword = new EditText(this);
        etNewPassword.setHint("New password");
        layout.addView(etNewPassword, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        etConfirmPassword = new EditText(this);
        etConfirmPassword.setHint("Confirm password");
        layout.addView(etConfirmPassword, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        btnReset = new Button(this);
        btnReset.setText("Reset Password");
        layout.addView(btnReset, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        progress = new ProgressBar(this);
        progress.setVisibility(View.GONE);
        layout.addView(progress, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(layout);

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doReset();
            }
        });
    }

    private void doReset() {
        if (etEmail == null || etNewPassword == null || etConfirmPassword == null || btnReset == null || progress == null) {
            Toast.makeText(this, "View not initialized", Toast.LENGTH_SHORT).show();
            return;
        }

        String email = etEmail.getText().toString().trim();
        String p1 = etNewPassword.getText().toString();
        String p2 = etConfirmPassword.getText().toString();

        if (TextUtils.isEmpty(email)) { etEmail.setError("Required"); return; }
        if (TextUtils.isEmpty(p1)) { etNewPassword.setError("Required"); return; }
        if (!p1.equals(p2)) { etConfirmPassword.setError("Passwords do not match"); return; }

        progress.setVisibility(View.VISIBLE);
        btnReset.setEnabled(false);

        boolean ok = false;
        try {
            ok = db.updateUserPasswordByEmail(email, p1);
        } catch (Exception ex) {
            Toast.makeText(this, "Error updating password: " + ex.getMessage(), Toast.LENGTH_LONG).show();
        }

        progress.setVisibility(View.GONE);
        btnReset.setEnabled(true);

        if (ok) {
            Toast.makeText(this, "Password updated. You can now login with new password.", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "No user with that email found.", Toast.LENGTH_LONG).show();
        }
    }
}
