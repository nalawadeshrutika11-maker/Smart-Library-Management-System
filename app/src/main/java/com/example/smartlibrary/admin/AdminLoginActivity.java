package com.example.smartlibrary.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.smartlibrary.R;
import com.example.smartlibrary.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class AdminLoginActivity extends AppCompatActivity {
    private TextInputEditText etEmail, etPassword;
    private FirebaseAuth mAuth;
    private static final String ADMIN_EMAIL = "admin@library.com";
    private static final String ADMIN_PASSWORD = "admin123";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);
        mAuth = FirebaseAuth.getInstance();
        etEmail = findViewById(R.id.etAdminEmail);
        etPassword = findViewById(R.id.etAdminPassword);
        Button btnLogin = findViewById(R.id.btnAdminLogin);
        btnLogin.setOnClickListener(v -> adminLogin());
    }

    private void adminLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        if (!email.equals(ADMIN_EMAIL) || !password.equals(ADMIN_PASSWORD)) {
            Toast.makeText(this, "Invalid admin credentials", Toast.LENGTH_SHORT).show();
            return;
        }
        mAuth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener(r -> { new SessionManager(this).setAdmin(true); startActivity(new Intent(this, AdminDashboardActivity.class)); finishAffinity(); })
            .addOnFailureListener(e -> mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(r -> { new SessionManager(this).setAdmin(true); startActivity(new Intent(this, AdminDashboardActivity.class)); finishAffinity(); })
                .addOnFailureListener(e2 -> Toast.makeText(this, "Error: " + e2.getMessage(), Toast.LENGTH_SHORT).show()));
    }
}
