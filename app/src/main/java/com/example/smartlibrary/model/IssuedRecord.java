package com.example.smartlibrary.model;

public class IssuedRecord {
    private String id, bookId, bookTitle, userId, dueDate, status;

    public IssuedRecord() {}
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getBookTitle() { return bookTitle != null ? bookTitle : ""; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    public String getUserId() { return userId != null ? userId : ""; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getDueDate() { return dueDate != null ? dueDate : ""; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = bookId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
