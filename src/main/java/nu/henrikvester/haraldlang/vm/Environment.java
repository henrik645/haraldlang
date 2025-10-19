package nu.henrikvester.haraldlang.vm;

import nu.henrikvester.haraldlang.codegen.ir.VarSlot;

import java.util.HashMap;
import java.util.Map;

public class Environment {
    private final Map<VarSlot, Word> variables = new HashMap<>();

    public Word get(VarSlot slot) {
        return variables.get(slot);
    }

    public void set(VarSlot slot, Word value) {
        variables.put(slot, value);
    }
}
