package excel.model.interpreter;

import excel.model.exception.DivZeroException;
import excel.model.exception.ValueException;

class DivideExpression extends BinaryExpression {
    public DivideExpression(Expression left, Expression right) {
        super(left, right);
    }

    @Override
    public Value interpret() throws ValueException, DivZeroException {
        Value leftValue = getLeft().interpret();
        Value rightValue = getRight().interpret();

        if (leftValue.isDouble() && rightValue.isDouble()) {
            if (leftValue.getDoubleValue() == 0.0 || rightValue.getDoubleValue() == 0.0){
                throw new DivZeroException("On peut pas diviser par 0");
            }

            return new Value(leftValue.getDoubleValue() / rightValue.getDoubleValue());
        } else {
            throw new ValueException("Require double values.");
        }
    }
}

