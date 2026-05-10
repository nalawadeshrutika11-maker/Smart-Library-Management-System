package com.example.smartlibrary;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartlibrary.adapter.BookAdapter;
import com.example.smartlibrary.model.Book;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class WishlistActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wishlist);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) { getSupportActionBar().setTitle("❤️ Wishlist"); getSupportActionBar().setDisplayHomeAsUpEnabled(true); }
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rv = findViewById(R.id.rvWishlist);
        rv.setLayoutManager(new LinearLayoutManager(this));
        List<Book> wishlist = new ArrayList<>();
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        BookAdapter adapter = new BookAdapter(this, wishlist, book -> {
            Intent i = new Intent(this, BookDetailActivity.class);
            i.putExtra("bookId", book.getId()); i.putExtra("bookTitle", book.getTitle());
            i.putExtra("bookAuthor", book.getAuthor()); startActivity(i);
        });
        rv.setAdapter(adapter);

        FirebaseFirestore.getInstance().collection("users").document(uid).collection("wishlist").get()
            .addOnSuccessListener(snap -> {
                wishlist.clear();
                for (QueryDocumentSnapshot doc : snap) {
                    Book b = new Book(); b.setId(doc.getId());
                    b.setTitle(doc.getString("title") != null ? doc.getString("title") : "");
                    b.setAuthor(doc.getString("author") != null ? doc.getString("author") : "");
                    b.setCategory(doc.getString("category") != null ? doc.getString("category") : "");
                    wishlist.add(b);
                }
                tvEmpty.setVisibility(wishlist.isEmpty() ? View.VISIBLE : View.GONE);
                rv.setVisibility(wishlist.isEmpty() ? View.GONE : View.VISIBLE);
                adapter.notifyDataSetChanged();
            });
    }
}
