package com.example.smartlibrary.admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartlibrary.R;

import java.util.List;
import java.util.Map;

public class IssuedRecordAdapter extends
        RecyclerView.Adapter<IssuedRecordAdapter.ViewHolder> {

    public interface OnReturnClickListener {
        void onReturn(String issueId);
    }

    private Context context;
    private List<Map<String, String>> issueList;
    private OnReturnClickListener returnListener;

    public IssuedRecordAdapter(Context context,
                               List<Map<String, String>> issueList,
                               OnReturnClickListener returnListener) {
        this.context        = context;
        this.issueList      = issueList;
        this.returnListener = returnListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_issued_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, String> issue = issueList.get(position);

        // Matching item_issued_record.xml IDs exactly
        if (holder.tvBookTitle != null)
            holder.tvBookTitle.setText(issue.getOrDefault("bookTitle", "Unknown Book"));

        if (holder.tvUserName != null)
            holder.tvUserName.setText("User: " + issue.getOrDefault("userName", "--"));

        if (holder.tvDueDate != null)
            holder.tvDueDate.setText("Due: " + issue.getOrDefault("dueDate", "--"));

        // Return button — only show if listener provided
        if (holder.btnReturn != null) {
            if (returnListener != null) {
                holder.btnReturn.setVisibility(View.VISIBLE);
                holder.btnReturn.setOnClickListener(v -> {
                    String id = issue.get("id");
                    if (id != null) returnListener.onReturn(id);
                });
            } else {
                holder.btnReturn.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public int getItemCount() {
        return issueList != null ? issueList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookTitle, tvUserName, tvDueDate;
        Button btnReturn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookTitle = itemView.findViewById(R.id.tvBookTitle);
            tvUserName  = itemView.findViewById(R.id.tvUserName);
            tvDueDate   = itemView.findViewById(R.id.tvDueDate);
            btnReturn   = itemView.findViewById(R.id.btnReturn);
        }
    }
}
