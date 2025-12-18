package me.touchie771.holograms;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public class YamlHologramStorage {

    private final JavaPlugin plugin;
    private final File file;

    public YamlHologramStorage(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "holograms.yml");
    }

    public LoadedData load() {
        if (!file.exists()) {
            return new LoadedData(1, List.of());
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        int nextId = Math.max(1, config.getInt("nextId", 1));

        ConfigurationSection section = config.getConfigurationSection("holograms");
        if (section == null) {
            return new LoadedData(nextId, List.of());
        }

        List<HologramEntry> entries = new ArrayList<>();
        for (String key : section.getKeys(false)) {
            int id;
            try {
                id = Integer.parseInt(key);
            } catch (NumberFormatException ex) {
                continue;
            }

            ConfigurationSection holo = section.getConfigurationSection(key);
            if (holo == null) {
                continue;
            }

            String worldName = holo.getString("world");
            if (worldName == null) {
                continue;
            }

            World world = Bukkit.getWorld(worldName);
            if (world == null) {
                continue;
            }

            double x = holo.getDouble("x");
            double y = holo.getDouble("y");
            double z = holo.getDouble("z");
            float yaw = (float) holo.getDouble("yaw", 0.0);
            float pitch = (float) holo.getDouble("pitch", 0.0);

            String text = holo.getString("text", "");
            Location location = new Location(world, x, y, z, yaw, pitch);
            entries.add(new HologramEntry(id, location, text));
            nextId = Math.max(nextId, id + 1);
        }

        return new LoadedData(nextId, entries);
    }

    public void save(int nextId, List<HologramEntry> entries) {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning("Could not create plugin data folder: " + plugin.getDataFolder());
            return;
        }

        YamlConfiguration config = getYamlConfiguration(nextId, entries);

        try {
            config.save(file);
        } catch (IOException ex) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save holograms.yml", ex);
        }
    }

    private static @NonNull YamlConfiguration getYamlConfiguration(int nextId, List<HologramEntry> entries) {
        YamlConfiguration config = new YamlConfiguration();
        config.set("nextId", nextId);

        for (HologramEntry entry : entries) {
            String path = "holograms." + entry.id();
            Location l = entry.location();
            config.set(path + ".world", l.getWorld().getName());
            config.set(path + ".x", l.getX());
            config.set(path + ".y", l.getY());
            config.set(path + ".z", l.getZ());
            config.set(path + ".yaw", l.getYaw());
            config.set(path + ".pitch", l.getPitch());
            config.set(path + ".text", entry.text());
        }
        return config;
    }

    public record LoadedData(int nextId, List<HologramEntry> entries) {}
}