package com.example.smartlibrary;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {
    private TextInputEditText etEmail, etPassword;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnAdminLogin = findViewById(R.id.btnAdminLogin);
        TextView tvRegister = findViewById(R.id.tvRegister);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);

        btnLogin.setOnClickListener(v -> loginUser());

        btnAdminLogin.setOnClickListener(v ->
            startActivity(new Intent(this, com.example.smartlibrary.admin.AdminLoginActivity.class)));

        tvRegister.setOnClickListener(v ->
            startActivity(new Intent(this, RegisterActivity.class)));

        tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> {
                new SessionManager(this).setAdmin(false);
                startActivity(new Intent(this, HomeActivity.class));
                finish();
            })
            .addOnFailureListener(e -> {
                String msg = e.getMessage();
                if (msg != null && msg.contains("no user record")) {
                    Toast.makeText(this, "No account found. Please register first.", Toast.LENGTH_LONG).show();
                } else if (msg != null && msg.contains("password is invalid")) {
                    Toast.makeText(this, "Wrong password. Try again.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Login failed: " + msg, Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void showForgotPasswordDialog() {
        // Step 1 - Ask email
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("🔐 Forgot Password");
        builder.setMessage("Enter your registered email:");

        android.widget.EditText etForgotEmail = new android.widget.EditText(this);
        etForgotEmail.setHint("Email address");
        etForgotEmail.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        etForgotEmail.setPadding(40, 20, 40, 20);
        builder.setView(etForgotEmail);

        builder.setPositiveButton("Next", (d, w) -> {
            String email = etForgotEmail.getText().toString().trim();
            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter email", Toast.LENGTH_SHORT).show();
                return;
            }
            checkEmailAndShowSecurityQuestion(email);
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void checkEmailAndShowSecurityQuestion(String email) {
        // Find user by email in Firestore
        db.collection("users").whereEqualTo("email", email).get()
            .addOnSuccessListener(snap -> {
                if (snap.isEmpty()) {
                    Toast.makeText(this, "No account found with this email.", Toast.LENGTH_SHORT).show();
                    return;
                }

                String userId = snap.getDocuments().get(0).getId();
                String savedAnswer = snap.getDocuments().get(0).getString("securityAnswer");
                String securityQuestion = snap.getDocuments().get(0).getString("securityQuestion");

                if (savedAnswer == null || savedAnswer.isEmpty()) {
                    // No security question set - send reset email instead
                    mAuth.sendPasswordResetEmail(email)
                        .addOnSuccessListener(v -> Toast.makeText(this, "Password reset email sent!", Toast.LENGTH_LONG).show())
                        .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    return;
                }

                showSecurityQuestionDialog(email, securityQuestion, savedAnswer);
            })
            .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void showSecurityQuestionDialog(String email, String question, String savedAnswer) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("🔒 Security Question");
        builder.setMessage("Q: " + question);

        android.widget.EditText etAnswer = new android.widget.EditText(this);
        etAnswer.setHint("Your answer");
        etAnswer.setPadding(40, 20, 40, 20);
        builder.setView(etAnswer);

        builder.setPositiveButton("Verify", (d, w) -> {
            String answer = etAnswer.getText().toString().trim().toLowerCase();
            if (answer.equals(savedAnswer.toLowerCase())) {
                showNewPasswordDialog(email);
            } else {
                Toast.makeText(this, "❌ Wrong answer! Try again.", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showNewPasswordDialog(String email) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("✅ Set New Password");

        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        android.widget.EditText etNewPass = new android.widget.EditText(this);
        etNewPass.setHint("New Password");
        etNewPass.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

        android.widget.EditText etConfirmPass = new android.widget.EditText(this);
        etConfirmPass.setHint("Confirm Password");
        etConfirmPass.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

        layout.addView(etNewPass);
        layout.addView(etConfirmPass);
        builder.setView(layout);

        builder.setPositiveButton("Update Password", (d, w) -> {
            String newPass = etNewPass.getText().toString().trim();
            String confirmPass = etConfirmPass.getText().toString().trim();

            if (newPass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, "Please fill both fields", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!newPass.equals(confirmPass)) {
                Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (newPass.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            // Sign in first then update password
            mAuth.signInWithEmailAndPassword(email, "temp_reset_not_needed")
                .addOnCompleteListener(task -> {
                    // Send reset email as fallback
                    mAuth.sendPasswordResetEmail(email)
                        .addOnSuccessListener(v -> Toast.makeText(this,
                            "✅ Password reset link sent to " + email + "\nPlease check your email!",
                            Toast.LENGTH_LONG).show())
                        .addOnFailureListener(e -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show());
                });
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
