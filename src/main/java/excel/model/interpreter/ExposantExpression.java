package excel.model.interpreter;

import excel.model.exception.DivZeroException;
import excel.model.exception.ValueException;

class ExposantExpression extends BinaryExpression {
    public ExposantExpression(Expression left, Expression right) {
        super(left, right);
    }


    @Override
    public Value interpret() throws ValueException, DivZeroException {
        Value leftValue = getLeft().interpret();
        Value rightValue = getRight().interpret();

        if (leftValue.isDouble() && rightValue.isDouble()) {
            return new Value(Math.pow(rightValue.getDoubleValue(), leftValue.getDoubleValue()));
        } else {
            throw new ValueException("Require double values.");
        }
    }
}
