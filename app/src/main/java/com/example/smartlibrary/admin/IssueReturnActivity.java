package com.example.smartlibrary.admin;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartlibrary.R;
import com.example.smartlibrary.adapter.IssuedRecordAdapter;
import com.example.smartlibrary.model.IssuedRecord;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class IssueReturnActivity extends AppCompatActivity {
    private IssuedRecordAdapter adapter;
    private List<IssuedRecord> recordList = new ArrayList<>();
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_issue_return);
        db = FirebaseFirestore.getInstance();

        RecyclerView rvIssued = findViewById(R.id.rvIssuedBooks);
        rvIssued.setLayoutManager(new LinearLayoutManager(this));
        adapter = new IssuedRecordAdapter(this, recordList, record -> {
            db.collection("issued_books").document(record.getId()).delete()
                .addOnSuccessListener(v -> { Toast.makeText(this, "Book returned!", Toast.LENGTH_SHORT).show(); loadRecords(); });
        });
        rvIssued.setAdapter(adapter);
        loadRecords();
    }

    private void loadRecords() {
        db.collection("issued_books").get().addOnSuccessListener(snap -> {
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
}
