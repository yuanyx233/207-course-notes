/**
 * A rectangle with a width and a height, which can be scaled and compared by area.
 */
public class Rectangle {
  private double width;
  private double height;

  /**
   * Constructs a rectangle with the given width and height.
   *
   * @param width the width of the rectangle
   * @param height the height of the rectangle
   */
  public Rectangle(double width, double height) {
    this.width = width;
    this.height = height;
  }

  /**
   * Returns the area of this rectangle.
   *
   * @return the width multiplied by the height
   */
  public double area() {
    return width * height;
  }

  /**
   * Scales this rectangle by multiplying both of its dimensions by the given factor.
   *
   * @param factor the value by which the width and the height are multiplied
   */
  public void scale(double factor) {
    width = width * factor;
    height = height * factor;
  }

  /**
   * Returns whether this rectangle has a strictly larger area than the given rectangle.
   *
   * @param other the rectangle to compare this rectangle to
   * @return true if this rectangle's area is greater than the other rectangle's area
   */
  public boolean isLargerThan(Rectangle other) {
    return area() > other.area();
  }
}
