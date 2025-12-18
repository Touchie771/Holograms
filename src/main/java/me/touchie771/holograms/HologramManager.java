package me.touchie771.holograms;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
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
            TextDisplay display = spawn(entry.location(), entry.text());
            if (display != null) {
                holograms.put(entry.id(), new ManagedHologram(display, entry.text()));
            }
        }
    }

    public void save() {
        storage.save(nextId, snapshot());
    }

    public int create(Player player, String text) {
        Location spawnLocation = player.getLocation().clone().add(0.0, 0.8, 0.0);
        TextDisplay hologram = spawn(spawnLocation, text);
        int id = nextId++;
        holograms.put(id, new ManagedHologram(hologram, text));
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

    public boolean edit(int id, String text) {
        ManagedHologram hologram = getValid(id).orElse(null);
        if (hologram == null) {
            return false;
        }
        hologram.display.text(MINI_MESSAGE.deserialize(text));
        hologram.text = text;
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
            result.add(new HologramEntry(id, hologram.display.getLocation(), hologram.text));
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
            entries.add(new HologramEntry(id, hologram.display.getLocation(), hologram.text));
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
        private final TextDisplay display;
        private String text;

        private ManagedHologram(TextDisplay display, String text) {
            this.display = display;
            this.text = text;
        }
    }

    private TextDisplay spawn(Location location, String text) {
        if (location.getWorld() == null) {
            return null;
        }

        TextDisplay hologram = (TextDisplay) location.getWorld().spawnEntity(location, EntityType.TEXT_DISPLAY);
        hologram.text(MINI_MESSAGE.deserialize(text));
        hologram.setBillboard(org.bukkit.entity.Display.Billboard.CENTER);
        hologram.setAlignment(TextDisplay.TextAlignment.CENTER);
        hologram.setLineWidth(200);
        hologram.setTextOpacity((byte) 255);
        hologram.setDefaultBackground(false);
        hologram.setShadowed(false);
        hologram.setSeeThrough(false);
        hologram.setViewRange(0.6f);

        hologram.setGravity(false);
        hologram.setInvulnerable(true);
        hologram.setPersistent(true);
        return hologram;
    }
}