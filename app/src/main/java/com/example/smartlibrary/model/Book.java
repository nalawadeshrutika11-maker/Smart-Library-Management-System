package com.example.smartlibrary.model;

public class Book {
    private String id, title, author, isbn, category, description;
    private int quantity, availableQty;

    public Book() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title != null ? title : ""; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author != null ? author : ""; }
    public void setAuthor(String author) { this.author = author; }
    public String getIsbn() { return isbn != null ? isbn : ""; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getCategory() { return category != null ? category : ""; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description != null ? description : ""; }
    public void setDescription(String description) { this.description = description; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public int getAvailableQty() { return availableQty; }
    public void setAvailableQty(int availableQty) { this.availableQty = availableQty; }
    public boolean isAvailable() { return availableQty > 0; }
}
