package com.example.smartlibrary.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartlibrary.R;
import com.example.smartlibrary.model.IssuedRecord;
import java.util.List;

public class IssuedRecordAdapter extends RecyclerView.Adapter<IssuedRecordAdapter.ViewHolder> {
    private Context context;
    private List<IssuedRecord> records;
    private OnReturnClick returnClick;

    public interface OnReturnClick { void onReturn(IssuedRecord record); }

    public IssuedRecordAdapter(Context context, List<IssuedRecord> records, OnReturnClick returnClick) {
        this.context = context; this.records = records; this.returnClick = returnClick;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_issued_record, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        IssuedRecord r = records.get(position);
        holder.tvBookTitle.setText(r.getBookTitle());
        holder.tvDueDate.setText("Due: " + r.getDueDate());
        holder.btnReturn.setOnClickListener(v -> returnClick.onReturn(r));
    }

    @Override public int getItemCount() { return records.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookTitle, tvDueDate;
        Button btnReturn;
        ViewHolder(View v) { super(v); tvBookTitle = v.findViewById(R.id.tvBookTitle); tvDueDate = v.findViewById(R.id.tvDueDate); btnReturn = v.findViewById(R.id.btnReturn); }
    }
}
