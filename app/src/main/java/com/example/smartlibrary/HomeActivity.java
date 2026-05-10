package com.example.smartlibrary;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartlibrary.adapter.BookAdapter;
import com.example.smartlibrary.model.Book;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {
    private BookAdapter bookAdapter;
    private List<Book> bookList = new ArrayList<>();
    private List<Book> allBooks = new ArrayList<>();
    private FirebaseFirestore db;
    private TextView tvWelcome, tvIssuedCount, tvDueAlert;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        db = FirebaseFirestore.getInstance();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle("Smart Library 📚");

        tvWelcome = findViewById(R.id.tvWelcome);
        tvIssuedCount = findViewById(R.id.tvIssuedCount);
        tvDueAlert = findViewById(R.id.tvDueAlert);

        RecyclerView rvBooks = findViewById(R.id.rvBooks);
        rvBooks.setLayoutManager(new LinearLayoutManager(this));
        bookAdapter = new BookAdapter(this, bookList, book -> {
            Intent i = new Intent(this, BookDetailActivity.class);
            i.putExtra("bookId", book.getId());
            i.putExtra("bookTitle", book.getTitle());
            i.putExtra("bookAuthor", book.getAuthor());
            i.putExtra("bookCategory", book.getCategory());
            i.putExtra("bookDescription", book.getDescription());
            i.putExtra("bookAvailable", book.getAvailableQty());
            startActivity(i);
        });
        rvBooks.setAdapter(bookAdapter);

        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterBooks(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) return true;
            else if (id == R.id.nav_mybooks) startActivity(new Intent(this, MyBooksActivity.class));
            else if (id == R.id.nav_search) startActivity(new Intent(this, StudentSearchActivity.class));
            else if (id == R.id.nav_profile) startActivity(new Intent(this, ProfileActivity.class));
            return true;
        });

        loadUserData();
        loadBooks();
        checkDueAlerts();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "🔔 Notifications");
        menu.add(0, 2, 0, "⚙️ Settings");
        menu.add(0, 3, 0, "❤️ Wishlist");
        menu.add(0, 4, 0, "❓ Help & Support");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == 1) startActivity(new Intent(this, StudentNotificationsActivity.class));
        else if (id == 2) startActivity(new Intent(this, StudentSettingsActivity.class));
        else if (id == 3) startActivity(new Intent(this, WishlistActivity.class));
        else if (id == 4) startActivity(new Intent(this, HelpSupportActivity.class));
        return true;
    }

    private void loadUserData() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        db.collection("users").document(uid).get().addOnSuccessListener(doc -> {
            if (doc.exists()) tvWelcome.setText("Welcome, " + doc.getString("name") + "! 👋");
        });
        db.collection("issued_books").whereEqualTo("userId", uid).get()
            .addOnSuccessListener(snap -> tvIssuedCount.setText("📚 Books Issued: " + snap.size()));
    }

    private void checkDueAlerts() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        db.collection("issued_books").whereEqualTo("userId", uid).get()
            .addOnSuccessListener(snap -> {
                int overdue = 0;
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                for (QueryDocumentSnapshot doc : snap) {
                    try {
                        Date due = sdf.parse(doc.getString("dueDate"));
                        if (due != null && due.before(new Date())) overdue++;
                    } catch (Exception e) { e.printStackTrace(); }
                }
                if (overdue > 0) {
                    tvDueAlert.setVisibility(android.view.View.VISIBLE);
                    tvDueAlert.setText("⚠️ " + overdue + " book(s) overdue! Please return immediately.");
                }
            });
    }

    private void loadBooks() {
        db.collection("books").get().addOnSuccessListener(snap -> {
            bookList.clear(); allBooks.clear();
            for (QueryDocumentSnapshot doc : snap) {
                Book b = doc.toObject(Book.class);
                b.setId(doc.getId());
                bookList.add(b); allBooks.add(b);
            }
            bookAdapter.notifyDataSetChanged();
        });
    }

    private void filterBooks(String q) {
        bookList.clear();
        for (Book b : allBooks) {
            if (b.getTitle().toLowerCase().contains(q.toLowerCase()) ||
                b.getAuthor().toLowerCase().contains(q.toLowerCase()) ||
                b.getCategory().toLowerCase().contains(q.toLowerCase()))
                bookList.add(b);
        }
        bookAdapter.notifyDataSetChanged();
    }

    @Override protected void onResume() { super.onResume(); loadUserData(); checkDueAlerts(); }
}
