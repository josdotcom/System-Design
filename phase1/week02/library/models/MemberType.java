package library.models;

public enum MemberType {
    STUDENT(3), FACULTY(10);
    private final int maxBooks;

    MemberType(int maxBooks) {
        this.maxBooks = maxBooks;
    }

    public int getMaxBook() {
        return this.maxBooks;
    }
}