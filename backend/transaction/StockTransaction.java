package backend.transaction;

import java.time.LocalDateTime;

/** A change to crop or material stock. */
public record StockTransaction(
    String itemName,
    TransactionType type,
    int quantity,
    double unitPrice,
    double netProfit,
    String pricingStrategyName,
    LocalDateTime recordedAt,
    String relatedCropName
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
        if (type == TransactionType.USE_MATERIAL
                && (relatedCropName == null || relatedCropName.isBlank())) {
            throw new IllegalArgumentException("A crop is required when using a material.");
        }
    }

    public double getTotalAmount() {
        return quantity * unitPrice;
    }
}
