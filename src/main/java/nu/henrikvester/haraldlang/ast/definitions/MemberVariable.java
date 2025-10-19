package nu.henrikvester.haraldlang.ast.definitions;

import nu.henrikvester.haraldlang.ast.expressions.Expression;
import nu.henrikvester.haraldlang.ast.expressions.TypeUse;
import nu.henrikvester.haraldlang.core.SourceLocation;

public record MemberVariable(TypeUse type, String name, Expression initializer, SourceLocation location) {
}
