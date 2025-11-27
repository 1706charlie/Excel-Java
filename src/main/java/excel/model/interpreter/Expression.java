package excel.model.interpreter;

import excel.model.exception.DivZeroException;
import excel.model.exception.ValueException;

public interface Expression {
    Value interpret() throws ValueException, DivZeroException;
}
