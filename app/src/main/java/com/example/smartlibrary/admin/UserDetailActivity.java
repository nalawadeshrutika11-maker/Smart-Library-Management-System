package com.example.smartlibrary.admin;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartlibrary.R;
import com.example.smartlibrary.adapter.IssuedRecordAdapter;
import com.example.smartlibrary.model.IssuedRecord;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class UserDetailActivity extends AppCompatActivity {
    private TextView tvName, tvEmail, tvPhone, tvRollNo, tvDepartment, tvYear;
    private TextView tvFine, tvTotalIssued, tvBlockStatus;
    private Button btnBlockUnblock, btnAddFine, btnClearFine;
    private RecyclerView rvIssuedBooks;
    private IssuedRecordAdapter adapter;
    private List<IssuedRecord> recordList = new ArrayList<>();
    private FirebaseFirestore db;
    private String userId;
    private boolean isBlocked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_detail);

        db = FirebaseFirestore.getInstance();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        userId = getIntent().getStringExtra("userId");

        tvName = findViewById(R.id.tvUserName);
        tvEmail = findViewById(R.id.tvUserEmail);
        tvPhone = findViewById(R.id.tvUserPhone);
        tvRollNo = findViewById(R.id.tvRollNo);
        tvDepartment = findViewById(R.id.tvDepartment);
        tvYear = findViewById(R.id.tvYear);
        tvFine = findViewById(R.id.tvFine);
        tvTotalIssued = findViewById(R.id.tvTotalIssued);
        tvBlockStatus = findViewById(R.id.tvBlockStatus);
        btnBlockUnblock = findViewById(R.id.btnBlockUnblock);
        btnAddFine = findViewById(R.id.btnAddFine);
        btnClearFine = findViewById(R.id.btnClearFine);

        rvIssuedBooks = findViewById(R.id.rvIssuedBooks);
        rvIssuedBooks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new IssuedRecordAdapter(this, recordList, record -> returnBook(record));
        rvIssuedBooks.setAdapter(adapter);

        loadUserDetails();
        loadIssuedBooks();

        btnBlockUnblock.setOnClickListener(v -> toggleBlock());
        btnAddFine.setOnClickListener(v -> addFine());
        btnClearFine.setOnClickListener(v -> clearFine());
    }

    private void loadUserDetails() {
        db.collection("users").document(userId).get()
            .addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    tvName.setText(doc.getString("name"));
                    tvEmail.setText(doc.getString("email"));
                    tvPhone.setText("📞 " + doc.getString("phone"));
                    tvRollNo.setText("🎓 Roll No: " + doc.getString("rollNo"));
                    tvDepartment.setText("🏫 Dept: " + doc.getString("department"));
                    tvYear.setText("📅 Year: " + doc.getString("year"));

                    Long fine = doc.getLong("fine");
                    tvFine.setText("💰 Fine: ₹" + (fine != null ? fine : 0));

                    Long total = doc.getLong("totalIssued");
                    tvTotalIssued.setText("📚 Total Books Issued: " + (total != null ? total : 0));

                    isBlocked = Boolean.TRUE.equals(doc.getBoolean("isBlocked"));
                    updateBlockUI();
                }
            });
    }

    private void loadIssuedBooks() {
        db.collection("issued_books")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener(snap -> {
                recordList.clear();
                for (QueryDocumentSnapshot doc : snap) {
                    IssuedRecord r = new IssuedRecord();
                    r.setId(doc.getId());
                    r.setBookTitle(doc.getString("bookTitle"));
                    r.setUserId(doc.getString("userId"));
                    r.setDueDate(doc.getString("dueDate"));
                    recordList.add(r);
                }
                adapter.notifyDataSetChanged();
            });
    }

    private void returnBook(IssuedRecord record) {
        db.collection("issued_books").document(record.getId()).delete()
            .addOnSuccessListener(v -> {
                Toast.makeText(this, "Book returned!", Toast.LENGTH_SHORT).show();
                loadIssuedBooks();
            });
    }

    private void toggleBlock() {
        isBlocked = !isBlocked;
        db.collection("users").document(userId)
            .update("isBlocked", isBlocked)
            .addOnSuccessListener(v -> {
                updateBlockUI();
                Toast.makeText(this, isBlocked ? "User Blocked!" : "User Unblocked!", Toast.LENGTH_SHORT).show();
            });
    }

    private void updateBlockUI() {
        if (isBlocked) {
            tvBlockStatus.setText("🔴 Status: BLOCKED");
            tvBlockStatus.setTextColor(getResources().getColor(R.color.colorAccent));
            btnBlockUnblock.setText("UNBLOCK USER");
            btnBlockUnblock.setBackgroundTintList(getResources().getColorStateList(R.color.green));
        } else {
            tvBlockStatus.setText("🟢 Status: ACTIVE");
            tvBlockStatus.setTextColor(getResources().getColor(R.color.green));
            btnBlockUnblock.setText("BLOCK USER");
            btnBlockUnblock.setBackgroundTintList(getResources().getColorStateList(R.color.colorAccent));
        }
    }

    private void addFine() {
        db.collection("users").document(userId).get()
            .addOnSuccessListener(doc -> {
                Long currentFine = doc.getLong("fine");
                long newFine = (currentFine != null ? currentFine : 0) + 10;
                db.collection("users").document(userId).update("fine", newFine)
                    .addOnSuccessListener(v -> {
                        tvFine.setText("💰 Fine: ₹" + newFine);
                        Toast.makeText(this, "₹10 fine added!", Toast.LENGTH_SHORT).show();
                    });
            });
    }

    private void clearFine() {
        db.collection("users").document(userId).update("fine", 0)
            .addOnSuccessListener(v -> {
                tvFine.setText("💰 Fine: ₹0");
                Toast.makeText(this, "Fine cleared!", Toast.LENGTH_SHORT).show();
            });
    }
}
