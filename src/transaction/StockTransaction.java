package src.transaction;

import java.time.LocalDateTime;
import java.util.UUID;

/** A change to crop or material stock. */
public record StockTransaction(
    String id,
    String itemName,
    String itemId,
    TransactionType type,
    int quantity,
    double unitPrice,
    Double netProfit,
    String pricingStrategyName,
    LocalDateTime recordedAt,
    String relatedCropName
) {
    /** Validates the identifiers, values, and relationships in a transaction. */
    public StockTransaction {
        if (id == null || id.isBlank() || itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("Transaction and item IDs are required.");
        }
        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("Item name is required.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Transaction type is required.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (!Double.isFinite(unitPrice) || unitPrice < 0) {
            throw new IllegalArgumentException("Unit price must be a nonnegative finite number.");
        }
        if (netProfit != null && !Double.isFinite(netProfit)) {
            throw new IllegalArgumentException("Net profit must be finite.");
        }
        if (recordedAt == null) {
            throw new IllegalArgumentException("Transaction date is required.");
        }
        if (type == TransactionType.USE_MATERIAL
                && (relatedCropName == null || relatedCropName.isBlank())) {
            throw new IllegalArgumentException("A crop is required when using a material.");
        }
    }

    /** Creates a transaction with a newly generated transaction ID. */
    public StockTransaction(String itemName, String itemId, TransactionType type,
            int quantity, double unitPrice, Double netProfit, String pricingStrategyName,
            LocalDateTime recordedAt, String relatedCropName) {
        this(UUID.randomUUID().toString(), itemName, itemId, type, quantity,
                unitPrice, netProfit, pricingStrategyName, recordedAt, relatedCropName);
    }

    /** Returns the transaction quantity multiplied by its unit price. */
    public double getTotalAmount() {
        return quantity * unitPrice;
    }
}
