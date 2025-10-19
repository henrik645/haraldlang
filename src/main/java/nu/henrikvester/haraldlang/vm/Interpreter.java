package nu.henrikvester.haraldlang.vm;

import nu.henrikvester.haraldlang.analysis.Bindings;
import nu.henrikvester.haraldlang.ast.expressions.*;
import nu.henrikvester.haraldlang.ast.lvalue.LValueVisitor;
import nu.henrikvester.haraldlang.ast.statements.*;
import nu.henrikvester.haraldlang.codegen.ir.VarSlot;
import nu.henrikvester.haraldlang.exceptions.HaraldLangException;
import nu.henrikvester.haraldlang.exceptions.HaraldMachineException;
import nu.henrikvester.haraldlang.exceptions.NotImplementedException;

class Interpreter implements StatementVisitor<Void>, ExpressionVisitor<Word>, LValueVisitor<Word> {
    private final Bindings bindings;
    private final Environment environment;

    public Interpreter(Environment environment, Bindings bindings) {
        this.environment = environment;
        this.bindings = bindings;
    }

    @Override
    public Void visitForLoopStatement(ForLoopStatement stmt) throws HaraldLangException {
        stmt.initial().accept(this);
        while (stmt.condition().accept(this).isTruthy()) {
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
        Word value;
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
        if (stmt.condition().accept(this).isTruthy()) {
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
        while (stmt.condition().accept(this).isTruthy()) {
            stmt.body().accept(this);
        }
        return null;
    }

    @Override
    public Word visitAddressOfExpression(AddressOfExpression expr) {
        throw new NotImplementedException();
    }

    @Override
    public Word visitLiteralExpression(LiteralExpression expr) {
        return new Word(expr.value());
    }

    @Override
    public Word visitBinaryExpression(BinaryExpression expr) throws HaraldLangException {
        return expr.op().apply(expr.left().accept(this), expr.right().accept(this));
    }

    @Override
    public Word visitVar(Var var) throws HaraldLangException {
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
    public Word visitNewExpression(NewExpression newExpression) throws HaraldLangException {
        // TODO
        throw new NotImplementedException();
    }
}