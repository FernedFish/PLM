package backend.calculator;

public class RetailProfitStrategy implements ProfitStrategy {
  @Override
  public double getSellingPrice(CropBudget budget) {
    return budget.getRetailPrice();
  }
}
