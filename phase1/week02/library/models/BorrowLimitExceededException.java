package library.models;

public class BorrowLimitExceededException extends RuntimeException {
    public BorrowLimitExceededException(Member member) {
        super("Member " + member.getId() + " (" + member.getName() + ") has reached the book limit");
    }
}