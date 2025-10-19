package nu.henrikvester.haraldlang.ast.expressions;

import nu.henrikvester.haraldlang.ast.types.HLType;
import nu.henrikvester.haraldlang.exceptions.HaraldLangException;
import nu.henrikvester.haraldlang.vm.values.HLValue;

public interface BinaryOperator {
    HLValue apply(HLValue left, HLValue right) throws HaraldLangException; // used in the interpreter

    HLType leftType();

    HLType rightType();

    HLType resultType();

    String symbol();
}

