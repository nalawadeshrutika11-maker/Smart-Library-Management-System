package com.example.smartlibrary.admin;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.smartlibrary.R;
import com.google.firebase.firestore.FirebaseFirestore;

public class ReportsActivity extends AppCompatActivity {
    private TextView tvTotalBooks, tvTotalUsers, tvTotalIssued, tvTotalOverdue, tvReport;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        db = FirebaseFirestore.getInstance();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("📊 Reports");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvTotalBooks = findViewById(R.id.tvTotalBooks);
        tvTotalUsers = findViewById(R.id.tvTotalUsers);
        tvTotalIssued = findViewById(R.id.tvTotalIssued);
        tvTotalOverdue = findViewById(R.id.tvTotalOverdue);
        tvReport = findViewById(R.id.tvReport);

        loadReports();
    }

    private void loadReports() {
        db.collection("books").get().addOnSuccessListener(snap ->
            tvTotalBooks.setText("📚 Total Books: " + snap.size()));

        db.collection("users").get().addOnSuccessListener(snap ->
            tvTotalUsers.setText("👥 Total Users: " + snap.size()));

        db.collection("issued_books").get().addOnSuccessListener(snap -> {
            tvTotalIssued.setText("📖 Total Issued: " + snap.size());
            int overdue = 0;
            for (com.google.firebase.firestore.QueryDocumentSnapshot doc : snap) {
                String dueDate = doc.getString("dueDate");
                if (dueDate != null) {
                    try {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(
                            "dd/MM/yyyy", java.util.Locale.getDefault());
                        java.util.Date due = sdf.parse(dueDate);
                        if (due != null && due.before(new java.util.Date())) overdue++;
                    } catch (Exception e) { e.printStackTrace(); }
                }
            }
            tvTotalOverdue.setText("⚠️ Overdue Books: " + overdue);

            String report = "=== LIBRARY REPORT ===\n\n" +
                "Generated: " + new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm",
                java.util.Locale.getDefault()).format(new java.util.Date()) + "\n\n" +
                "Total Books in Library\n" +
                "Total Registered Users\n" +
                "Currently Issued Books: " + snap.size() + "\n" +
                "Overdue Books: " + overdue + "\n\n" +
                "======================";
            tvReport.setText(report);
        });
    }
}
