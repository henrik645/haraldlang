package nu.henrikvester.haraldlang.misc;

import nu.henrikvester.haraldlang.ast.Program;
import nu.henrikvester.haraldlang.ast.definitions.FunctionDefinition;
import nu.henrikvester.haraldlang.exceptions.HaraldLangException;

public class MainMethodFinder {
    public static final String MAIN_METHOD_NAME = "main";

    public static FunctionDefinition findMainFunction(Program program) throws HaraldLangException {
        for (var method : program.functions()) {
            if (method.name().equals(MAIN_METHOD_NAME)) {
                return method;
            }
        }
        throw HaraldLangException.noMainFunction();
    }
}
