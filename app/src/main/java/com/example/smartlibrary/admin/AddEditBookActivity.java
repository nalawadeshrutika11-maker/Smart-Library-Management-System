package com.example.smartlibrary.admin;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.smartlibrary.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AddEditBookActivity extends AppCompatActivity {
    private TextInputEditText etTitle, etAuthor, etIsbn, etCategory, etQuantity, etDescription;
    private FirebaseFirestore db;
    private String bookId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_book);
        db = FirebaseFirestore.getInstance();
        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etIsbn = findViewById(R.id.etIsbn);
        etCategory = findViewById(R.id.etCategory);
        etQuantity = findViewById(R.id.etQuantity);
        etDescription = findViewById(R.id.etDescription);
        Button btnSave = findViewById(R.id.btnSave);

        bookId = getIntent().getStringExtra("bookId");
        if (bookId != null) {
            etTitle.setText(getIntent().getStringExtra("bookTitle"));
            etAuthor.setText(getIntent().getStringExtra("bookAuthor"));
            etIsbn.setText(getIntent().getStringExtra("bookIsbn"));
            etCategory.setText(getIntent().getStringExtra("bookCategory"));
            etQuantity.setText(String.valueOf(getIntent().getIntExtra("bookQty", 0)));
            etDescription.setText(getIntent().getStringExtra("bookDesc"));
        }

        btnSave.setOnClickListener(v -> saveBook());
    }

    private void saveBook() {
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String isbn = etIsbn.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        int qty = Integer.parseInt(etQuantity.getText().toString().trim().isEmpty() ? "0" : etQuantity.getText().toString().trim());
        String desc = etDescription.getText().toString().trim();

        Map<String, Object> book = new HashMap<>();
        book.put("title", title);
        book.put("author", author);
        book.put("isbn", isbn);
        book.put("category", category);
        book.put("quantity", qty);
        book.put("availableQty", qty);
        book.put("description", desc);

        if (bookId != null) {
            db.collection("books").document(bookId).update(book)
                .addOnSuccessListener(v -> { Toast.makeText(this, "Book updated!", Toast.LENGTH_SHORT).show(); finish(); });
        } else {
            db.collection("books").add(book)
                .addOnSuccessListener(v -> { Toast.makeText(this, "Book added!", Toast.LENGTH_SHORT).show(); finish(); });
        }
    }
}
