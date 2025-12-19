package me.touchie771.holograms;

import me.touchie771.minecraftCommands.api.annotations.Command;
import me.touchie771.minecraftCommands.api.annotations.Execute;
import me.touchie771.minecraftCommands.api.annotations.Permission;
import me.touchie771.minecraftCommands.api.annotations.TabComplete;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@Command(name = "holograms")
@Permission("holograms.main")
public class Commands {

    private static Integer parseId(CommandSender sender, String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            sender.sendMessage(Component.text("Invalid id: " + raw, NamedTextColor.RED, TextDecoration.BOLD));
            return null;
        }
    }

    private static HologramManager manager() {
        return Holograms.getInstance().getHologramManager();
    }

    @TabComplete
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length == 0) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return filterPrefix(args[0], Arrays.asList("create", "delete", "edit", "list", "move", "tp"));
        }
        return Collections.emptyList();
    }

    @TabComplete(name = "create")
    public List<String> tabCompleteCreate(CommandSender sender, String[] args) {
        if (args.length == 0) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return filterPrefix(args[0], Arrays.asList("text", "block"));
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("block")) {
            return filterPrefix(args[1], getMaterialNames());
        }
        return Collections.emptyList();
    }

    @TabComplete(name = "delete")
    public List<String> tabCompleteDelete(CommandSender sender, String[] args) {
        if (args.length != 1) {
            return Collections.emptyList();
        }
        return filterPrefix(args[0], getIdStrings());
    }

    @TabComplete(name = "move")
    public List<String> tabCompleteMove(CommandSender sender, String[] args) {
        if (args.length != 1) {
            return Collections.emptyList();
        }
        return filterPrefix(args[0], getIdStrings());
    }

    @TabComplete(name = "tp")
    public List<String> tabCompleteTp(CommandSender sender, String[] args) {
        if (args.length != 1) {
            return Collections.emptyList();
        }
        return filterPrefix(args[0], getIdStrings());
    }

    @TabComplete(name = "edit")
    public List<String> tabCompleteEdit(CommandSender sender, String[] args) {
        if (args.length == 0) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return filterPrefix(args[0], getIdStrings());
        }
        if (args.length == 2) {
            Integer id = parseIntOrNull(args[0]);
            if (id == null) {
                return Collections.emptyList();
            }
            HologramType type = manager().getType(id).orElse(null);
            if (type == HologramType.BLOCK || type == HologramType.ITEM) {
                return filterPrefix(args[1], getMaterialNames());
            }
        }
        return Collections.emptyList();
    }

    private static List<String> filterPrefix(String prefix, List<String> values) {
        if (prefix == null || prefix.isEmpty()) {
            return values;
        }
        String p = prefix.toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String v : values) {
            if (v.toLowerCase(Locale.ROOT).startsWith(p)) {
                out.add(v);
            }
        }
        return out;
    }

    private static List<String> getMaterialNames() {
        List<String> out = new ArrayList<>();
        for (Material material : Material.values()) {
            out.add(material.name().toLowerCase(Locale.ROOT));
        }
        return out;
    }

    private static List<String> getIdStrings() {
        List<Integer> ids = manager().getIds();
        List<String> out = new ArrayList<>(ids.size());
        for (Integer id : ids) {
            out.add(String.valueOf(id));
        }
        return out;
    }

    private static Integer parseIntOrNull(String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    @Execute(name = "create")
    @Permission("holograms.create")
    public void createHologram(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(Component.text("Usage: /holograms create <text|block> <value>", NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }

        String type = args[0].toLowerCase();
        if (type.equals("text")) {
            String text = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length)).trim();
            if (text.isEmpty()) {
                player.sendMessage(Component.text("Usage: /holograms create text <text>", NamedTextColor.RED, TextDecoration.BOLD));
                return;
            }

            int id = manager().createText(player, text);
            player.sendMessage(Component.text("Hologram created successfully! with id: " + id, NamedTextColor.GREEN));
            return;
        }

        if (type.equals("block")) {
            String materialName = args[1];
            Material material;
            try {
                material = Material.valueOf(materialName.toUpperCase());
            } catch (IllegalArgumentException ex) {
                player.sendMessage(Component.text("Invalid material: " + materialName, NamedTextColor.RED, TextDecoration.BOLD));
                return;
            }

            int id = manager().createBlock(player, material);
            player.sendMessage(Component.text("Block display created successfully! with id: " + id, NamedTextColor.GREEN));
            return;
        }

        player.sendMessage(Component.text("Usage: /holograms create <text|block> <value>", NamedTextColor.RED, TextDecoration.BOLD));
    }

    @Execute(name = "delete")
    @Permission("holograms.delete")
    public void deleteHologram(CommandSender sender, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(Component.text("Usage: /holograms delete <id>", NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }

        Integer id = parseId(sender, args[0]);
        if (id == null) {
            return;
        }

        if (!manager().delete(id)) {
            sender.sendMessage(Component.text("Could not find a hologram with id: " + id, NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }

        sender.sendMessage(Component.text("Deleted hologram #" + id, NamedTextColor.GREEN));
    }

    @Execute(name = "list")
    @Permission("holograms.list")
    public void listHolograms(CommandSender sender) {
        var entries = manager().list();
        if (entries.isEmpty()) {
            sender.sendMessage(Component.text("No holograms exist.", NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }

        sender.sendMessage(Component.text("Holograms:", NamedTextColor.YELLOW, TextDecoration.BOLD));
        for (HologramEntry entry : entries) {
            Location l = entry.location();
            sender.sendMessage(Component.text(
                    "#" + entry.id() + " (" + entry.type().name().toLowerCase() + ") @ " + l.getWorld().getName() + " " + l.getBlockX() + " " + l.getBlockY() + " " + l.getBlockZ(),
                    NamedTextColor.GRAY
            ));
        }
    }

    @Execute(name = "edit")
    @Permission("holograms.edit")
    public void editHologram(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Component.text("Usage: /holograms edit <id> <value>", NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }

        Integer id = parseId(sender, args[0]);
        if (id == null) {
            return;
        }

        HologramType type = manager().getType(id).orElse(null);
        if (type == null) {
            sender.sendMessage(Component.text("Could not find a hologram with id: " + id, NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }

        if (type == HologramType.TEXT) {
            String text = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length)).trim();
            if (text.isEmpty()) {
                sender.sendMessage(Component.text("Usage: /holograms edit <id> <text>", NamedTextColor.RED, TextDecoration.BOLD));
                return;
            }

            if (!manager().editText(id, text)) {
                sender.sendMessage(Component.text("Could not edit hologram with id: " + id, NamedTextColor.RED, TextDecoration.BOLD));
                return;
            }

            sender.sendMessage(Component.text("Updated hologram #" + id, NamedTextColor.GREEN));
            return;
        }

        String materialName = args[1];
        Material material;
        try {
            material = Material.valueOf(materialName.toUpperCase());
        } catch (IllegalArgumentException ex) {
            sender.sendMessage(Component.text("Invalid material: " + materialName, NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }

        if (!manager().editBlock(id, material)) {
            sender.sendMessage(Component.text("Could not edit hologram with id: " + id, NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }

        sender.sendMessage(Component.text("Updated hologram #" + id, NamedTextColor.GREEN));
    }

    @Execute(name = "move")
    @Permission("holograms.move")
    public void moveHologram(Player player, String[] args) {
        if (args.length < 1) {
            player.sendMessage(Component.text("Usage: /holograms move <id>", NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }

        Integer id = parseId(player, args[0]);
        if (id == null) {
            return;
        }

        if (!manager().moveToPlayer(id, player)) {
            player.sendMessage(Component.text("Could not find a hologram with id: " + id, NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }

        player.sendMessage(Component.text("Moved hologram #" + id + " to your location.", NamedTextColor.GREEN));
    }

    @Execute(name = "tp")
    @Permission("holograms.tp")
    public void teleportToHologram(Player player, String[] args) {
        if (args.length < 1) {
            player.sendMessage(Component.text("Usage: /holograms tp <id>", NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }
        Integer id = parseId(player, args[0]);
        if (id == null) {
            return;
        }

        Location location = manager().getLocation(id).orElse(null);
        if (location == null) {
            player.sendMessage(Component.text("Could not find a hologram with id: " + id, NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }

        player.teleport(location);
        player.sendMessage(Component.text("Teleported to hologram #" + id, NamedTextColor.GREEN));
    }
}