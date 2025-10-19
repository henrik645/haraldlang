package nu.henrikvester.haraldlang.vm;

import nu.henrikvester.haraldlang.analysis.Bindings;
import nu.henrikvester.haraldlang.ast.expressions.*;
import nu.henrikvester.haraldlang.ast.lvalue.LValueVisitor;
import nu.henrikvester.haraldlang.ast.statements.*;
import nu.henrikvester.haraldlang.codegen.ir.VarSlot;
import nu.henrikvester.haraldlang.exceptions.HaraldLangException;
import nu.henrikvester.haraldlang.exceptions.HaraldMachineException;
import nu.henrikvester.haraldlang.exceptions.NotImplementedException;
import nu.henrikvester.haraldlang.vm.values.HLBoolValue;
import nu.henrikvester.haraldlang.vm.values.HLInstance;
import nu.henrikvester.haraldlang.vm.values.HLIntValue;
import nu.henrikvester.haraldlang.vm.values.HLValue;

class Interpreter implements StatementVisitor<Void>, ExpressionVisitor<HLValue>, LValueVisitor<HLValue> {
    private final Bindings bindings;
    private final Environment environment;

    public Interpreter(Environment environment, Bindings bindings) {
        this.environment = environment;
        this.bindings = bindings;
    }

    private boolean evaluateBoolean(Expression expr) throws HaraldLangException {
        if (!(expr.accept(this) instanceof HLBoolValue(boolean value))) {
            throw HaraldMachineException.impossible("expression " + expr + " is expected to always be bool according to previous type-checking", expr.getLocation());
        }
        return value;
    }

    @Override
    public Void visitForLoopStatement(ForLoopStatement stmt) throws HaraldLangException {
        stmt.initial().accept(this);
        while (evaluateBoolean(stmt.condition())) {
            stmt.body().accept(this);
            stmt.update().accept(this);
        }
        return null;
    }

    @Override
    public Void visitBlockStatement(BlockStatement block) throws HaraldLangException {
        for (var stmt : block.statements()) {
            stmt.accept(this);
        }
        return null;
    }

    @Override
    public Void visitDeclaration(Declaration declaration) throws HaraldLangException {
        HLValue value;
        if (declaration.expression() != null) {
            value = declaration.expression().accept(this);
        } else {
            value = null;
        }
        var slot = bindings.slot(declaration); // should always be present since NameResolver adds slots for all declarations
        environment.set(slot, value);
        return null;
    }

    boolean isDeclared(Var var) {
        try {
            bindings.slot(var);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    @Override
    public Void visitAssignment(Assignment stmt) throws HaraldLangException {
        // must be previously declared
        if (!(stmt.lvalue() instanceof Var var)) {
            throw new NotImplementedException();
        }
        if (!isDeclared(var)) {
            throw HaraldMachineException.undefinedVariable(stmt.lvalue());
        }
        var slot = bindings.slot(var);
        environment.set(slot, stmt.value().accept(this));
        return null;
    }

    @Override
    public Void visitIfStatement(IfStatement stmt) throws HaraldLangException {
        if (evaluateBoolean(stmt.condition())) {
            stmt.thenBody().accept(this);
        } else if (stmt.elseBody() != null) {
            stmt.elseBody().accept(this);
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
        System.out.println("[OUTPUT] " + stmt.expr().accept(this));
        return null;
    }

    @Override
    public Void visitWhileStatement(WhileStatement stmt) throws HaraldLangException {
        while (evaluateBoolean(stmt.condition())) {
            stmt.body().accept(this);
        }
        return null;
    }

    @Override
    public HLValue visitAddressOfExpression(AddressOfExpression expr) {
        throw new NotImplementedException();
    }

    @Override
    public HLValue visitLiteralExpression(LiteralExpression expr) {
        return new HLIntValue(expr.value());
    }

    @Override
    public HLValue visitBinaryExpression(BinaryExpression expr) throws HaraldLangException {
        return expr.op().apply(expr.left().accept(this), expr.right().accept(this));
    }

    @Override
    public HLValue visitVar(Var var) throws HaraldLangException {
        VarSlot slot;
        try {
            slot = bindings.slot(var);
        } catch (IllegalArgumentException e) {
            throw HaraldMachineException.undefinedVariable(var);
        }

        var ret = environment.get(slot);
        if (ret == null) {
            throw HaraldMachineException.uninitializedVariable(var);
        }
        return ret;
    }

    @Override
    public HLValue visitNewExpression(NewExpression newExpression) {
        // TODO find right constructor, initialize fields
        return new HLInstance(newExpression.clazz());
    }
}