package excel.model.exception;

public class CircularException extends Exception {
    public CircularException(String message) {
        super(message);
    }
    @Override
    public String toString() {
        return getMessage();
    }
}