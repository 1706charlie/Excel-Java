package excel.model.interpreter;

import excel.model.exception.DivZeroException;
import excel.model.exception.ValueException;

class AddExpression extends BinaryExpression {
    public AddExpression(Expression left, Expression right) {
        super(left, right);
    }

    @Override
    public Value interpret() throws ValueException, DivZeroException {
        Value leftValue = getLeft().interpret();
        Value rightValue = getRight().interpret();

        if (leftValue.isDouble() && rightValue.isDouble()) {
            return new Value(leftValue.getDoubleValue() + rightValue.getDoubleValue());
        }

        else {
            throw new ValueException("Addition uniquement supportée pour les nombres ou la concaténation de chaînes.");
        }
    }
}
