package nu.henrikvester.haraldlang.ast.expressions;

import nu.henrikvester.haraldlang.ast.types.HLInt;
import nu.henrikvester.haraldlang.ast.types.HLType;
import nu.henrikvester.haraldlang.core.SourceLocation;
import nu.henrikvester.haraldlang.exceptions.HaraldLangException;
import nu.henrikvester.haraldlang.exceptions.HaraldMachineException;
import nu.henrikvester.haraldlang.vm.values.HLIntValue;
import nu.henrikvester.haraldlang.vm.values.HLValue;

public abstract class IntBinaryOperator implements BinaryOperator {
    @Override
    public HLValue apply(HLValue left, HLValue right) throws HaraldLangException {
        if (left instanceof HLIntValue(int leftInt) && right instanceof HLIntValue(int rightInt)) {
            return apply(leftInt, rightInt);
        }
        throw HaraldMachineException.impossible("left or right value was not of type HLInt in an integer binary expression, which should have been caught in earlier type checking", SourceLocation.NONE);
    }

    protected abstract HLValue apply(int left, int right);

    @Override
    public HLType leftType() {
        return new HLInt();
    }

    @Override
    public HLType rightType() {
        return new HLInt();
    }

    @Override
    public String toString() {
        return symbol();
    }
}
