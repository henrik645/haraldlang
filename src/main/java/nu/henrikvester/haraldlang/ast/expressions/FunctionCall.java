package nu.henrikvester.haraldlang.ast.expressions;

import nu.henrikvester.haraldlang.core.SourceLocation;
import nu.henrikvester.haraldlang.exceptions.HaraldLangException;

import java.util.List;

public record FunctionCall(FunctionNameUse function, List<Expression> arguments,
                           SourceLocation location) implements Expression {
    @Override
    public <R> R accept(ExpressionVisitor<R> visitor) throws HaraldLangException {
        return visitor.visitFunctionCall(this);
    }

    @Override
    public SourceLocation getLocation() {
        return location;
    }
}
