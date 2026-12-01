package backend.quarter;

import java.time.LocalDate;

public record QuarterPeriod(int year, Quarter quarter) {

    // Works out the quarter for any given date
    public static QuarterPeriod from(LocalDate date) {
        int month = date.getMonthValue();
        Quarter q = month <= 3 ? Quarter.Q1
                  : month <= 6 ? Quarter.Q2
                  : month <= 9 ? Quarter.Q3
                  : Quarter.Q4;
        return new QuarterPeriod(date.getYear(), q);
    }

    // Shortcut: the quarter for today's date
    public static QuarterPeriod current() {
        return from(LocalDate.now());
    }

    public String getLabel() {
        return year + "-" + quarter;   // e.g. "2026-Q4"
    }
}
