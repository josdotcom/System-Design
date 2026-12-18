package library.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class PerDayLateFeeCalculator implements LateFeeCalculator {
    public int calculateFee(LocalDate borrowedDate, LocalDate returnDate) {
        int days = (int) ChronoUnit.DAYS.between(borrowedDate, returnDate);
        if (days > 14) return (days - 14) * 10;
        return 0;
    }
}