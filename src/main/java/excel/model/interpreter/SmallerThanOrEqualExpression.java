package excel.model.interpreter;

import excel.model.exception.DivZeroException;
import excel.model.exception.ValueException;

public class SmallerThanOrEqualExpression extends BinaryExpression {
    public SmallerThanOrEqualExpression(Expression left, Expression right) {
        super(left, right);
    }


    @Override
    public Value interpret() throws ValueException, DivZeroException {
        Value leftValue = getLeft().interpret();
        Value rightValue = getRight().interpret();

        if (!leftValue.isDouble() || !rightValue.isDouble()) {
            throw new ValueException("Require double values.");
        }

        double left = leftValue.getDoubleValue();
        double right = rightValue.getDoubleValue();

        return new Value(left <= right);
    }

}
