package library.models;

import java.time.LocalDate;


public class Loan {
    private final int id;
    private final BookCopy bookBorrowed;
    private final Member borrower;
    private final LocalDate borrowedDate;
    private LocalDate returnDate = null;
    
    public Loan(int id, BookCopy bookBorrowed, Member borrower, LocalDate borrowedDate) {
        this.id = id;
        this.bookBorrowed = bookBorrowed;
        this.borrower = borrower;
        this.borrowedDate = borrowedDate;
    }
    public int getId() {
        return this.id;
    }
    
    public Member getBorrower() {
        return this.borrower;
    }

    public BookCopy getBookBorrowed() {
        return this.bookBorrowed;
    }
    
    public LocalDate getBorrowedDate() {
        return this.borrowedDate;
    }

    public LocalDate getReturnDate() {
        return this.returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    @Override
    public String toString() {
        return borrower.getName() + " has borrowed " + bookBorrowed.getBook().getTitle();
    }
}