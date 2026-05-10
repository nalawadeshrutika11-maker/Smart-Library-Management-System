package com.example.smartlibrary;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class StudentSettingsActivity extends AppCompatActivity {
    private TextInputEditText etName, etPhone, etCurrentPassword, etNewPassword;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_settings);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) { getSupportActionBar().setTitle("⚙️ Settings"); getSupportActionBar().setDisplayHomeAsUpEnabled(true); }
        toolbar.setNavigationOnClickListener(v -> finish());

        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);

        FirebaseFirestore.getInstance().collection("users").document(userId).get()
            .addOnSuccessListener(doc -> { etName.setText(doc.getString("name")); etPhone.setText(doc.getString("phone")); });

        findViewById(R.id.btnUpdateProfile).setOnClickListener(v -> {
            Map<String, Object> u = new HashMap<>();
            u.put("name", etName.getText().toString().trim());
            u.put("phone", etPhone.getText().toString().trim());
            FirebaseFirestore.getInstance().collection("users").document(userId).update(u)
                .addOnSuccessListener(x -> Toast.makeText(this, "✅ Profile updated!", Toast.LENGTH_SHORT).show());
        });

        findViewById(R.id.btnChangePassword).setOnClickListener(v -> {
            String cur = etCurrentPassword.getText().toString().trim();
            String nw = etNewPassword.getText().toString().trim();
            if (cur.isEmpty() || nw.isEmpty()) { Toast.makeText(this, "Fill password fields", Toast.LENGTH_SHORT).show(); return; }
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            user.reauthenticate(EmailAuthProvider.getCredential(user.getEmail(), cur))
                .addOnSuccessListener(x -> user.updatePassword(nw)
                    .addOnSuccessListener(x2 -> Toast.makeText(this, "✅ Password changed!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show()))
                .addOnFailureListener(e -> Toast.makeText(this, "Wrong current password!", Toast.LENGTH_SHORT).show());
        });

        findViewById(R.id.btnLogout).setOnClickListener(v ->
            new AlertDialog.Builder(this).setTitle("Logout").setMessage("Are you sure?")
                .setPositiveButton("Logout", (d, w) -> { FirebaseAuth.getInstance().signOut(); new SessionManager(this).logout(); startActivity(new Intent(this, LoginActivity.class)); finishAffinity(); })
                .setNegativeButton("Cancel", null).show());

        findViewById(R.id.btnFineDetails).setOnClickListener(v -> startActivity(new Intent(this, FineDetailsActivity.class)));
        findViewById(R.id.btnHelp).setOnClickListener(v -> startActivity(new Intent(this, HelpSupportActivity.class)));
    }
}
