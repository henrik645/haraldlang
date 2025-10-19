package nu.henrikvester.haraldlang.vm;

import nu.henrikvester.haraldlang.codegen.ir.VarSlot;
import nu.henrikvester.haraldlang.vm.values.HLValue;

import java.util.HashMap;
import java.util.Map;

public class Environment {
    // TODO does the environment need to be scoped to each stack frame?
    // Each var slot refers to a single declared variable,
    // but if several function calls are nested,
    // we would need to keep track of each var slot's value separately (according to which frame it belongs to).
    private final Map<VarSlot, HLValue> variables = new HashMap<>();

    public HLValue get(VarSlot slot) {
        return variables.get(slot);
    }

    public void set(VarSlot slot, HLValue value) {
        variables.put(slot, value);
    }
}
