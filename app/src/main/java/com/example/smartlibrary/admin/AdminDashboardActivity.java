package com.example.smartlibrary.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.smartlibrary.R;
import com.example.smartlibrary.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminDashboardActivity extends AppCompatActivity {

    // Stats TextViews — matching XML IDs exactly
    private TextView tvTotalBooks, tvTotalUsers, tvIssuedBooks,
                     tvAvailableBooks, tvTodayIssued, tvOverdueCount;

    // Buttons — matching XML IDs exactly
    private Button btnManageBooks, btnManageUsers, btnIssueReturn,
                   btnOverdueBooks, btnSearch, btnReports, btnLogout;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        db      = FirebaseFirestore.getInstance();
        mAuth   = FirebaseAuth.getInstance();
        session = new SessionManager(this);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) setSupportActionBar(toolbar);

        initViews();
        setClickListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }

    private void initViews() {
        // Stats
        tvTotalBooks    = findViewById(R.id.tvTotalBooks);
        tvTotalUsers    = findViewById(R.id.tvTotalUsers);
        tvIssuedBooks   = findViewById(R.id.tvIssuedBooks);
        tvAvailableBooks= findViewById(R.id.tvAvailableBooks);
        tvTodayIssued   = findViewById(R.id.tvTodayIssued);
        tvOverdueCount  = findViewById(R.id.tvOverdueCount);

        // Buttons
        btnManageBooks  = findViewById(R.id.btnManageBooks);
        btnManageUsers  = findViewById(R.id.btnManageUsers);
        btnIssueReturn  = findViewById(R.id.btnIssueReturn);
        btnOverdueBooks = findViewById(R.id.btnOverdueBooks);
        btnSearch       = findViewById(R.id.btnSearch);
        btnReports      = findViewById(R.id.btnReports);
        btnLogout       = findViewById(R.id.btnLogout);
    }

    private void loadStats() {
        // Total Books
        db.collection("books").get()
            .addOnSuccessListener(snap -> {
                if (tvTotalBooks != null)
                    tvTotalBooks.setText(String.valueOf(snap.size()));

                // Count available copies total
                long[] available = {0};
                for (var doc : snap) {
                    Long av = doc.getLong("availableCopies");
                    if (av != null) available[0] += av;
                }
                if (tvAvailableBooks != null)
                    tvAvailableBooks.setText(String.valueOf(available[0]));
            })
            .addOnFailureListener(e -> {
                if (tvTotalBooks != null) tvTotalBooks.setText("--");
            });

        // Total Users
        db.collection("users").get()
            .addOnSuccessListener(snap -> {
                if (tvTotalUsers != null)
                    tvTotalUsers.setText(String.valueOf(snap.size()));
            })
            .addOnFailureListener(e -> {
                if (tvTotalUsers != null) tvTotalUsers.setText("--");
            });

        // Active Issues (returned = false)
        db.collection("issues")
            .whereEqualTo("returned", false)
            .get()
            .addOnSuccessListener(snap -> {
                if (tvIssuedBooks != null)
                    tvIssuedBooks.setText(String.valueOf(snap.size()));
            })
            .addOnFailureListener(e -> {
                if (tvIssuedBooks != null) tvIssuedBooks.setText("--");
            });

        // Today Issued
        String today = new java.text.SimpleDateFormat(
                "dd/MM/yyyy", java.util.Locale.getDefault())
                .format(new java.util.Date());

        db.collection("issues")
            .whereEqualTo("issueDate", today)
            .get()
            .addOnSuccessListener(snap -> {
                if (tvTodayIssued != null)
                    tvTodayIssued.setText(String.valueOf(snap.size()));
            })
            .addOnFailureListener(e -> {
                if (tvTodayIssued != null) tvTodayIssued.setText("--");
            });

        // Overdue — dueDate before today and not returned
        db.collection("issues")
            .whereEqualTo("returned", false)
            .get()
            .addOnSuccessListener(snap -> {
                long overdue = 0;
                for (var doc : snap) {
                    String due = doc.getString("dueDate");
                    if (due != null && isDueDatePassed(due)) overdue++;
                }
                if (tvOverdueCount != null)
                    tvOverdueCount.setText(String.valueOf(overdue));
            });
    }

    private boolean isDueDatePassed(String dueDate) {
        try {
            java.text.SimpleDateFormat sdf =
                new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());
            java.util.Date due  = sdf.parse(dueDate);
            java.util.Date now  = new java.util.Date();
            return due != null && due.before(now);
        } catch (Exception e) {
            return false;
        }
    }

    private void setClickListeners() {

        if (btnManageBooks != null)
            btnManageBooks.setOnClickListener(v ->
                safeStart(BookManagementActivity.class));

        if (btnManageUsers != null)
            btnManageUsers.setOnClickListener(v ->
                safeStart(UserManagementActivity.class));

        if (btnIssueReturn != null)
            btnIssueReturn.setOnClickListener(v ->
                safeStart(AdminIssueReturnActivity.class));

        if (btnOverdueBooks != null)
            btnOverdueBooks.setOnClickListener(v ->
                safeStart(OverdueBooksActivity.class));

        if (btnSearch != null)
            btnSearch.setOnClickListener(v ->
                safeStart(SearchActivity.class));

        if (btnReports != null)
            btnReports.setOnClickListener(v ->
                safeStart(ReportsActivity.class));

        if (btnLogout != null)
            btnLogout.setOnClickListener(v -> confirmLogout());
    }

    private void safeStart(Class<?> cls) {
        try {
            startActivity(new Intent(this, cls));
        } catch (Exception e) {
            Toast.makeText(this, "Cannot open: " + e.getMessage(),
                Toast.LENGTH_LONG).show();
        }
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout", (d, w) -> {
                mAuth.signOut();
                session.setAdmin(false);
                Intent i = new Intent(this, AdminLoginActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                finish();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    public void onBackPressed() {
        new MaterialAlertDialogBuilder(this)
            .setTitle("Exit App")
            .setMessage("Do you want to exit?")
            .setPositiveButton("Exit", (d, w) -> finishAffinity())
            .setNegativeButton("Cancel", null)
            .show();
    }
}
