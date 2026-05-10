package com.example.smartlibrary;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartlibrary.model.IssuedRecord;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MyBooksActivity extends AppCompatActivity {
    private RecyclerView rvIssued, rvReturned;
    private TextView tvFine, tvNoIssued, tvNoReturned;
    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_books);
        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) { getSupportActionBar().setTitle("📖 My Books"); getSupportActionBar().setDisplayHomeAsUpEnabled(true); }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvFine = findViewById(R.id.tvFine);
        tvNoIssued = findViewById(R.id.tvNoIssued);
        tvNoReturned = findViewById(R.id.tvNoReturned);
        rvIssued = findViewById(R.id.rvIssued);
        rvReturned = findViewById(R.id.rvReturned);
        rvIssued.setLayoutManager(new LinearLayoutManager(this));
        rvReturned.setLayoutManager(new LinearLayoutManager(this));

        loadFine();
        loadIssuedBooks();
        loadReturnedBooks();
    }

    private void loadFine() {
        db.collection("users").document(userId).get().addOnSuccessListener(doc -> {
            Long fine = doc.getLong("fine");
            if (fine != null && fine > 0) {
                tvFine.setVisibility(View.VISIBLE);
                tvFine.setText("💰 Pending Fine: ₹" + fine + " — Please visit library to clear.");
            }
        });
    }

    private void loadIssuedBooks() {
        db.collection("issued_books").whereEqualTo("userId", userId).get()
            .addOnSuccessListener(snap -> {
                List<IssuedRecord> list = new ArrayList<>();
                for (QueryDocumentSnapshot doc : snap) {
                    IssuedRecord r = new IssuedRecord();
                    r.setId(doc.getId());
                    r.setBookTitle(doc.getString("bookTitle"));
                    r.setDueDate(doc.getString("dueDate"));
                    list.add(r);
                }
                if (list.isEmpty()) { tvNoIssued.setVisibility(View.VISIBLE); rvIssued.setVisibility(View.GONE); return; }
                tvNoIssued.setVisibility(View.GONE); rvIssued.setVisibility(View.VISIBLE);
                rvIssued.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
                    @Override public RecyclerView.ViewHolder onCreateViewHolder(android.view.ViewGroup p, int t) {
                        View v = LayoutInflater.from(MyBooksActivity.this).inflate(R.layout.item_my_book, p, false);
                        return new RecyclerView.ViewHolder(v) {};
                    }
                    @Override public void onBindViewHolder(RecyclerView.ViewHolder h, int i) {
                        IssuedRecord r = list.get(i);
                        ((TextView) h.itemView.findViewById(R.id.tvBookTitle)).setText(r.getBookTitle());
                        TextView tvDue = h.itemView.findViewById(R.id.tvDueDate);
                        TextView tvStatus = h.itemView.findViewById(R.id.tvStatus);
                        Button btnReturn = h.itemView.findViewById(R.id.btnReturn);
                        tvDue.setText("Due: " + r.getDueDate());
                        try {
                            Date due = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(r.getDueDate());
                            if (due != null && due.before(new Date())) { tvStatus.setText("⚠️ OVERDUE"); tvStatus.setTextColor(0xFFE53935); }
                            else { tvStatus.setText("✅ Active"); tvStatus.setTextColor(0xFF43A047); }
                        } catch (Exception e) { tvStatus.setText("Active"); }
                        btnReturn.setOnClickListener(v -> showReturnDialog(r, list));
                    }
                    @Override public int getItemCount() { return list.size(); }
                });
            });
    }

    private void showReturnDialog(IssuedRecord record, List<IssuedRecord> list) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_return_reason, null);
        EditText etReason = view.findViewById(R.id.etReturnReason);
        new AlertDialog.Builder(this)
            .setTitle("📚 Return Book")
            .setMessage("Book: " + record.getBookTitle())
            .setView(view)
            .setPositiveButton("Return", (d, w) -> {
                String reason = etReason.getText().toString().trim();
                if (reason.isEmpty()) { Toast.makeText(this, "Please enter a reason", Toast.LENGTH_SHORT).show(); return; }
                Map<String, Object> ret = new HashMap<>();
                ret.put("bookTitle", record.getBookTitle());
                ret.put("userId", userId);
                ret.put("reason", reason);
                ret.put("returnDate", new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date()));
                db.collection("returned_books").add(ret).addOnSuccessListener(v ->
                    db.collection("issued_books").document(record.getId()).delete().addOnSuccessListener(v2 -> {
                        Toast.makeText(this, "✅ Book returned!", Toast.LENGTH_SHORT).show();
                        list.remove(record);
                        loadIssuedBooks(); loadReturnedBooks();
                    }));
            })
            .setNegativeButton("Cancel", null).show();
    }

    private void loadReturnedBooks() {
        db.collection("returned_books").whereEqualTo("userId", userId).get()
            .addOnSuccessListener(snap -> {
                List<Map<String, String>> list = new ArrayList<>();
                for (QueryDocumentSnapshot doc : snap) {
                    Map<String, String> m = new HashMap<>();
                    m.put("title", doc.getString("bookTitle"));
                    m.put("returnDate", doc.getString("returnDate"));
                    m.put("reason", doc.getString("reason"));
                    list.add(m);
                }
                if (list.isEmpty()) { tvNoReturned.setVisibility(View.VISIBLE); rvReturned.setVisibility(View.GONE); return; }
                tvNoReturned.setVisibility(View.GONE); rvReturned.setVisibility(View.VISIBLE);
                rvReturned.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
                    @Override public RecyclerView.ViewHolder onCreateViewHolder(android.view.ViewGroup p, int t) {
                        View v = LayoutInflater.from(MyBooksActivity.this).inflate(R.layout.item_returned_book, p, false);
                        return new RecyclerView.ViewHolder(v) {};
                    }
                    @Override public void onBindViewHolder(RecyclerView.ViewHolder h, int i) {
                        Map<String, String> m = list.get(i);
                        ((TextView) h.itemView.findViewById(R.id.tvBookTitle)).setText(m.get("title"));
                        ((TextView) h.itemView.findViewById(R.id.tvReturnDate)).setText("Returned: " + m.get("returnDate"));
                        ((TextView) h.itemView.findViewById(R.id.tvReason)).setText("Reason: " + m.get("reason"));
                    }
                    @Override public int getItemCount() { return list.size(); }
                });
            });
    }
}
