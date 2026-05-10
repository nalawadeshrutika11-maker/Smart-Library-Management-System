package com.example.smartlibrary;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {
    private TextInputEditText etName, etEmail, etPhone, etPassword, etConfirmPassword;
    private TextInputEditText etRollNo, etDepartment, etSecurityAnswer;
    private Spinner spinnerYear, spinnerSecurityQuestion;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etRollNo = findViewById(R.id.etRollNo);
        etDepartment = findViewById(R.id.etDepartment);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etSecurityAnswer = findViewById(R.id.etSecurityAnswer);
        spinnerYear = findViewById(R.id.spinnerYear);
        spinnerSecurityQuestion = findViewById(R.id.spinnerSecurityQuestion);

        // Year spinner
        String[] years = {"Select Year", "FY", "SY", "TY", "Final Year"};
        spinnerYear.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, years));

        // Security question spinner
        String[] questions = {
            "What is your mother's maiden name?",
            "What was the name of your first pet?",
            "What is your favorite teacher's name?",
            "What city were you born in?",
            "What is your favorite book?"
        };
        spinnerSecurityQuestion.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, questions));

        Button btnRegister = findViewById(R.id.btnRegister);
        btnRegister.setOnClickListener(v -> registerUser());

        TextView tvLogin = findViewById(R.id.tvLogin);
        tvLogin.setOnClickListener(v -> finish());
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String rollNo = etRollNo.getText().toString().trim();
        String department = etDepartment.getText().toString().trim();
        String year = spinnerYear.getSelectedItem().toString();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String securityQuestion = spinnerSecurityQuestion.getSelectedItem().toString();
        String securityAnswer = etSecurityAnswer.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || rollNo.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields (*)", Toast.LENGTH_SHORT).show();
            return;
        }
        if (securityAnswer.isEmpty()) {
            Toast.makeText(this, "Please enter security answer", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> {
                String uid = result.getUser().getUid();
                Map<String, Object> user = new HashMap<>();
                user.put("name", name);
                user.put("email", email);
                user.put("phone", phone);
                user.put("rollNo", rollNo);
                user.put("department", department);
                user.put("year", year);
                user.put("uid", uid);
                user.put("fine", 0);
                user.put("isBlocked", false);
                user.put("totalIssued", 0);
                user.put("securityQuestion", securityQuestion);
                user.put("securityAnswer", securityAnswer.toLowerCase());

                db.collection("users").document(uid).set(user)
                    .addOnSuccessListener(v -> {
                        Toast.makeText(this, "✅ Registration successful!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(this, HomeActivity.class));
                        finish();
                    });
            })
            .addOnFailureListener(e -> {
                String msg = e.getMessage();
                if (msg != null && msg.contains("email address is already in use")) {
                    Toast.makeText(this, "This email is already registered! Please login.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Error: " + msg, Toast.LENGTH_SHORT).show();
                }
            });
    }
}
