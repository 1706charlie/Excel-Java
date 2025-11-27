package excel.model.interpreter;

public class BooleanExpression implements Expression{
    private final boolean bool;

    public BooleanExpression(boolean bool) {
        this.bool = bool;
    }
    @Override
    public Value interpret() {
        return new Value(bool);
    }
}