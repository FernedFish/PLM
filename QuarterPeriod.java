package plm.backend.quarter;

import java.time.LocalDate;

public record QuarterPeriod(int year, Quarter quarter) {
    public static QuarterPeriod from(LocalDate date) {
        int month = date.getMonthValue();
        Quarter q = month <= 3 ? Quarter.Q1 : month <= 6 ? Quarter.Q2 : month <= 9 ? Quarter.Q3 : Quarter.Q4;
        return new QuarterPeriod(date.getYear(), q);
    }
    @Override public String toString() { return year + "-" + quarter; }
}
