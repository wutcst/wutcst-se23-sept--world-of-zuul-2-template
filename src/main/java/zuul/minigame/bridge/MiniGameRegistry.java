package zuul.minigame.bridge;

import zuul.minigame.api.MiniGameContext;
import zuul.minigame.api.MiniGameModule;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class MiniGameRegistry {

    private final Map<String, MiniGameModule> modules = new HashMap<>();

    public void register(MiniGameModule module) {
        String id = module.getDescriptor().getId();
        if (modules.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate mini game id: " + id);
        }
        modules.put(id, module);
    }

    public void initializeAll(MiniGameContext context) {
        modules.values().forEach(module -> module.initialize(context));
    }

    public MiniGameModule getModule(String id) {
        MiniGameModule module = modules.get(id);
        if (module == null) {
            throw new IllegalArgumentException("Mini game not found: " + id);
        }
        return module;
    }

    public boolean contains(String id) {
        return modules.containsKey(id);
    }

    public Collection<MiniGameModule> getModules() {
        return modules.values();
    }
}
