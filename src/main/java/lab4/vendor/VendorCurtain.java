package lab4.vendor;

public final class VendorCurtain {
    private final boolean connected;
    private int position;

    public VendorCurtain(boolean connected) {
        this.connected = connected;
    }

    public boolean connected() {
        return connected;
    }

    public void moveTo(int position) {
        this.position = position;
    }

    public int position() {
        return position;
    }
}
