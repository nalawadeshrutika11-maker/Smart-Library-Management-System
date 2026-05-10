package com.example.smartlibrary.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartlibrary.R;
import com.example.smartlibrary.adapter.AdminBookAdapter;
import com.example.smartlibrary.model.Book;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class BookManagementActivity extends AppCompatActivity {
    private AdminBookAdapter bookAdapter;
    private List<Book> bookList = new ArrayList<>();
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_management);
        db = FirebaseFirestore.getInstance();
        RecyclerView rvBooks = findViewById(R.id.rvBooks);
        rvBooks.setLayoutManager(new LinearLayoutManager(this));
        bookAdapter = new AdminBookAdapter(this, bookList,
            book -> { Intent i = new Intent(this, AddEditBookActivity.class); i.putExtra("bookId", book.getId()); i.putExtra("bookTitle", book.getTitle()); i.putExtra("bookAuthor", book.getAuthor()); i.putExtra("bookIsbn", book.getIsbn()); i.putExtra("bookCategory", book.getCategory()); i.putExtra("bookQty", book.getQuantity()); i.putExtra("bookDesc", book.getDescription()); startActivity(i); },
            book -> db.collection("books").document(book.getId()).delete().addOnSuccessListener(v -> loadBooks()));
        rvBooks.setAdapter(bookAdapter);
        Button btnAdd = findViewById(R.id.btnAddBook);
        btnAdd.setOnClickListener(v -> startActivity(new Intent(this, AddEditBookActivity.class)));
        loadBooks();
    }

    private void loadBooks() {
        db.collection("books").get().addOnSuccessListener(snap -> {
            bookList.clear();
            for (QueryDocumentSnapshot doc : snap) {
                Book book = doc.toObject(Book.class);
                book.setId(doc.getId());
                bookList.add(book);
            }
            bookAdapter.notifyDataSetChanged();
        });
    }

    @Override
    protected void onResume() { super.onResume(); loadBooks(); }
}
