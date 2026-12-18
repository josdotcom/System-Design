package library.service;

import library.models.*;
import java.util.*;
import java.time.LocalDate;

record LoanKey(int loanid, int memberId, String isbn) {};

public class LibraryService {
    Map<String, List<BookCopy>> booksInLibrary = new HashMap<>();
    Map<String, Book> books = new HashMap<>(); 
    Map<Integer, Member> members = new HashMap<>();
    Map<LoanKey, Loan> loans = new HashMap<>();

    LateFeeCalculator lateFeeCalculator;
    int membersId = 0;
    int loansId = 0;
    int bookCopyId = 0;

    public LibraryService(LateFeeCalculator lateFeeCalculator) {
        this.lateFeeCalculator = lateFeeCalculator;
    }

    public String addBook(String isbn, String title, String author, int copies) {
        Book newBook = new Book(isbn, title, author);
        if (!books.containsKey(isbn)) {
            books.put(isbn, newBook);
        }
        List<BookCopy> bookCopy = booksInLibrary.get(isbn);
        if (bookCopy == null) bookCopy = new ArrayList<>();
        for (int i = 0; i < copies; i++) {
            bookCopy.add(new BookCopy(++bookCopyId, newBook));
        }
        booksInLibrary.put(isbn, bookCopy);
        return copies + " of " + title + " is added successfully";
    }

    public int registerMember (String name, MemberType memberType) {
        int id = membersId++;
        Member member = new Member(id, name, memberType);
        members.put(id, member);
        return id;
    }

    public Loan borrow(int memberId, String isbn, LocalDate borrowedDate) {
        int id = loansId++;
        Member borrower = members.get(memberId);
        // for simplicity not handling the null case
        List<BookCopy> listOfCopies = booksInLibrary.get(isbn);
        BookCopy available = null;
        for (BookCopy copy: listOfCopies) {
            if (!copy.getBorrowed()) {
                available = copy;
                break;
            }
        }
        Loan loan;
        if (available == null) {
            throw new BookNotAvailableException(books.get(isbn));
        }
        else {
            LoanKey loanKey = new LoanKey(id, memberId, isbn);
            loan = new Loan(id, available, borrower, borrowedDate);
            borrower.addLoan(loan);
            available.setBorrowed(true);
            loans.put(loanKey, loan);
        }
        return loan;
    }

    public int returnBook(int id, int memberId, String isbn, LocalDate returnDate) {
        LoanKey loanKey = new LoanKey(id, memberId, isbn);
        Loan loan = loans.get(loanKey);
        loan.setReturnDate(returnDate);
        loan.getBookBorrowed().setBorrowed(false);

        Member member = members.get(memberId);
        member.removeLoan(loan);
        return lateFeeCalculator.calculateFee(loan.getBorrowedDate(), returnDate);
    }

    public List<Book> searchBook(String text) {
        // search the title
        Set<Book> searchResult = new HashSet<>(searchTitle(text));
        // search the author
        searchResult.addAll(searchAuthor(text));
        return new ArrayList<>(searchResult);

    }

    public List<Book> searchTitle(String text) {
        List<Book> results = new ArrayList<>();
        for (Book copy : books.values()) {
            if (copy.getTitle().toLowerCase().contains(text.toLowerCase())) {
                results.add(copy);
            }
        }
        return results;
    }

    public List<Book> searchAuthor(String text) {
        List<Book> results = new ArrayList<>();
        for (Book copy : books.values()) {
            if (copy.getAuthor().toLowerCase().contains(text.toLowerCase())) {
                results.add(copy);
            }
        }
        return results;
    }

    public List<BookCopy> booksHeld(int memberId) {
        Member member = members.get(memberId);
        List<Loan> loans = member.getBorrows();
        List<BookCopy> result = new ArrayList<>();
        for (Loan loan: loans) {
            result.add(loan.getBookBorrowed());
        }
        return result;
    }
}