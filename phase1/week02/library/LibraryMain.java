package library;

import library.models.*;
import library.service.*;
import java.time.LocalDate;
import java.util.*;

public class LibraryMain {
    public static void main(String[] args) {
        LibraryService library = new LibraryService(new PerDayLateFeeCalculator());

        // 1. Setup: 2 books x 2 copies, 1 student, 1 faculty
        System.out.println(library.addBook("978-0747532699", "Harry Potter and the Philosopher's Stone", "J.K. Rowling", 2));
        System.out.println(library.addBook("978-0132350884", "Clean Code", "Robert C. Martin", 2));
        int student = library.registerMember("Asha", MemberType.STUDENT);
        int faculty = library.registerMember("Dr. Rao", MemberType.FACULTY);

        // "Today" is passed in, so the demo can pretend any date
        LocalDate dec1 = LocalDate.of(2026, 12, 1);

        // 2. Student borrows 3 books (the limit for STUDENT)
        library.borrow(student, "978-0747532699", dec1);   // Harry Potter, copy 1
        Loan cleanCode1 = library.borrow(student, "978-0132350884", dec1);   // Clean Code, copy 1 (kept: returned below)
        library.borrow(student, "978-0132350884", dec1);                     // Clean Code, copy 2
        System.out.println("Student holds: " + library.booksHeld(student).size() + " books");

        // 3. 4th borrow must fail on the LIMIT (Harry Potter copy 2 is still free)
        try {
            library.borrow(student, "978-0747532699", dec1);
            System.out.println("ERROR: 4th borrow should have failed");
        } catch (BorrowLimitExceededException | BookNotAvailableException e) {
            System.out.println("4th borrow failed as expected: " + e.getMessage());
        }

        // 4. Return Clean Code 20 days late -> (20 - 14) * 10 = 60
        int fee = library.returnBook(cleanCode1.getId(), student, "978-0132350884", dec1.plusDays(20));
        System.out.println("Late fee: Rs " + fee + "   (expected 60)");
        System.out.println("Student holds: " + library.booksHeld(student).size() + " books");

        // 5. Search "harry" (partial, case-insensitive)
        List<Book> results = library.searchBook("harry");
        System.out.println("Search 'harry' found " + results.size() + " result(s):");
        for (Book b : results) {
            System.out.println("  " + b);
        }
    }
}
