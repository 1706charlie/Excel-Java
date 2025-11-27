package excel.model.interpreter;

import excel.model.exception.DivZeroException;
import excel.model.exception.ValueException;

public class NotEqualsExpression extends BinaryExpression {
    public NotEqualsExpression(Expression left, Expression right) {
        super(left, right);
    }

    @Override
    public Value interpret() throws ValueException, DivZeroException {
        Value leftValue = getLeft().interpret();
        Value rightValue = getRight().interpret();

        boolean result;
        if (leftValue.isDouble() && rightValue.isDouble()) {
            result = leftValue.getDoubleValue().equals(rightValue.getDoubleValue());
        } else if (leftValue.isBoolean() && rightValue.isBoolean()) {
            result = leftValue.getBooleanValue().equals(rightValue.getBooleanValue());
        } else {
            throw new ValueException("Requires both values to be of the same type.");

        }

        return new Value(!result);
    }

}
