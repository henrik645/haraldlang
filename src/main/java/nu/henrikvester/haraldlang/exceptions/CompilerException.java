package nu.henrikvester.haraldlang.exceptions;

import nu.henrikvester.haraldlang.ast.expressions.*;
import nu.henrikvester.haraldlang.ast.types.HLType;
import nu.henrikvester.haraldlang.core.SourceLocation;

public class CompilerException extends HaraldLangException {
    private CompilerException(String message, SourceLocation location) {
        super(message, location);
    }

    public static CompilerException undeclaredVariable(Var var) {
        return new CompilerException("Variable `" + var.identifier() + "` is not declared", var.location());
    }

    public static CompilerException unknownType(TypeUse use) {
        return new CompilerException("Unknown type `" + use.typeName() + "`", use.location());
    }

    public static CompilerException typeMismatch(HLType expected, HLType actual, Expression offender) {
        return new CompilerException("Expected expression to have type " + expected.name() + ", but got " + actual.name(), offender.getLocation());
    }

    public static CompilerException argumentMismatch(int expected, FunctionCall offender) {
        var argumentWord = expected == 1 ? "argument" : "arguments";
        return new CompilerException("Function `" + offender.function().name() + "` expects " + expected + " " + argumentWord + ", but here it is called with " + offender.arguments().size(), offender.getLocation());
    }

    public static CompilerException undeclaredClass(ClassNameUse use) {
        return new CompilerException("There is no class named `" + use.name() + "` in the current scope", use.location());
    }

    public static CompilerException undeclaredFunction(FunctionNameUse function) {
        return new CompilerException("There is no function named `" + function.name() + "` in the current scope", function.location());
    }
}
