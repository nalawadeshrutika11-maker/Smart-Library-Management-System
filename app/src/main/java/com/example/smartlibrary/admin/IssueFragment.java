package com.example.smartlibrary.admin;

import android.app.DatePickerDialog;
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
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class IssueFragment extends Fragment {

    private TextInputEditText etUserId, etBookId, etDueDate;
    private Button btnIssue;
    private RecyclerView rvIssuedList;

    private FirebaseFirestore db;
    private String selectedDueDate = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_issue, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();

        // Find views
        etUserId     = view.findViewById(R.id.etUserId);
        etBookId     = view.findViewById(R.id.etBookId);
        etDueDate    = view.findViewById(R.id.etDueDate);
        btnIssue     = view.findViewById(R.id.btnIssue);
        rvIssuedList = view.findViewById(R.id.rvIssuedList);

        // RecyclerView setup
        if (rvIssuedList != null) {
            rvIssuedList.setLayoutManager(new LinearLayoutManager(getContext()));
        }

        // Due date — tap to pick
        if (etDueDate != null) {
            etDueDate.setFocusable(false);
            etDueDate.setClickable(true);
            etDueDate.setOnClickListener(v -> showDatePicker());
        }

        // Issue button
        if (btnIssue != null) {
            btnIssue.setOnClickListener(v -> handleIssue());
        }

        loadActiveIssues();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadActiveIssues();
    }

    // ── ISSUE BOOK ───────────────────────────────────────────
    private void handleIssue() {
        String userId = etUserId.getText() != null ? etUserId.getText().toString().trim() : "";
        String bookId = etBookId.getText() != null ? etBookId.getText().toString().trim() : "";

        if (TextUtils.isEmpty(userId)) { etUserId.setError("User ID required"); return; }
        if (TextUtils.isEmpty(bookId)) { etBookId.setError("Book ID required"); return; }
        if (TextUtils.isEmpty(selectedDueDate)) {
            Toast.makeText(getContext(), "Please select a due date", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check book in Firestore
        db.collection("books").document(bookId).get()
            .addOnSuccessListener(bookDoc -> {
                if (!bookDoc.exists()) {
                    Toast.makeText(getContext(), "Book not found!", Toast.LENGTH_SHORT).show();
                    return;
                }

                Long available = bookDoc.getLong("availableCopies");
                if (available == null || available <= 0) {
                    Toast.makeText(getContext(), "Book not available!", Toast.LENGTH_SHORT).show();
                    return;
                }

                String bookTitle = bookDoc.getString("title");
                String today = new SimpleDateFormat("dd/MM/yyyy",
                        Locale.getDefault()).format(new Date());

                // Save issue record
                Map<String, Object> issue = new HashMap<>();
                issue.put("bookId",    bookId);
                issue.put("bookTitle", bookTitle);
                issue.put("userId",    userId);
                issue.put("issueDate", today);
                issue.put("dueDate",   selectedDueDate);
                issue.put("returned",  false);

                db.collection("issues").add(issue)
                    .addOnSuccessListener(ref -> {
                        // Decrease available copies
                        db.collection("books").document(bookId)
                            .update("availableCopies", available - 1);

                        Toast.makeText(getContext(),
                            "✅ Book issued!\nIssue ID: " + ref.getId(),
                            Toast.LENGTH_LONG).show();

                        // Clear fields
                        etUserId.setText("");
                        etBookId.setText("");
                        etDueDate.setText("");
                        selectedDueDate = "";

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
                rvIssuedList.setAdapter(
                    new IssuedRecordAdapter(getContext(), list, null));
            });
    }

    // ── DATE PICKER ──────────────────────────────────────────
    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 14);

        DatePickerDialog picker = new DatePickerDialog(requireContext(),
            (view, year, month, day) -> {
                selectedDueDate = String.format(Locale.getDefault(),
                    "%02d/%02d/%04d", day, month + 1, year);
                if (etDueDate != null) etDueDate.setText(selectedDueDate);
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH));

        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_MONTH, 1);
        picker.getDatePicker().setMinDate(tomorrow.getTimeInMillis());
        picker.show();
    }
}
