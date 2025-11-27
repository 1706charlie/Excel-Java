package excel.model.interpreter;

abstract class BinaryExpression implements Expression {
    private final Expression left;
    private final Expression right;

    public Expression getLeft() { return left; }

    public Expression getRight() {
        return right;
    }

    public BinaryExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }
}