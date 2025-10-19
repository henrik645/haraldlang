package nu.henrikvester.haraldlang;

import nu.henrikvester.haraldlang.analysis.NameResolver;
import nu.henrikvester.haraldlang.analysis.TypeChecker;
import nu.henrikvester.haraldlang.exceptions.HaraldLangException;
import nu.henrikvester.haraldlang.misc.ColorPrettyPrinter;
import nu.henrikvester.haraldlang.misc.ColorSchemes;
import nu.henrikvester.haraldlang.misc.Linter;
import nu.henrikvester.haraldlang.parser.Parser;
import nu.henrikvester.haraldlang.vm.HaraldMachine;

public class App {
    public static void main(String[] args) {
        var input = """
                fun main() {
                    bar(5);
                    Test test = new Test();
                    # test.foo();
                }
                
                class Test {
                    fun foo() {
                        print 42;
                    }
                }
                
                fun bar(int times) {
                    for (int i = 1; i <= times; i = i + 1;) {
                        print i;
                    }
                }
                """;

        try {
            var program = new Parser(input).parse();
            System.out.println("Pretty printed AST:");
            var prettyPrinter = new ColorPrettyPrinter(4, ColorSchemes.JETBRAINS);
            System.out.println(prettyPrinter.prettyPrint(program));

            var diags = Linter.lint(program);
            for (var diag : diags) {
                System.out.println(diag.colorToString());
                diag.getLocation().pointOut(input, diag.getMessage());
            }
            if (!diags.isEmpty()) {
                System.out.println(diags.size() + " warning" + (diags.size() == 1 ? "" : "s"));
            }
            
            var nameResolver = new NameResolver();
            var bindings = nameResolver.resolve(program);
            var tc = new TypeChecker(bindings);
            tc.typeCheck(program);

            var vm = new HaraldMachine(program);
            vm.run();
        } catch (HaraldLangException e) {
            e.printError(input);
        }
    }
}
