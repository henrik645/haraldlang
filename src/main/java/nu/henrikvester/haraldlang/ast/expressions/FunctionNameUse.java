package nu.henrikvester.haraldlang.ast.expressions;

import nu.henrikvester.haraldlang.core.SourceLocation;

// TODO should all name uses be a single record?
public record FunctionNameUse(String name, SourceLocation location) {
}
