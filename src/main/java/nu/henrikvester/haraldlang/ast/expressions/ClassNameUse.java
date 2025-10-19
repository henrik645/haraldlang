package nu.henrikvester.haraldlang.ast.expressions;

import nu.henrikvester.haraldlang.core.SourceLocation;

/**
 * Records a reference to a class name.
 *
 * @param name     the name of the class.
 * @param location where the class name reference occurs in the source code.
 */
public record ClassNameUse(String name, SourceLocation location) {
}
