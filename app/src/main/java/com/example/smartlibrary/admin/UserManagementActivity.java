package com.example.smartlibrary.admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartlibrary.R;
import com.example.smartlibrary.adapter.UserAdapter;
import com.example.smartlibrary.model.User;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class UserManagementActivity extends AppCompatActivity {
    private UserAdapter userAdapter;
    private List<User> userList = new ArrayList<>();
    private List<User> allUsers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_management);

        RecyclerView rvUsers = findViewById(R.id.rvUsers);
        rvUsers.setLayoutManager(new LinearLayoutManager(this));

        userAdapter = new UserAdapter(this, userList, user -> {
            Intent intent = new Intent(this, UserDetailActivity.class);
            intent.putExtra("userId", user.getId());
            startActivity(intent);
        });
        rvUsers.setAdapter(userAdapter);

        EditText etSearch = findViewById(R.id.etSearchUsers);
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterUsers(s.toString());
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        loadUsers();
    }

    private void filterUsers(String query) {
        userList.clear();
        for (User u : allUsers) {
            if (u.getName().toLowerCase().contains(query.toLowerCase()) ||
                u.getEmail().toLowerCase().contains(query.toLowerCase())) {
                userList.add(u);
            }
        }
        userAdapter.notifyDataSetChanged();
    }

    private void loadUsers() {
        FirebaseFirestore.getInstance().collection("users").get()
            .addOnSuccessListener(snap -> {
                userList.clear();
                allUsers.clear();
                for (QueryDocumentSnapshot doc : snap) {
                    User user = new User();
                    user.setId(doc.getId());
                    user.setName(doc.getString("name"));
                    user.setEmail(doc.getString("email"));
                    user.setPhone(doc.getString("phone"));
                    userList.add(user);
                    allUsers.add(user);
                }
                userAdapter.notifyDataSetChanged();
            });
    }

    @Override
    protected void onResume() { super.onResume(); loadUsers(); }
}
