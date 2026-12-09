package lab4.vendor;

public final class VendorTv {
    private final boolean responding;
    private boolean powered;

    public VendorTv(boolean responding) {
        this.responding = responding;
    }

    public int ping() {
        return responding ? 0 : -1;
    }

    public void power(boolean enabled) {
        powered = enabled;
    }

    public boolean powered() {
        return powered;
    }
}
