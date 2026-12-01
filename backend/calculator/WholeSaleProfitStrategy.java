package backend.calculator;

public class WholesaleProfitStrategy implements ProfitStrategy {
  @Override
  public double getSellingPrice(CropBudget budget) {
    return budget.getWholesalePrice();
  }
}
