package com.example.smartlibrary.admin;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartlibrary.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReturnFragment extends Fragment {

    private TextInputEditText etIssueId;
    private Button btnReturn;
    private RecyclerView rvIssuedList;

    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Reuse fragment_issue layout but use it for return view
        return inflater.inflate(R.layout.fragment_return, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();

        etIssueId    = view.findViewById(R.id.etIssueId);
        btnReturn    = view.findViewById(R.id.btnReturn);
        rvIssuedList = view.findViewById(R.id.rvIssuedList);

        if (rvIssuedList != null) {
            rvIssuedList.setLayoutManager(new LinearLayoutManager(getContext()));
        }

        if (btnReturn != null) {
            btnReturn.setOnClickListener(v -> handleReturn());
        }

        loadActiveIssues();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadActiveIssues();
    }

    // ── RETURN BOOK ──────────────────────────────────────────
    private void handleReturn() {
        String issueId = etIssueId.getText() != null ?
                etIssueId.getText().toString().trim() : "";

        if (TextUtils.isEmpty(issueId)) {
            etIssueId.setError("Issue ID required");
            return;
        }

        db.collection("issues").document(issueId).get()
            .addOnSuccessListener(issueDoc -> {
                if (!issueDoc.exists()) {
                    Toast.makeText(getContext(),
                        "Issue record not found!", Toast.LENGTH_SHORT).show();
                    return;
                }

                Boolean returned = issueDoc.getBoolean("returned");
                if (Boolean.TRUE.equals(returned)) {
                    Toast.makeText(getContext(),
                        "Book already returned!", Toast.LENGTH_SHORT).show();
                    return;
                }

                String bookId = issueDoc.getString("bookId");
                String today = new SimpleDateFormat("dd/MM/yyyy",
                        Locale.getDefault()).format(new Date());

                // Mark as returned
                Map<String, Object> updates = new HashMap<>();
                updates.put("returned",   true);
                updates.put("returnDate", today);

                db.collection("issues").document(issueId).update(updates)
                    .addOnSuccessListener(unused -> {
                        // Increase available copies
                        if (bookId != null) {
                            db.collection("books").document(bookId).get()
                                .addOnSuccessListener(bookDoc -> {
                                    Long av = bookDoc.getLong("availableCopies");
                                    if (av != null) {
                                        db.collection("books").document(bookId)
                                            .update("availableCopies", av + 1);
                                    }
                                });
                        }

                        Toast.makeText(getContext(),
                            "✅ Book returned successfully!", Toast.LENGTH_SHORT).show();
                        etIssueId.setText("");
                        loadActiveIssues();
                    })
                    .addOnFailureListener(e ->
                        Toast.makeText(getContext(),
                            "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            })
            .addOnFailureListener(e ->
                Toast.makeText(getContext(),
                    "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    // ── LOAD ACTIVE ISSUES ───────────────────────────────────
    private void loadActiveIssues() {
        if (rvIssuedList == null || getContext() == null) return;

        db.collection("issues")
            .whereEqualTo("returned", false)
            .get()
            .addOnSuccessListener(snapshots -> {
                List<Map<String, String>> list = new ArrayList<>();
                for (QueryDocumentSnapshot doc : snapshots) {
                    Map<String, String> item = new HashMap<>();
                    item.put("id",        doc.getId());
                    item.put("bookTitle", doc.getString("bookTitle"));
                    item.put("userName",  doc.getString("userId"));
                    item.put("dueDate",   doc.getString("dueDate"));
                    list.add(item);
                }
                // Pass return click listener
                rvIssuedList.setAdapter(
                    new IssuedRecordAdapter(getContext(), list,
                        issueId -> confirmReturn(issueId)));
            });
    }

    private void confirmReturn(String issueId) {
        if (etIssueId != null) {
            etIssueId.setText(issueId);
        }
        handleReturn();
    }
}
