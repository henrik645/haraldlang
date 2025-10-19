package nu.henrikvester.haraldlang.ast.definitions;

import nu.henrikvester.haraldlang.ast.statements.Declaration;
import nu.henrikvester.haraldlang.core.SourceLocation;
import nu.henrikvester.haraldlang.exceptions.HaraldLangException;

import java.util.List;

public record ClassDefinition(String name, List<Declaration> memberVariables,
                              List<FunctionDefinition> memberMethods, SourceLocation location) implements Definition {
    @Override
    public <R> R accept(DefinitionVisitor<R> visitor) throws HaraldLangException {
        return visitor.visitClassDefinition(this);
    }

    @Override
    public SourceLocation getLocation() {
        return location;
    }
}

