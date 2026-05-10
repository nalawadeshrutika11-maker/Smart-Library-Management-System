package com.example.smartlibrary;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class BookDetailActivity extends AppCompatActivity {
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        db = FirebaseFirestore.getInstance();

        String bookId = getIntent().getStringExtra("bookId");
        String title = getIntent().getStringExtra("bookTitle");
        String author = getIntent().getStringExtra("bookAuthor");
        String category = getIntent().getStringExtra("bookCategory");
        String description = getIntent().getStringExtra("bookDescription");
        int available = getIntent().getIntExtra("bookAvailable", 0);

        ((TextView) findViewById(R.id.tvBookTitle)).setText(title);
        ((TextView) findViewById(R.id.tvAuthor)).setText("by " + author);
        ((TextView) findViewById(R.id.tvCategory)).setText(category);
        ((TextView) findViewById(R.id.tvDescription)).setText(description);
        ((TextView) findViewById(R.id.tvAvailability)).setText(available > 0 ? "Available (" + available + ")" : "Not Available");

        Button btnRequest = findViewById(R.id.btnIssueBook);
        if (available <= 0) {
            btnRequest.setEnabled(false);
            btnRequest.setText("Not Available");
        }

        btnRequest.setOnClickListener(v -> requestBook(bookId, title));
    }

    private void requestBook(String bookId, String title) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 14);
        String dueDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.getTime());

        Map<String, Object> request = new HashMap<>();
        request.put("bookId", bookId);
        request.put("bookTitle", title);
        request.put("userId", userId);
        request.put("dueDate", dueDate);
        request.put("status", "pending");

        db.collection("issued_books").add(request)
            .addOnSuccessListener(doc -> Toast.makeText(this, "Book requested! Due: " + dueDate, Toast.LENGTH_LONG).show())
            .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
