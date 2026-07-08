package com.fucker.fuckersense.module;

import com.fucker.fuckersense.module.combat.*;
import com.fucker.fuckersense.module.movement.*;
import com.fucker.fuckersense.module.player.*;
import com.fucker.fuckersense.module.render.*;
import com.fucker.fuckersense.module.world.*;
import com.fucker.fuckersense.module.misc.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        // Combat
        addModule(new KillAura());
        addModule(new Velocity());
        addModule(new Criticals());
        addModule(new AutoClicker());
        addModule(new AimAssist());
        addModule(new BowAimbot());
        addModule(new TriggerBot());
        addModule(new AntiKB());

        // Movement
        addModule(new Speed());
        addModule(new Fly());
        addModule(new Sprint());
        addModule(new Step());
        addModule(new LongJump());
        addModule(new HighJump());
        addModule(new Jesus());
        addModule(new NoSlow());
        addModule(new Spider());
        addModule(new Parkour());
        addModule(new Strafe());

        // Player
        addModule(new AutoTool());
        addModule(new AutoArmor());
        addModule(new InventoryManager());
        addModule(new ChestStealer());
        addModule(new FastPlace());
        addModule(new FastBreak());
        addModule(new AutoEat());
        addModule(new AutoFish());
        addModule(new AutoRespawn());
        addModule(new NoFall());
        addModule(new Regen());
        addModule(new Zoot());

        // World
        addModule(new Scaffold());
        addModule(new Tower());
        addModule(new Nuker());
        addModule(new Fucker());
        addModule(new AutoClicker());
        addModule(new ChestAura());
        addModule(new SpeedMine());
        addModule(new AutoTool());
        addModule(new AutoPlace());
        addModule(new BedAura());
        addModule(new EggAura());

        // Render
        addModule(new ESP());
        addModule(new Nametags());
        addModule(new Tracers());
        addModule(new Fullbright());
        addModule(new XRay());
        addModule(new StorageESP());
        addModule(new ItemESP());
        addModule(new ChestESP());
        addModule(new Waypoints());
        addModule(new Freecam());
        addModule(new Chams());
        addModule(new BlockOverlay());
        addModule(new Hitboxes());
        addModule(new NoRender());
        addModule(new ChinaHat());
        addModule(new TargetHUD());
        addModule(new ArrayListModule());
        addModule(new Watermark());
        addModule(new Coords());
        addModule(new ArmorHUD());
        addModule(new PotionHUD());
        addModule(new KeyStrokes());
        addModule(new Radar());

        // Misc
        addModule(new Disabler());
        addModule(new Spammer());
        addModule(new FastUse());
        addModule(new MiddleClick());
        addModule(new AutoReconnect());
        addModule(new NameProtect());
        addModule(new BetterChat());
        addModule(new ServerCrasher());
        addModule(new SkinBlinker());
        addModule(new GhostHand());
        addModule(new Phase());
        addModule(new Blink());
    }

    private void addModule(Module module) {
        modules.add(module);
    }

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getModulesByCategory(Category category) {
        return modules.stream()
                .filter(m -> m.getCategory() == category)
                .collect(Collectors.toList());
    }

    public Module getModuleByName(String name) {
        return modules.stream()
                .filter(m -> m.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    @SuppressWarnings("unchecked")
    public Module getModule(String name) {
        for (Module module : modules) {
            if (module.getName().equalsIgnoreCase(name)) {
                return module;
            }
        }
        return null;
    }

    public <T extends Module> T getModule(Class<T> clazz) {
        return modules.stream()
                .filter(m -> clazz.isAssignableFrom(m.getClass()))
                .map(m -> (T) m)
                .findFirst()
                .orElse(null);
    }

    public void onTick() {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onTick();
            }
        }
    }

    public void onKey(int key) {
        for (Module module : modules) {
            if (module.getKeyBind() == key) {
                module.toggle();
            }
        }
    }
}
