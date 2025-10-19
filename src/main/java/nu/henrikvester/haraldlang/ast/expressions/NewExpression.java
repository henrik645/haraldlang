package nu.henrikvester.haraldlang.ast.expressions;

import nu.henrikvester.haraldlang.core.SourceLocation;
import nu.henrikvester.haraldlang.exceptions.HaraldLangException;

import java.util.List;

/**
 * An object instantiation expression.
 */
public record NewExpression(ClassNameUse clazz, List<Expression> constructorArguments,
                            SourceLocation location) implements Expression {
    @Override
    public <R> R accept(ExpressionVisitor<R> visitor) throws HaraldLangException {
        return visitor.visitNewExpression(this);
    }

    @Override
    public SourceLocation getLocation() {
        return location;
    }
}
