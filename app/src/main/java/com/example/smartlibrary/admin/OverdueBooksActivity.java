package com.example.smartlibrary.admin;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartlibrary.R;
import com.example.smartlibrary.model.IssuedRecord;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OverdueBooksActivity extends AppCompatActivity {
    private RecyclerView rvOverdue;
    private TextView tvOverdueCount;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_overdue_books);

        db = FirebaseFirestore.getInstance();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("🔔 Overdue Books");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvOverdueCount = findViewById(R.id.tvOverdueCount);
        rvOverdue = findViewById(R.id.rvOverdue);
        rvOverdue.setLayoutManager(new LinearLayoutManager(this));

        loadOverdueBooks();
    }

    private void loadOverdueBooks() {
        db.collection("issued_books").get().addOnSuccessListener(snap -> {
            List<IssuedRecord> overdueList = new ArrayList<>();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date today = new Date();

            for (QueryDocumentSnapshot doc : snap) {
                String dueDate = doc.getString("dueDate");
                if (dueDate != null) {
                    try {
                        Date due = sdf.parse(dueDate);
                        if (due != null && due.before(today)) {
                            IssuedRecord r = new IssuedRecord();
                            r.setId(doc.getId());
                            r.setBookTitle(doc.getString("bookTitle"));
                            r.setUserId(doc.getString("userId"));
                            r.setDueDate(dueDate);
                            overdueList.add(r);
                        }
                    } catch (Exception e) { e.printStackTrace(); }
                }
            }

            tvOverdueCount.setText("Total Overdue: " + overdueList.size());

            com.example.smartlibrary.adapter.IssuedRecordAdapter adapter =
                new com.example.smartlibrary.adapter.IssuedRecordAdapter(this, overdueList, record -> {
                    db.collection("issued_books").document(record.getId()).delete()
                        .addOnSuccessListener(v -> loadOverdueBooks());
                });
            rvOverdue.setAdapter(adapter);
        });
    }
}
