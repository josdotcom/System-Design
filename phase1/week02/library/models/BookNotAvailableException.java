package library.models;

public class BookNotAvailableException extends RuntimeException {
    public BookNotAvailableException(Book book) {
        super("Book " + book.getTitle() + " is not available");
    }
}