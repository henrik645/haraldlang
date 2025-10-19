package nu.henrikvester.haraldlang.analysis;

import nu.henrikvester.haraldlang.ast.definitions.ClassDefinition;
import nu.henrikvester.haraldlang.ast.definitions.FunctionDefinition;
import nu.henrikvester.haraldlang.ast.types.BaseTypes;
import nu.henrikvester.haraldlang.ast.types.HLType;
import nu.henrikvester.haraldlang.codegen.ir.VarSlot;

import java.util.Deque;
import java.util.Map;

public class Scopes {
    private final Scope<VarSlot> variables = new Scope<>();
    private final Scope<FunctionDefinition> functions = new Scope<>();
    private final Scope<HLType> types = new Scope<>();
    private final Scope<ClassDefinition> classes = new Scope<>();

    public void enter() {
        variables.enter();
        functions.enter();
        types.enter();
        classes.enter();
    }

    public void exit() {
        variables.exit();
        functions.exit();
        types.exit();
        classes.exit();
    }

    <T> Map<String, T> current(Deque<Map<String, T>> stack) {
        var ret = stack.peek();
        if (ret == null) {
            throw new IllegalStateException("No current scope");
        }
        return ret;
    }

    public void define(String identifier, VarSlot slot) {
        variables.define(identifier, slot);
    }

    public VarSlot lookupVariable(String identifier) {
        return variables.lookup(identifier);
    }

    public void define(String identifier, FunctionDefinition function) {
        functions.define(identifier, function);
    }

    public FunctionDefinition lookupFunction(String identifier) {
        return functions.lookup(identifier);
    }

    public void define(String identifier, HLType type) {
        types.define(identifier, type);
    }

    public HLType lookupType(String identifier) {
        return types.lookup(identifier);
    }

    public void define(String identifier, ClassDefinition classDefinition) {
        classes.define(identifier, classDefinition);
    }

    public ClassDefinition lookupClass(String identifier) {
        return classes.lookup(identifier);
    }

    public void defineBaseTypes() {
        types.defineAll(BaseTypes.getBaseTypes());
    }
}
