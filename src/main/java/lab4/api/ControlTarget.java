package lab4.api;

public interface ControlTarget {
    String id();

    boolean supports(Operation operation);

    void apply(Operation operation);
}
