package backend.transaction;

import java.time.LocalDateTime;

/** A farm supply purchase or a sale of a farmer-grown crop. */
public record StockTransaction(
    String itemName,
    TransactionType type,
    int quantity,
    double unitPrice,
    double netProfit,
    String pricingStrategyName,
    LocalDateTime recordedAt
) {
    public StockTransaction {
        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("Item name is required.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Transaction type is required.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        if (recordedAt == null) {
            throw new IllegalArgumentException("Transaction date is required.");
        }
    }

    public double getTotalAmount() {
        return quantity * unitPrice;
    }
}
