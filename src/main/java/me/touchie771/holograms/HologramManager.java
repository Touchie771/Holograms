package me.touchie771.holograms;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.TextDisplay;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class HologramManager {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private final YamlHologramStorage storage;

    private final Map<Integer, ManagedHologram> holograms = new HashMap<>();
    private int nextId = 1;

    public HologramManager(YamlHologramStorage storage) {
        this.storage = storage;
    }

    public void load() {
        YamlHologramStorage.LoadedData loaded = storage.load();
        nextId = loaded.nextId();

        for (HologramEntry entry : loaded.entries()) {
            Display display = spawn(entry.type(), entry.location(), entry.data());
            if (display != null) {
                holograms.put(entry.id(), new ManagedHologram(entry.type(), display, entry.data()));
            }
        }
    }

    public void save() {
        storage.save(nextId, snapshot());
    }

    public int createText(Player player, String text) {
        Location spawnLocation = player.getLocation().clone().add(0.0, 0.8, 0.0);
        Display hologram = spawn(HologramType.TEXT, spawnLocation, text);
        int id = nextId++;
        holograms.put(id, new ManagedHologram(HologramType.TEXT, hologram, text));
        return id;
    }

    public int createBlock(Player player, Material material) {
        Location spawnLocation = player.getLocation().clone().add(0.0, 0.8, 0.0);
        HologramType type = material.isBlock() ? HologramType.BLOCK : HologramType.ITEM;
        Display hologram = spawn(type, spawnLocation, material.name());
        int id = nextId++;
        holograms.put(id, new ManagedHologram(type, hologram, material.name()));
        return id;
    }

    public boolean delete(int id) {
        ManagedHologram hologram = holograms.remove(id);
        if (hologram == null) {
            return false;
        }
        if (hologram.display.isValid()) {
            hologram.display.remove();
        }
        return true;
    }

    public boolean editText(int id, String text) {
        ManagedHologram hologram = getValid(id).orElse(null);
        if (hologram == null) {
            return false;
        }

        if (hologram.type != HologramType.TEXT) {
            return false;
        }

        ((TextDisplay) hologram.display).text(MINI_MESSAGE.deserialize(text));
        hologram.data = text;
        return true;
    }

    public boolean editBlock(int id, Material material) {
        ManagedHologram hologram = getValid(id).orElse(null);
        if (hologram == null) {
            return false;
        }

        if (hologram.type != HologramType.BLOCK && hologram.type != HologramType.ITEM) {
            return false;
        }

        HologramType newType = material.isBlock() ? HologramType.BLOCK : HologramType.ITEM;

        if (hologram.type == newType) {
            if (newType == HologramType.BLOCK) {
                BlockData data = material.createBlockData();
                ((BlockDisplay) hologram.display).setBlock(data);
            } else {
                ((ItemDisplay) hologram.display).setItemStack(new ItemStack(material));
            }
            hologram.data = material.name();
            return true;
        }

        Location location = hologram.display.getLocation();
        if (hologram.display.isValid()) {
            hologram.display.remove();
        }
        Display newDisplay = spawn(newType, location, material.name());
        if (newDisplay == null) {
            return false;
        }
        hologram.type = newType;
        hologram.display = newDisplay;
        hologram.data = material.name();
        return true;
    }

    public boolean moveToPlayer(int id, Player player) {
        ManagedHologram hologram = getValid(id).orElse(null);
        if (hologram == null) {
            return false;
        }
        Location newLocation = player.getLocation().clone().add(0.0, 0.8, 0.0);
        hologram.display.teleport(newLocation);
        return true;
    }

    public Optional<Location> getLocation(int id) {
        return getValid(id).map(h -> h.display.getLocation());
    }

    public Optional<HologramType> getType(int id) {
        return getValid(id).map(h -> h.type);
    }

    public List<Integer> getIds() {
        return new ArrayList<>(new TreeMap<>(holograms).keySet());
    }

    public List<HologramEntry> list() {
        Map<Integer, ManagedHologram> sorted = new TreeMap<>(holograms);
        List<HologramEntry> result = new ArrayList<>(sorted.size());
        for (Map.Entry<Integer, ManagedHologram> entry : sorted.entrySet()) {
            int id = entry.getKey();
            ManagedHologram hologram = entry.getValue();
            if (hologram == null || !hologram.display.isValid()) {
                holograms.remove(id);
                continue;
            }
            result.add(new HologramEntry(id, hologram.type, hologram.display.getLocation(), hologram.data));
        }
        return result;
    }

    private List<HologramEntry> snapshot() {
        List<HologramEntry> entries = new ArrayList<>();
        for (Map.Entry<Integer, ManagedHologram> entry : new TreeMap<>(holograms).entrySet()) {
            int id = entry.getKey();
            ManagedHologram hologram = entry.getValue();
            if (hologram == null || !hologram.display.isValid()) {
                continue;
            }
            entries.add(new HologramEntry(id, hologram.type, hologram.display.getLocation(), hologram.data));
        }
        return entries;
    }

    private Optional<ManagedHologram> getValid(int id) {
        ManagedHologram hologram = holograms.get(id);
        if (hologram == null) {
            return Optional.empty();
        }
        if (!hologram.display.isValid()) {
            holograms.remove(id);
            return Optional.empty();
        }
        return Optional.of(hologram);
    }

    private static final class ManagedHologram {
        private HologramType type;
        private Display display;
        private String data;

        private ManagedHologram(HologramType type, Display display, String data) {
            this.type = type;
            this.display = display;
            this.data = data;
        }
    }

    private Display spawn(HologramType type, Location location, String data) {
        if (location.getWorld() == null) {
            return null;
        }

        if (type == HologramType.BLOCK || type == HologramType.ITEM) {
            Material material;
            try {
                material = Material.valueOf(data.toUpperCase());
            } catch (IllegalArgumentException ex) {
                material = Material.STONE;
            }

            if (type == HologramType.BLOCK) {
                if (!material.isBlock()) {
                    material = Material.STONE;
                }

                BlockDisplay display = (BlockDisplay) location.getWorld().spawnEntity(location, EntityType.BLOCK_DISPLAY);
                display.setBlock(material.createBlockData());
                configureDisplay(display);
                return display;
            }

            ItemDisplay display = (ItemDisplay) location.getWorld().spawnEntity(location, EntityType.ITEM_DISPLAY);
            display.setItemStack(new ItemStack(material));
            configureDisplay(display);
            return display;
        }

        TextDisplay display = (TextDisplay) location.getWorld().spawnEntity(location, EntityType.TEXT_DISPLAY);
        display.text(MINI_MESSAGE.deserialize(data));
        display.setAlignment(TextDisplay.TextAlignment.CENTER);
        display.setLineWidth(200);
        display.setTextOpacity((byte) 255);
        display.setDefaultBackground(false);
        display.setShadowed(false);
        display.setSeeThrough(false);
        configureDisplay(display);
        return display;
    }

    private static void configureDisplay(Display display) {
        display.setBillboard(org.bukkit.entity.Display.Billboard.CENTER);
        display.setViewRange(0.6f);
        display.setGravity(false);
        display.setInvulnerable(true);
        display.setPersistent(true);
    }
}