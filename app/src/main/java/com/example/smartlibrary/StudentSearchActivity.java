package com.example.smartlibrary;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartlibrary.adapter.BookAdapter;
import com.example.smartlibrary.model.Book;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class StudentSearchActivity extends AppCompatActivity {
    private BookAdapter adapter;
    private List<Book> all = new ArrayList<>(), filtered = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_search);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) { getSupportActionBar().setTitle("🔍 Search Books"); getSupportActionBar().setDisplayHomeAsUpEnabled(true); }
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rvBooks);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BookAdapter(this, filtered, book -> {
            Intent i = new Intent(this, BookDetailActivity.class);
            i.putExtra("bookId", book.getId()); i.putExtra("bookTitle", book.getTitle());
            i.putExtra("bookAuthor", book.getAuthor()); i.putExtra("bookCategory", book.getCategory());
            i.putExtra("bookDescription", book.getDescription()); i.putExtra("bookAvailable", book.getAvailableQty());
            startActivity(i);
        });
        rv.setAdapter(adapter);

        ((EditText)findViewById(R.id.etSearch)).addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                filtered.clear();
                for (Book bk : all) if (bk.getTitle().toLowerCase().contains(s.toString().toLowerCase()) || bk.getAuthor().toLowerCase().contains(s.toString().toLowerCase()) || bk.getCategory().toLowerCase().contains(s.toString().toLowerCase())) filtered.add(bk);
                adapter.notifyDataSetChanged();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        FirebaseFirestore.getInstance().collection("books").get().addOnSuccessListener(snap -> {
            all.clear(); filtered.clear();
            for (QueryDocumentSnapshot doc : snap) { Book b = doc.toObject(Book.class); b.setId(doc.getId()); all.add(b); filtered.add(b); }
            adapter.notifyDataSetChanged();
        });
    }
}
