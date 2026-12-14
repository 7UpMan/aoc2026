package common;

/**
 * An exact fraction num/den, for sums where rounding errors matter.
 *
 * Why not just use double? A double can't hold most fractions exactly, so small
 * errors creep in. For example 1/3 + 1/3 + 1/3 - 1 may not come out as exactly
 * 0, which breaks any "is this exactly zero?" check. A Fraction keeps the exact
 * value, so 1/3 + 1/3 + 1/3 - 1 is always exactly 0.
 *
 * Every Fraction is stored in a standard form:
 * <ul>
 * <li>in lowest terms, so 2/4 is stored as 1/2</li>
 * <li>with a positive denominator, so 1/-2 is stored as -1/2</li>
 * <li>with zero stored as 0/1</li>
 * </ul>
 * Because of this, two Fractions with the same value always have the same num
 * and den, so the equals() and hashCode() that records provide work correctly.
 * For example new Fraction(2, 4).equals(new Fraction(-1, -2)) is true.
 *
 * Fractions can't be changed once created; every arithmetic method returns a
 * new Fraction. The arithmetic uses Math's *Exact methods, so if a number gets
 * too big for a long an ArithmeticException is thrown rather than the value
 * silently wrapping round to a wrong answer.
 *
 * @param num the numerator (the top), which carries the sign
 * @param den the denominator (the bottom), always greater than zero
 */
public record Fraction(long num, long den) {

    /**
     * Compact constructor. This runs before the fields are set, so it can put
     * the values into the standard form described above.
     *
     * @throws ArithmeticException if den is zero
     */
    public Fraction {
        if (den == 0) {
            throw new ArithmeticException("Zero denominator");
        }

        // Keep the sign on the numerator: 1/-2 becomes -1/2, and -1/-2 becomes 1/2
        if (den < 0) {
            num = Math.negateExact(num);
            den = Math.negateExact(den);
        }

        // Divide top and bottom by their greatest common divisor to get lowest
        // terms. gcd(0, den) is den, so any zero becomes 0/1.
        long g = gcd(Math.abs(num), den);
        num /= g;
        den /= g;
    }

    /**
     * Create a Fraction for a whole number, so 5 becomes 5/1.
     *
     * @param n the whole number
     * @return Fraction
     */
    public static Fraction of(long n) {
        return new Fraction(n, 1);
    }

    /**
     * The greatest common divisor of a and b: the largest number that divides
     * both of them exactly. This uses Euclid's algorithm, which relies on the
     * fact that gcd(a, b) is the same as gcd(b, a % b). Each step makes the
     * numbers smaller, and when b reaches 0 the answer is a.
     *
     * For example gcd(48, 18): (48, 18) -> (18, 12) -> (12, 6) -> (6, 0) -> 6.
     *
     * @param a a number that is zero or more
     * @param b a number that is zero or more
     * @return the greatest common divisor, or a if b is zero
     */
    public static long gcd(long a, long b) {
        while (b != 0) {
            long remainder = a % b;
            a = b;
            b = remainder;
        }
        return a;
    }

    /**
     * Add another Fraction to this one: a/b + c/d = (ad + cb) / bd.
     *
     * @param o the Fraction to add
     * @return a new Fraction holding the sum
     */
    public Fraction add(Fraction o) {
        return new Fraction(
                Math.addExact(Math.multiplyExact(num, o.den), Math.multiplyExact(o.num, den)),
                Math.multiplyExact(den, o.den));
    }

    /**
     * Subtract another Fraction from this one, by adding its negative.
     *
     * @param o the Fraction to subtract
     * @return a new Fraction holding the difference
     */
    public Fraction subtract(Fraction o) {
        return add(o.negate());
    }

    /**
     * Multiply this Fraction by another: a/b * c/d = ac / bd.
     *
     * @param o the Fraction to multiply by
     * @return a new Fraction holding the product
     */
    public Fraction multiply(Fraction o) {
        return new Fraction(Math.multiplyExact(num, o.num), Math.multiplyExact(den, o.den));
    }

    /**
     * Divide this Fraction by another. Dividing by c/d is the same as
     * multiplying by d/c.
     *
     * @param o the Fraction to divide by
     * @return a new Fraction holding the result
     * @throws ArithmeticException if o is zero
     */
    public Fraction divide(Fraction o) {
        return multiply(new Fraction(o.den, o.num));
    }

    /**
     * Change the sign, so 1/2 becomes -1/2 and -1/2 becomes 1/2.
     *
     * @return a new Fraction with the opposite sign
     */
    public Fraction negate() {
        return new Fraction(Math.negateExact(num), den);
    }

    /**
     * Check whether this Fraction is exactly zero.
     *
     * @return true if the value is zero
     */
    public boolean isZero() {
        return num == 0;
    }

    /**
     * Get the value as a long. Only works for whole numbers, so 6/1 gives 6
     * but 1/2 throws an exception rather than being rounded.
     *
     * @return the value as a long
     * @throws ArithmeticException if the value is not a whole number
     */
    public long toLongExact() {
        if (den != 1) {
            throw new ArithmeticException(this + " is not a whole number");
        }
        return num;
    }

    /**
     * The value as text: whole numbers on their own, such as "3", and
     * everything else as "num/den", such as "-1/2".
     */
    @Override
    public String toString() {
        return den == 1 ? Long.toString(num) : num + "/" + den;
    }
}
