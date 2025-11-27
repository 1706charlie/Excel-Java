package excel.model.interpreter;

import excel.model.exception.SyntaxException;

public class StringExpression implements Expression {
    private final String text;

    public StringExpression(String text) throws SyntaxException {
        if (text == null || text.isBlank()) {
            throw new SyntaxException("La chaîne de caractères ne peut pas être null ou vide.");
        }
        this.text = text;
    }

    @Override
    public Value interpret() {
        return new Value(text);
    }
}
