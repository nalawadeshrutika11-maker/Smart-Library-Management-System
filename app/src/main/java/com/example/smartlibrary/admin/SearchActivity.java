package com.example.smartlibrary.admin;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartlibrary.R;
import com.example.smartlibrary.adapter.AdminBookAdapter;
import com.example.smartlibrary.model.Book;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {
    private AdminBookAdapter adapter;
    private List<Book> allBooks = new ArrayList<>();
    private List<Book> filteredBooks = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Search Books");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView rvBooks = findViewById(R.id.rvBooks);
        rvBooks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminBookAdapter(this, filteredBooks,
            book -> {}, book -> {});
        rvBooks.setAdapter(adapter);

        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterBooks(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadBooks();
    }

    private void loadBooks() {
        FirebaseFirestore.getInstance().collection("books").get()
            .addOnSuccessListener(snap -> {
                allBooks.clear();
                for (QueryDocumentSnapshot doc : snap) {
                    Book book = doc.toObject(Book.class);
                    book.setId(doc.getId());
                    allBooks.add(book);
                }
                filteredBooks.addAll(allBooks);
                adapter.notifyDataSetChanged();
            });
    }

    private void filterBooks(String query) {
        filteredBooks.clear();
        for (Book b : allBooks) {
            if (b.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                b.getAuthor().toLowerCase().contains(query.toLowerCase()) ||
                b.getCategory().toLowerCase().contains(query.toLowerCase())) {
                filteredBooks.add(b);
            }
        }
        adapter.notifyDataSetChanged();
    }
}
