package excel.model.exception;

public class ValueException extends Exception {
    public ValueException(String message) {
        super(message);
    }
    @Override
    public String toString() { return getMessage(); }
}