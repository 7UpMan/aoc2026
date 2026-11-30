package day09;

import java.awt.geom.Point2D;
import java.util.List;

public class PolygonUtils {

    /**
     * Checks if a point is inside a polygon using ray casting.
     *
     * @param polygon List of vertices (must be ordered, clockwise or counter-clockwise).
     * @param test    The point to check.
     * @return true if inside, false otherwise.
     */
    public static boolean contains(List<Point2D> polygon, Point2D test) {
    int n = polygon.size();

    // First check boundary condition
    for (int i = 0, j = n - 1; i < n; j = i++) {
        if (pointOnSegment(test, polygon.get(i), polygon.get(j))) {
            return true; // on edge counts as inside
        }
    }

    // Standard ray casting
    boolean inside = false;
    for (int i = 0, j = n - 1; i < n; j = i++) {
        double xi = polygon.get(i).getX(), yi = polygon.get(i).getY();
        double xj = polygon.get(j).getX(), yj = polygon.get(j).getY();

        boolean intersect = ((yi > test.getY()) != (yj > test.getY())) &&
                            (test.getX() < (xj - xi) * (test.getY() - yi) / (yj - yi) + xi);

        if (intersect) inside = !inside;
    }

    return inside;
}

    private static boolean pointOnSegment(Point2D p, Point2D a, Point2D b) {
    double cross = (p.getY() - a.getY()) * (b.getX() - a.getX()) -
                   (p.getX() - a.getX()) * (b.getY() - a.getY());

    if (Math.abs(cross) > 1e-8) return false; // not collinear

    double dot = (p.getX() - a.getX()) * (b.getX() - a.getX()) +
                 (p.getY() - a.getY()) * (b.getY() - a.getY());

    if (dot < 0) return false; // before a

    double squaredLen = Math.pow(b.getX() - a.getX(), 2) +
                        Math.pow(b.getY() - a.getY(), 2);

    if (dot > squaredLen) return false; // beyond b

    return true; // lies on segment
}

    // Example usage
    public static void main(String[] args) {
        List<Point2D> polygon = List.of(
            new Point2D.Double(0, 0),
            new Point2D.Double(5, 0),
            new Point2D.Double(5, 5),
            new Point2D.Double(0, 5)
        );

        Point2D test1 = new Point2D.Double(3, 3); // inside
        Point2D test2 = new Point2D.Double(6, 3); // outside
        Point2D test3 = new Point2D.Double(4, 0); // inside

        System.out.println("Point (3,3) inside? " + contains(polygon, test1)); // true
        System.out.println("Point (6,3) inside? " + contains(polygon, test2)); // false
        System.out.println("Point (4,0) inside? " + contains(polygon, test3)); // true
    }
}