package src.market;
import src.storage.CsvStore;
import java.time.LocalDate;
import java.util.*;
public final class MarketPriceService {
    public record Quote(String id, String crop, String unit, double price, LocalDate date, String source) {
        /** Validates and trims a saved market quote's fields. */
        public Quote {
            if (id == null || id.isBlank() || crop == null || crop.isBlank() || unit == null || unit.isBlank()
                    || source == null || source.isBlank() || date == null || !Double.isFinite(price) || price < 0)
                throw new IllegalArgumentException("Enter a crop, unit, nonnegative price, date, and market/source.");
            crop = crop.trim(); unit = unit.trim(); source = source.trim();
        }
    }
    private final CsvStore store;
    private static final String HEADER = "id,crop,unit,price,date,source";
    /** Creates a service that reads and writes market quotes through the CSV store. */
    public MarketPriceService(CsvStore store) { this.store = Objects.requireNonNull(store); }
    /** Returns saved quotes with the most recent observation first. */
    public List<Quote> all() {
        return store.loadTable("market_prices.csv", HEADER, 6).stream().map(r -> new Quote(r.get(0),r.get(1),r.get(2),
                Double.parseDouble(r.get(3)),LocalDate.parse(r.get(4)),r.get(5))).sorted(Comparator.comparing(Quote::date).reversed()).toList();
    }
    /** Inserts a quote or replaces the saved quote with the same ID. */
    public void save(Quote quote) {
        var rows = new ArrayList<>(all()); rows.removeIf(q -> q.id().equals(quote.id())); rows.add(quote); write(rows);
    }
    /** Removes the quote with the supplied ID, if present. */
    public void delete(String id) { var rows = new ArrayList<>(all()); rows.removeIf(q -> q.id().equals(id)); write(rows); }
    /** Replaces the persisted quote table with the supplied rows. */
    private void write(List<Quote> rows) {
        store.saveTable("market_prices.csv",HEADER,rows.stream().map(q -> List.of(q.id(),q.crop(),q.unit(),
                Double.toString(q.price()),q.date().toString(),q.source())).toList());
    }
}
