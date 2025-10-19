package nu.henrikvester.haraldlang.ast.types;

/**
 * The type of a variable holding a reference to an instance of a class.
 */
public record HLClassType(String name) implements HLType {
}
