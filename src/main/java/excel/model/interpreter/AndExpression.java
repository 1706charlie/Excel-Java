package excel.model.interpreter;

import excel.model.exception.DivZeroException;
import excel.model.exception.ValueException;

public class AndExpression extends BinaryExpression {
    public AndExpression(Expression left, Expression right) {
        super(left, right);
    }



    @Override
    public Value interpret() throws ValueException, DivZeroException {
        Value leftValue = getLeft().interpret();
        Value rightValue = getRight().interpret();

        if (!leftValue.isBoolean() || !rightValue.isBoolean()) {
            throw new ValueException("Logical operations require boolean values.");
        }

        boolean left = leftValue.getBooleanValue();
        boolean right = rightValue.getBooleanValue();

        return new Value( left && right);
    }

}
