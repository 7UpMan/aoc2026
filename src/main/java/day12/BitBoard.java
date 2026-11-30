package day12;

public class BitBoard {

    private final int width;
    private final int height;
    private final long[] bits;   // Enough 64-bit blocks to cover width*height

    public BitBoard(int width, int height) {
        this.width = width;
        this.height = height;
        int size = ((width * height) + 63) >>> 6; // number of 64-bit blocks
        this.bits = new long[size];
    }

    private int index(int x, int y) {
        return y * width + x;
    }

    private int block(int bitIndex) {
        return bitIndex >>> 6; // divide by 64
    }

    private long mask(int bitIndex) {
        return 1L << (bitIndex & 63);
    }

    public void set(int x, int y) {
        int idx = index(x, y);
        bits[block(idx)] |= mask(idx);
    }

    public void clear(int x, int y) {
        int idx = index(x, y);
        bits[block(idx)] &= ~mask(idx);
    }

    public boolean get(int x, int y) {
        int idx = index(x, y);
        return (bits[block(idx)] & mask(idx)) != 0;
    }

    public boolean intersects(BitBoard other) {
        for (int i = 0; i < bits.length; i++) {
            if ((this.bits[i] & other.bits[i]) != 0)
                return true;
        }
        return false;
    }

    public void or(BitBoard other) {
        for (int i = 0; i < bits.length; i++) {
            this.bits[i] |= other.bits[i];
        }
    }

    public void xor(BitBoard other) {
        for (int i = 0; i < bits.length; i++) {
            this.bits[i] ^= other.bits[i];
        }
    }

    public void and(BitBoard other) {
        for (int i = 0; i < bits.length; i++) {
            this.bits[i] &= other.bits[i];
        }
    }

    public BitBoard copy() {
        BitBoard bb = new BitBoard(width, height);
        System.arraycopy(this.bits, 0, bb.bits, 0, bits.length);
        return bb;
    }
}
