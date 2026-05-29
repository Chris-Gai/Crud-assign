package com.evait.library.model;

/*
 * Book — catalog entity.
 * Represents an item the library owns. References Author via author_id (FK).
 * deleted_at supports soft deletes: null means active, non-null means removed.
 */
public class Book {

    private int id;
    private String title;
    private String isbn;
    private int authorId;
    private boolean available;
    private String deletedAt; // null = active; non-null = soft-deleted

    public Book() {}

    public Book(String title, String isbn, int authorId, boolean available) {
        this.title     = title;
        this.isbn      = isbn;
        this.authorId  = authorId;
        this.available = available;
    }

    // Getters
    public int getId()          { return id; }
    public String getTitle()    { return title; }
    public String getIsbn()     { return isbn; }
    public int getAuthorId()    { return authorId; }
    public boolean isAvailable(){ return available; }
    public String getDeletedAt(){ return deletedAt; }

    // Setters
    public void setId(int id)                { this.id = id; }
    public void setTitle(String title)       { this.title = title; }
    public void setIsbn(String isbn)         { this.isbn = isbn; }
    public void setAuthorId(int authorId)    { this.authorId = authorId; }
    public void setAvailable(boolean available){ this.available = available; }
    public void setDeletedAt(String deletedAt){ this.deletedAt = deletedAt; }

    @Override
    public String toString() {
        return String.format("Book[id=%-3d  title=%-30s  isbn=%-15s  authorId=%-3d  available=%b]",
                id, title, isbn, authorId, available);
    }
}
