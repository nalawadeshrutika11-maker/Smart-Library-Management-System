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
import com.example.smartlibrary.model.Book;
import java.util.List;

public class AdminBookAdapter extends RecyclerView.Adapter<AdminBookAdapter.ViewHolder> {
    private Context context;
    private List<Book> books;
    private OnEditClick editClick;
    private OnDeleteClick deleteClick;

    public interface OnEditClick { void onEdit(Book book); }
    public interface OnDeleteClick { void onDelete(Book book); }

    public AdminBookAdapter(Context context, List<Book> books, OnEditClick editClick, OnDeleteClick deleteClick) {
        this.context = context; this.books = books; this.editClick = editClick; this.deleteClick = deleteClick;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_book_admin, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Book book = books.get(position);
        holder.tvTitle.setText(book.getTitle());
        holder.tvAuthor.setText(book.getAuthor());
        holder.btnEdit.setOnClickListener(v -> editClick.onEdit(book));
        holder.btnDelete.setOnClickListener(v -> deleteClick.onDelete(book));
    }

    @Override public int getItemCount() { return books.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAuthor;
        Button btnEdit, btnDelete;
        ViewHolder(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvBookTitle);
            tvAuthor = v.findViewById(R.id.tvAuthor);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
