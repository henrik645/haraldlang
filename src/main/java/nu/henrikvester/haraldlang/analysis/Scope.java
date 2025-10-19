package nu.henrikvester.haraldlang.analysis;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class Scope<T> {
    private final Deque<Map<String, T>> scopes = new ArrayDeque<>();

    public void enter() {
        scopes.push(new HashMap<>());
    }

    public void exit() {
        scopes.pop();
    }

    private Map<String, T> current() {
        Map<String, T> ret = scopes.peek();
        if (ret == null) {
            throw new IllegalStateException("No current scope");
        }
        return ret;
    }

    public void define(String identifier, T value) {
        current().put(identifier, value);
    }

    public void defineAll(Map<String, T> map) {
        current().putAll(map);
    }

    public T lookup(String identifier) {
        for (var scope : scopes) {
            if (scope.containsKey(identifier)) {
                return scope.get(identifier);
            }
        }
        return null;
    }
}
