package com.evait.library.model;

import java.time.LocalDate;

/*
 * Loan — transactional / event entity.
 * Records that a borrower checked out a book on a given date.
 * References Book via book_id (FK). Has no meaning without a Book.
 * return_date is nullable: null means the book is still on loan.
 */
public class Loan {

    private int id;
    private int bookId;
    private String borrowerName;
    private LocalDate loanDate;
    private LocalDate returnDate; // null = still out

    public Loan() {}

    public Loan(int bookId, String borrowerName, LocalDate loanDate) {
        this.bookId       = bookId;
        this.borrowerName = borrowerName;
        this.loanDate     = loanDate;
    }

    // Getters
    public int getId()                { return id; }
    public int getBookId()            { return bookId; }
    public String getBorrowerName()   { return borrowerName; }
    public LocalDate getLoanDate()    { return loanDate; }
    public LocalDate getReturnDate()  { return returnDate; }

    // Setters
    public void setId(int id)                        { this.id = id; }
    public void setBookId(int bookId)                { this.bookId = bookId; }
    public void setBorrowerName(String borrowerName) { this.borrowerName = borrowerName; }
    public void setLoanDate(LocalDate loanDate)      { this.loanDate = loanDate; }
    public void setReturnDate(LocalDate returnDate)  { this.returnDate = returnDate; }

    @Override
    public String toString() {
        return String.format(
            "Loan[id=%-3d  bookId=%-3d  borrower=%-20s  loanDate=%s  returnDate=%s]",
            id, bookId, borrowerName, loanDate,
            returnDate != null ? returnDate.toString() : "OUTSTANDING");
    }
}
