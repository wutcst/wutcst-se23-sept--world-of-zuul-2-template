package zuul.state;

import java.util.HashMap;
import java.util.Collections;
import java.util.Map;

public class WorldState {

    private final Map<String, Boolean> flags = new HashMap<>();
    private final Map<String, Integer> counters = new HashMap<>();

    public boolean getBoolean(String key) {
        return flags.getOrDefault(key, false);
    }

    public void setBoolean(String key, boolean value) {
        flags.put(key, value);
    }

    public int getInt(String key) {
        return counters.getOrDefault(key, 0);
    }

    public void setInt(String key, int value) {
        counters.put(key, value);
    }

    public int incrementInt(String key) {
        int next = getInt(key) + 1;
        setInt(key, next);
        return next;
    }

    public Map<String, Boolean> getFlags() {
        return Collections.unmodifiableMap(flags);
    }

    public Map<String, Integer> getCounters() {
        return Collections.unmodifiableMap(counters);
    }

    public void replaceFlags(Map<String, Boolean> newFlags) {
        flags.clear();
        flags.putAll(newFlags);
    }

    public void replaceCounters(Map<String, Integer> newCounters) {
        counters.clear();
        counters.putAll(newCounters);
    }
}
