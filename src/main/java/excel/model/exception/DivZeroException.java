package excel.model.exception;

public class DivZeroException extends Exception {
    public DivZeroException(String message) {
        super(message);
    }
    @Override
    public String toString() {
        return getMessage();
    }
}