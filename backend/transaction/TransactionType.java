package backend.transaction;

public enum TransactionType {
    // strictly buying farming supplies
    BUY,
    // strictly selling crops
    SELL,
    // adds newly harvested crops to inventory
    HARVEST,
    // removes materials assigned to a crop budget
    USE_MATERIAL
}
