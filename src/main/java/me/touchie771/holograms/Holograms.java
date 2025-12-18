package me.touchie771.holograms;

import me.touchie771.minecraftCommands.api.CommandRegister;
import org.bukkit.plugin.java.JavaPlugin;

public final class Holograms extends JavaPlugin {

    private static Holograms instance;
    private HologramManager hologramManager;

    @Override
    public void onEnable() {
        instance = this;

        YamlHologramStorage storage = new YamlHologramStorage(this);
        hologramManager = new HologramManager(storage);
        hologramManager.load();

        new CommandRegister.RegisterBuilder()
                .setPlugin(this)
                .addCommand(Commands.class)
                .build()
                .register();
    }

    @Override
    public void onDisable() {
        if (hologramManager != null) {
            hologramManager.save();
        }
    }

    public static Holograms getInstance() {
        return instance;
    }

    public HologramManager getHologramManager() {
        return hologramManager;
    }
}