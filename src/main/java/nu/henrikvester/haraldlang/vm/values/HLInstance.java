package nu.henrikvester.haraldlang.vm.values;

import nu.henrikvester.haraldlang.ast.expressions.ClassNameUse;
import nu.henrikvester.haraldlang.codegen.ir.VarSlot;

import java.util.HashMap;

/**
 * Instance of a class.
 */
public record HLInstance(ClassNameUse className, HashMap<VarSlot, HLValue> fields) implements HLValue {
    public HLInstance(ClassNameUse className) {
        this(className, new HashMap<>());
    }
}
