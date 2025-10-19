package nu.henrikvester.haraldlang.vm;

import nu.henrikvester.haraldlang.analysis.Bindings;
import nu.henrikvester.haraldlang.analysis.NameResolver;
import nu.henrikvester.haraldlang.ast.Program;
import nu.henrikvester.haraldlang.exceptions.HaraldLangException;
import nu.henrikvester.haraldlang.misc.MainMethodFinder;

public class HaraldMachine {
    private final Program program;
    private final Environment environment = new Environment();
    private final Interpreter interpreter;
    private final Bindings bindings;

    public HaraldMachine(Program program) throws HaraldLangException {
        this.program = program;
        var nr = new NameResolver();
        this.bindings = nr.resolve(program);
        this.interpreter = new Interpreter(environment, bindings);
    }

    public void run() throws HaraldLangException {
        var mainMethod = MainMethodFinder.findMainFunction(program);
        mainMethod.body().accept(interpreter);
    }
}
