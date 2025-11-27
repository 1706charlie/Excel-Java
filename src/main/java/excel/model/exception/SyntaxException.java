package excel.model.exception;

public class SyntaxException extends Exception {
    public SyntaxException(String message) {
        super(message);
    }
    @Override
    public String toString() {
        return getMessage();
    }
}
