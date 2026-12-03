import backend.quarter.Quarter;
import java.time.LocalDate;

public record QuarterPeriod(int year, Quarter quarter) {
    public QuarterPeriod {
        if (quarter == null) {
            throw new IllegalArgumentException("Quarter is required.");
        }
    }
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
    public String getLabel() {
        return year + "-" + quarter;
    }
    @Override
    public String toString() {
        return getLabel();
    }
}
