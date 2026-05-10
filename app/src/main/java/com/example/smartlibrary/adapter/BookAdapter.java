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

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.ViewHolder> {
    private Context context;
    private List<Book> books;
    private OnBookClickListener listener;

    public interface OnBookClickListener { void onViewDetails(Book book); }

    public BookAdapter(Context context, List<Book> books, OnBookClickListener listener) {
        this.context = context; this.books = books; this.listener = listener;
    }

    public void updateList(List<Book> newBooks) { this.books = newBooks; notifyDataSetChanged(); }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_book, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Book book = books.get(position);
        holder.tvTitle.setText(book.getTitle());
        holder.tvAuthor.setText("by " + book.getAuthor());
        holder.tvCategory.setText(book.getCategory());
        holder.tvAvailability.setText(book.isAvailable() ? "● Available (" + book.getAvailableQty() + ")" : "● Not Available");
        holder.tvAvailability.setTextColor(context.getResources().getColor(book.isAvailable() ? R.color.green : R.color.colorAccent));
        holder.btnDetails.setOnClickListener(v -> listener.onViewDetails(book));
    }

    @Override public int getItemCount() { return books.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAuthor, tvCategory, tvAvailability;
        Button btnDetails;
        ViewHolder(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvBookTitle);
            tvAuthor = v.findViewById(R.id.tvAuthor);
            tvCategory = v.findViewById(R.id.tvCategory);
            tvAvailability = v.findViewById(R.id.tvAvailability);
            btnDetails = v.findViewById(R.id.btnViewDetails);
        }
    }
}
