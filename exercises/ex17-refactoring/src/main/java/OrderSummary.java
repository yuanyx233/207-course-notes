import java.util.Locale;

/**
 * Exercise (Chapter 13: Refactoring Techniques) — cleaning up a long method.
 *
 * <p>The behaviour of {@link #summarize(String, String[], double[])} is exactly
 * what it was before: {@code OrderSummaryTest} passed before this refactoring
 * and still passes after it. What changed is the structure.
 *
 * <p>Refactorings applied:
 *
 * <ul>
 *   <li><em>Extract Method</em> (13.2) — report building, per-item line
 *       formatting, subtotalling, premium counting and the discount rule each
 *       live in their own named method.
 *   <li><em>Split Loop</em> (13.5) — the one loop that both totalled prices and
 *       counted premium items is now two loops, each doing one job.
 *   <li><em>Slide Statements</em> (13.6) — each value is now computed next to
 *       where it is used, rather than being declared far above.
 *   <li><em>Introduce Parameter Object</em> — the four money values travel
 *       together as an {@link OrderTotals}, so the report method takes one
 *       argument for them instead of four.
 *   <li>The magic numbers 0.13, 200.0, 0.10 and 100.0 are now named constants.
 * </ul>
 *
 * <p>Relevant reading: 13.2 Extract Method, 13.5 Split Loop, 13.6 Slide
 * Statements.
 */
public class OrderSummary {

  /** The tax rate charged on the discounted amount. */
  private static final double TAX_RATE = 0.13;

  /** A subtotal strictly greater than this amount earns a discount. */
  private static final double DISCOUNT_THRESHOLD = 200.0;

  /** The fraction of the subtotal taken off when the discount applies. */
  private static final double DISCOUNT_RATE = 0.10;

  /** An item costing at least this much counts as a "premium" item. */
  private static final double PREMIUM_ITEM_THRESHOLD = 100.0;

  /** The line that separates the report's heading from its body. */
  private static final String SEPARATOR = "----------------------";

  /**
   * Builds a human-readable, multi-line summary of an order.
   *
   * <p>An order gets a 10% discount when its subtotal is more than $200, and tax
   * is then charged on the discounted amount. An item costing $100 or more counts
   * as a "premium" item.
   *
   * @param customer the customer's name
   * @param itemNames the name of each item, in order
   * @param itemPrices the price of each item, in the same order as {@code itemNames}
   * @return the formatted summary, with lines separated by {@code \n}
   */
  public static String summarize(String customer, String[] itemNames, double[] itemPrices) {
    OrderTotals totals = totalsFor(itemPrices);
    return buildReport(customer, itemNames, itemPrices, totals);
  }

  /**
   * Returns the money values and the premium-item count for the given prices.
   *
   * @param itemPrices the price of each item in the order
   * @return the totals for the order
   */
  private static OrderTotals totalsFor(double[] itemPrices) {
    double subtotal = subtotalOf(itemPrices);
    double discount = discountFor(subtotal);
    double taxable = subtotal - discount;
    double tax = taxable * TAX_RATE;
    return new OrderTotals(subtotal, discount, tax, taxable + tax, countPremiumItems(itemPrices));
  }

  /**
   * Returns the sum of the given prices.
   *
   * @param itemPrices the price of each item in the order
   * @return the subtotal before any discount or tax
   */
  private static double subtotalOf(double[] itemPrices) {
    double subtotal = 0.0;
    for (double price : itemPrices) {
      subtotal += price;
    }
    return subtotal;
  }

  /**
   * Returns how many of the given prices are premium prices.
   *
   * @param itemPrices the price of each item in the order
   * @return the number of items costing at least {@link #PREMIUM_ITEM_THRESHOLD}
   */
  private static int countPremiumItems(double[] itemPrices) {
    int premiumCount = 0;
    for (double price : itemPrices) {
      if (price >= PREMIUM_ITEM_THRESHOLD) {
        premiumCount++;
      }
    }
    return premiumCount;
  }

  /**
   * Returns the discount earned by the given subtotal.
   *
   * @param subtotal the order's subtotal
   * @return the amount to take off, or 0.0 if the subtotal does not earn one
   */
  private static double discountFor(double subtotal) {
    if (subtotal > DISCOUNT_THRESHOLD) {
      return subtotal * DISCOUNT_RATE;
    }
    return 0.0;
  }

  /**
   * Formats the order as the report returned to the caller.
   *
   * @param customer the customer's name
   * @param itemNames the name of each item, in order
   * @param itemPrices the price of each item, in the same order as {@code itemNames}
   * @param totals the money values and premium-item count for the order
   * @return the formatted report
   */
  private static String buildReport(
      String customer, String[] itemNames, double[] itemPrices, OrderTotals totals) {
    StringBuilder report = new StringBuilder();
    report.append("Order summary for ").append(customer).append("\n");
    report.append(SEPARATOR).append("\n");
    for (int i = 0; i < itemNames.length; i++) {
      report.append(itemLine(itemNames[i], itemPrices[i]));
    }
    report.append(String.format(Locale.US, "Items: %d\n", itemNames.length));
    report.append(String.format(Locale.US, "Premium items: %d\n", totals.premiumCount));
    report.append(String.format(Locale.US, "Subtotal: $%.2f\n", totals.subtotal));
    report.append(String.format(Locale.US, "Discount: $%.2f\n", totals.discount));
    report.append(String.format(Locale.US, "Tax: $%.2f\n", totals.tax));
    report.append(String.format(Locale.US, "Total: $%.2f", totals.total));
    return report.toString();
  }

  /**
   * Formats one item's line of the report.
   *
   * @param name the item's name
   * @param price the item's price
   * @return the line, ending in a newline
   */
  private static String itemLine(String name, double price) {
    return String.format(Locale.US, "%s: $%.2f\n", name, price);
  }

  /** The money values of one order, plus how many of its items are premium items. */
  private static class OrderTotals {

    private final double subtotal;
    private final double discount;
    private final double tax;
    private final double total;
    private final int premiumCount;

    OrderTotals(double subtotal, double discount, double tax, double total, int premiumCount) {
      this.subtotal = subtotal;
      this.discount = discount;
      this.tax = tax;
      this.total = total;
      this.premiumCount = premiumCount;
    }
  }
}
