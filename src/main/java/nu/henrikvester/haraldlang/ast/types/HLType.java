package nu.henrikvester.haraldlang.ast.types;

public sealed interface HLType permits HLBool, HLInt, HLUserDefinedType, HLClassType, HLVoid {
    String name();
}
