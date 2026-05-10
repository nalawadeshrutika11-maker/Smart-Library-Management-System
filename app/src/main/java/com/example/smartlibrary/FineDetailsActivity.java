package com.example.smartlibrary;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class FineDetailsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fine_details);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) { getSupportActionBar().setTitle("💰 Fine Details"); getSupportActionBar().setDisplayHomeAsUpEnabled(true); }
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView tvFineAmount = findViewById(R.id.tvFineAmount);
        TextView tvFineInfo = findViewById(R.id.tvFineInfo);
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance().collection("users").document(uid).get()
            .addOnSuccessListener(doc -> {
                Long fine = doc.getLong("fine");
                if (fine != null && fine > 0) {
                    tvFineAmount.setText("₹" + fine);
                    tvFineAmount.setTextColor(0xFFE53935);
                    tvFineInfo.setText("You have a pending fine.\nPlease visit the library to clear your fine.\n\nFine is charged for late return of books.\n\nNote: ₹10 per day after due date.");
                } else {
                    tvFineAmount.setText("₹0");
                    tvFineAmount.setTextColor(0xFF43A047);
                    tvFineInfo.setText("✅ No pending fine!\nYou have returned all books on time.");
                }
            });
    }
}
