package com.example.smartlibrary;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class BookReviewActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_review);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) { getSupportActionBar().setTitle("⭐ Write Review"); getSupportActionBar().setDisplayHomeAsUpEnabled(true); }
        toolbar.setNavigationOnClickListener(v -> finish());

        String bookId = getIntent().getStringExtra("bookId");
        String bookTitle = getIntent().getStringExtra("bookTitle");

        RatingBar ratingBar = findViewById(R.id.ratingBar);
        EditText etReview = findViewById(R.id.etReview);
        Button btnSubmit = findViewById(R.id.btnSubmitReview);

        btnSubmit.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String review = etReview.getText().toString().trim();
            if (review.isEmpty()) { Toast.makeText(this, "Please write a review", Toast.LENGTH_SHORT).show(); return; }

            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            Map<String, Object> data = new HashMap<>();
            data.put("bookId", bookId);
            data.put("bookTitle", bookTitle);
            data.put("userId", uid);
            data.put("rating", rating);
            data.put("review", review);
            data.put("date", new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date()));

            FirebaseFirestore.getInstance().collection("reviews").add(data)
                .addOnSuccessListener(d -> { Toast.makeText(this, "✅ Review submitted!", Toast.LENGTH_SHORT).show(); finish(); })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed!", Toast.LENGTH_SHORT).show());
        });
    }
}
