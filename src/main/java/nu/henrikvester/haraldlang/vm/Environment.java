package nu.henrikvester.haraldlang.vm;

import nu.henrikvester.haraldlang.codegen.ir.VarSlot;
import nu.henrikvester.haraldlang.vm.values.HLValue;

import java.util.HashMap;
import java.util.Map;

public class Environment {
    private final Map<VarSlot, HLValue> variables = new HashMap<>();

    public HLValue get(VarSlot slot) {
        return variables.get(slot);
    }

    public void set(VarSlot slot, HLValue value) {
        variables.put(slot, value);
    }
}
