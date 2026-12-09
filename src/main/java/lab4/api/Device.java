package lab4.api;

public interface Device extends ControlTarget {
    void initialize();

    void restart();

    DeviceStatus status();
}
