package com.example.smartlibrary;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StudentNotificationsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_notifications);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) { getSupportActionBar().setTitle("🔔 Notifications"); getSupportActionBar().setDisplayHomeAsUpEnabled(true); }
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rvNotifications);
        TextView tvEmpty = findViewById(R.id.tvNoNotif);
        rv.setLayoutManager(new LinearLayoutManager(this));
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance().collection("issued_books").whereEqualTo("userId", uid).get()
            .addOnSuccessListener(snap -> {
                List<String[]> notifs = new ArrayList<>(); // [message, color]
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                Date today = new Date();
                Calendar cal = Calendar.getInstance(); cal.add(Calendar.DAY_OF_MONTH, 3);
                Date soon = cal.getTime();

                for (QueryDocumentSnapshot doc : snap) {
                    try {
                        Date due = sdf.parse(doc.getString("dueDate"));
                        String title = doc.getString("bookTitle");
                        if (due != null && due.before(today))
                            notifs.add(new String[]{"⚠️ OVERDUE: \"" + title + "\"\nWas due: " + doc.getString("dueDate") + "\nPlease return immediately!", "#E53935"});
                        else if (due != null && due.before(soon))
                            notifs.add(new String[]{"🔔 Due Soon: \"" + title + "\"\nDue date: " + doc.getString("dueDate"), "#FF9800"});
                    } catch (Exception e) { e.printStackTrace(); }
                }

                FirebaseFirestore.getInstance().collection("users").document(uid).get()
                    .addOnSuccessListener(doc -> {
                        Long fine = doc.getLong("fine");
                        if (fine != null && fine > 0)
                            notifs.add(0, new String[]{"💰 Pending Fine: ₹" + fine + "\nPlease visit library to clear your fine.", "#E53935"});

                        if (notifs.isEmpty()) { tvEmpty.setVisibility(View.VISIBLE); rv.setVisibility(View.GONE); }
                        else {
                            tvEmpty.setVisibility(View.GONE); rv.setVisibility(View.VISIBLE);
                            rv.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
                                @Override public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup p, int t) {
                                    TextView tv = new TextView(StudentNotificationsActivity.this);
                                    tv.setPadding(40, 32, 40, 32); tv.setTextSize(14);
                                    ViewGroup.MarginLayoutParams lp = new ViewGroup.MarginLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                    lp.setMargins(20, 10, 20, 0); tv.setLayoutParams(lp);
                                    tv.setBackgroundColor(Color.WHITE);
                                    return new RecyclerView.ViewHolder(tv) {};
                                }
                                @Override public void onBindViewHolder(RecyclerView.ViewHolder h, int i) {
                                    ((TextView)h.itemView).setText(notifs.get(i)[0]);
                                    ((TextView)h.itemView).setTextColor(Color.parseColor(notifs.get(i)[1]));
                                }
                                @Override public int getItemCount() { return notifs.size(); }
                            });
                        }
                    });
            });
    }
}
