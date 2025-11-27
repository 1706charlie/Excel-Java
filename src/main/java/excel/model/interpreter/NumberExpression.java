package excel.model.interpreter;

public class NumberExpression implements Expression{
    private final double number;

    public NumberExpression(double number) {
        this.number = number;
    }
    @Override
    public Value interpret() {
        return new Value(number);
    }
}
