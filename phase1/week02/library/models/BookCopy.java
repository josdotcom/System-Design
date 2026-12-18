package library.models;

public class BookCopy {
    private final int id;
    private  final Book book;
    private  boolean borrowed;

    public BookCopy(int id, Book book) {
        this.id = id;
        this.book = book;
        this.borrowed = false;
    }

    public int getId() {
        return this.id;
    }

    public Book getBook() {
        return this.book;
    } 
    
    public boolean getBorrowed() {
        return this.borrowed;
    }

    public void setBorrowed(boolean borrowed) {
        this.borrowed = borrowed;
    }
    
    @Override
    public String toString() {
        return book.toString() + " is borrowed: "+ borrowed;
    }
}