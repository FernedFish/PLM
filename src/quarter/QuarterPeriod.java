package src.quarter;

import java.time.LocalDate;

public record QuarterPeriod(int year, Quarter quarter) {
    /** Ensures the period has a valid quarter. */
    public QuarterPeriod {
        if (quarter == null) {
            throw new IllegalArgumentException("Quarter is required.");
        }
    }
    /** Converts a calendar date to its year and quarter. */
    public static QuarterPeriod from(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date is required.");
        }
        int month = date.getMonthValue();
        Quarter q = month <= 3 ? Quarter.Q1 
                    : month <= 6 ? Quarter.Q2 
                    : month <= 9 ? Quarter.Q3 
                    : Quarter.Q4;
        return new QuarterPeriod(date.getYear(), q);
    }
    /** Formats this period as a year followed by its quarter. */
    public String getLabel() {
        return year + "-" + quarter;
    }
    /** Returns the same readable year-quarter label used by reports. */
    @Override
    public String toString() {
        return getLabel();
    }
}
