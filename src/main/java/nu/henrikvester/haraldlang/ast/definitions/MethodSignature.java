package nu.henrikvester.haraldlang.ast.definitions;

/**
 * A wrapper around function definitions that provides equals and hashCode on the method signature only, i.e.
 * the name and the parameter types.
 */
//public record MethodSignature(String name, List<HLType> parameterTypes) {
//    public MethodSignature(FunctionDefinition functionDefinition) {
//        this(functionDefinition.name(), );
//    }
//    
//    private static List<HLType> getParameterTypes(FunctionDefinition functionDefinition, Bindings bindings) {
//        return functionDefinition.parameters().stream().map(parameter -> parameter.type());
//    }
//    
//    @Override
//    public boolean equals(Object o) {
//        if (this == o) return true;
//        if (o == null || getClass() != o.getClass()) return false;
//    }
//}
