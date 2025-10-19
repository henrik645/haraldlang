package nu.henrikvester.haraldlang.vm;

import nu.henrikvester.haraldlang.analysis.Bindings;
import nu.henrikvester.haraldlang.analysis.NameResolver;
import nu.henrikvester.haraldlang.ast.Program;
import nu.henrikvester.haraldlang.exceptions.HaraldLangException;
import nu.henrikvester.haraldlang.misc.MainMethodFinder;

import java.util.List;

public class HaraldMachine {
    private final Program program;
    private final Interpreter interpreter;

    public HaraldMachine(Program program) throws HaraldLangException {
        this.program = program;
        var nr = new NameResolver();
        Bindings bindings = nr.resolve(program);
        this.interpreter = new Interpreter(bindings);
    }

    public void run() throws HaraldLangException {
        var mainMethod = MainMethodFinder.findMainFunction(program);
        interpreter.visitFunctionCall(mainMethod, List.of());
    }
}
