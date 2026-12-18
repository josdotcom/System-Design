package library.service;

import java.time.LocalDate;

public interface LateFeeCalculator {
    public int calculateFee(LocalDate borrowedDate, LocalDate returnDate);
}