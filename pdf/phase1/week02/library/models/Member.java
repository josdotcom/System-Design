package library.models;

import java.util.*;

public class Member {
    private final int id;
    private final String name;
    private final MemberType memberType;
    private final List<Loan> borrows = new ArrayList<>();
    public boolean canBorrow() {
        return borrows.size() < memberType.getMaxBook();
    }

    public Member (int id, String name, MemberType memberType) {
        this.id = id;
        this.name = name;
        this.memberType = memberType;
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public MemberType getMemberType() {
        return this.memberType;
    }
    
    public List<Loan> getBorrows() {
        return Collections.unmodifiableList(borrows);
    }

    public void addLoan(Loan loan) {
        if (canBorrow()) borrows.add(loan);
        else throw new BorrowLimitExceededException(this);
    }

    public void removeLoan(Loan loan) {
        borrows.remove(loan);
    }

    @Override
    public String toString() {
        return name + " has borrowed " + borrows.size() + " books";
    }
}