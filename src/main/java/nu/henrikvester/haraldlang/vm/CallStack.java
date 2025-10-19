package nu.henrikvester.haraldlang.vm;

import nu.henrikvester.haraldlang.codegen.ir.VarSlot;
import nu.henrikvester.haraldlang.vm.values.HLValue;

import java.util.ArrayDeque;
import java.util.Deque;

public class CallStack {
    // we would store global here
    private final Deque<Environment> frames = new ArrayDeque<>();

    public void newFrame() {
        frames.push(new Environment());
    }

    public void popFrame() {
        frames.pop();
    }

    public HLValue get(VarSlot slot) {
        // we only look in the current frame
        return current().get(slot);
    }

    public void set(VarSlot slot, HLValue value) {
        current().set(slot, value);
    }

    private Environment current() {
        return frames.peek();
    }
}
