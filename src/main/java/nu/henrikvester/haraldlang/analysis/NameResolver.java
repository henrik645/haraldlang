package nu.henrikvester.haraldlang.analysis;

import nu.henrikvester.haraldlang.ast.Program;
import nu.henrikvester.haraldlang.ast.definitions.ClassDefinition;
import nu.henrikvester.haraldlang.ast.definitions.DefinitionVisitor;
import nu.henrikvester.haraldlang.ast.definitions.FunctionDefinition;
import nu.henrikvester.haraldlang.ast.expressions.*;
import nu.henrikvester.haraldlang.ast.lvalue.LValueVisitor;
import nu.henrikvester.haraldlang.ast.statements.*;
import nu.henrikvester.haraldlang.ast.types.HLClassType;
import nu.henrikvester.haraldlang.ast.types.HLType;
import nu.henrikvester.haraldlang.codegen.ir.VarSlot;
import nu.henrikvester.haraldlang.exceptions.CompilerException;
import nu.henrikvester.haraldlang.exceptions.HaraldLangException;
import nu.henrikvester.haraldlang.exceptions.NotImplementedException;

import java.util.*;

public class NameResolver implements ExpressionVisitor<Void>, StatementVisitor<Void>, LValueVisitor<Void>, DefinitionVisitor<Void> {
    private final Scopes scopes = new Scopes();
    
    private final IdentityHashMap<Var, VarSlot> use2slot = new IdentityHashMap<>();
    private final IdentityHashMap<Declaration, VarSlot> decl2slot = new IdentityHashMap<>();

    private final IdentityHashMap<ClassNameUse, ClassDefinition> classUse2classDefinition = new IdentityHashMap<>();
    private final IdentityHashMap<ClassNameUse, HLType> classUse2type = new IdentityHashMap<>();

    private final IdentityHashMap<FunctionNameUse, FunctionDefinition> functionUse2functionDefinition = new IdentityHashMap<>();

    // Maps from a function definition to a list of var slots for the function's parameters and variables declared in the function body
    private final Map<FunctionDefinition, List<VarSlot>> function2locals = new HashMap<>();

    private int nextId = 0;

    Bindings getBindings() {
        return new Bindings(use2slot, decl2slot, classUse2classDefinition, classUse2type, function2locals, functionUse2functionDefinition);
    }

    public Bindings resolve(Program program) throws HaraldLangException {
        scopes.enter();
        scopes.defineBaseTypes();

        // First, define all the classes and functions.

        for (var classDef : program.classes()) {
            scopes.define(classDef.name(), classDef);
            scopes.define(classDef.name(), new HLClassType(classDef.name()));
        }

        for (var function : program.functions()) {
            scopes.define(function.name(), function);
        }

        // Then, we resolve their bodies.

        for (var classDef : program.classes()) {
            classDef.accept(this);
        }

        for (var function : program.functions()) {
            function.accept(this);
        }

        scopes.exit();

        return getBindings();
    }

    @Override
    public Void visitAddressOfExpression(AddressOfExpression expr) {
        throw new NotImplementedException();
    }

    @Override
    public Void visitLiteralExpression(LiteralExpression expr) {
        // do nothing
        return null;
    }

    @Override
    public Void visitBinaryExpression(BinaryExpression expr) throws HaraldLangException {
        expr.left().accept(this);
        expr.right().accept(this);
        return null;
    }

    @Override
    public Void visitVar(Var expr) throws CompilerException {
        // get the slot for this identifier **at the current scope**
        VarSlot slot = scopes.lookupVariable(expr.identifier());
        if (slot == null) throw CompilerException.undeclaredVariable(expr);
        // store the mapping from this **exact expression** to the slot
        use2slot.put(expr, slot);
        return null;
    }

    @Override
    public Void visitNewExpression(NewExpression newExpression) throws CompilerException {
        var use = newExpression.clazz();
        var classDef = scopes.lookupClass(use.name());
        if (classDef == null) throw CompilerException.undeclaredClass(use);
        classUse2classDefinition.put(use, classDef);
        var classType = scopes.lookupType(use.name());
        classUse2type.put(use, classType);
        return null;
    }

    @Override
    public Void visitFunctionCall(FunctionCall functionCall) throws HaraldLangException {
        var functionDefinition = scopes.lookupFunction(functionCall.function().name());
        functionUse2functionDefinition.put(functionCall.function(), functionDefinition);
        for (var arg : functionCall.arguments()) {
            arg.accept(this);
        }
        return null;
    }

    @Override
    public Void visitForLoopStatement(ForLoopStatement stmt) throws HaraldLangException {
        scopes.enter();
        stmt.initial().accept(this);
        stmt.condition().accept(this);
        stmt.body().accept(this);
        stmt.update().accept(this); // make sure update comes after so we don't get away with declaring variables in the update
        scopes.exit();
        return null;
    }

    @Override
    public Void visitBlockStatement(BlockStatement stmt) throws HaraldLangException {
        scopes.enter();
        for (var s : stmt.statements()) {
            s.accept(this);
        }
        scopes.exit();
        return null;
    }

    private void newVarSlot(Declaration declaration) throws CompilerException {
        var type = scopes.lookupType(declaration.type().typeName());
        if (type == null) {
            throw CompilerException.unknownType(declaration.type());
        }
        // create a new var slot to represent this variable
        var slot = new VarSlot(nextId++, declaration.identifier(), type);
        // add it to the current scope so we can find it **in the current scope**
        scopes.define(declaration.identifier(), slot);
        // add the mapping from this **exact declaration** to the slot so we can find it all the time
        decl2slot.put(declaration, slot);
    }

    @Override
    public Void visitDeclaration(Declaration declaration) throws HaraldLangException {
        var initializer = declaration.expression();
        if (initializer != null) {
            initializer.accept(this);
        }
        newVarSlot(declaration); // in the initializer, the variable is not in scope yet

        return null;
    }

    @Override
    public Void visitAssignment(Assignment stmt) throws HaraldLangException {
        // no name resolution here, but we need to visit the value expression
        stmt.lvalue().accept(this);
        stmt.value().accept(this);
        return null;
    }

    @Override
    public Void visitIfStatement(IfStatement stmt) throws HaraldLangException {
        stmt.condition().accept(this);
        scopes.enter();
        stmt.thenBody().accept(this);
        scopes.exit();
        if (stmt.elseBody() != null) {
            scopes.enter();
            stmt.elseBody().accept(this);
            scopes.exit();
        }
        return null;
    }

    @Override
    public Void visitLiftedExpressionStatement(LiftedExpressionStatement stmt) throws HaraldLangException {
        stmt.expression().accept(this);
        return null;
    }

    @Override
    public Void visitPrintStatement(PrintStatement stmt) throws HaraldLangException {
        stmt.expr().accept(this);
        return null;
    }

    @Override
    public Void visitWhileStatement(WhileStatement stmt) throws HaraldLangException {
        stmt.condition().accept(this);
        scopes.enter();
        stmt.body().accept(this);
        scopes.exit();
        return null;
    }

    @Override
    public Void visitFunctionDefinition(FunctionDefinition functionDefinition) throws HaraldLangException {
        scopes.enter();
        for (var param : functionDefinition.parameters()) {
            param.accept(this);
        }
        functionDefinition.body().accept(this);

        // TODO what is locals supposed to be? how do we get it? decl2slot is too broad now that we have multiple function definitions in one name resolver pass
//        var locals = scopes.getVariables();

//        var locals = new LinkedHashSet<>(decl2slot.values());
        var locals = new LinkedHashSet<VarSlot>();
        function2locals.put(functionDefinition, List.copyOf(locals));

        scopes.exit();

        return null;
    }

    @Override
    public Void visitClassDefinition(ClassDefinition classDefinition) throws HaraldLangException {
        scopes.enter();

        for (var memberVariable : classDefinition.memberVariables()) {
            memberVariable.accept(this);
        }

        for (var memberMethod : classDefinition.memberMethods()) {
            memberMethod.accept(this);
        }

        scopes.exit();

        return null;
    }
}
