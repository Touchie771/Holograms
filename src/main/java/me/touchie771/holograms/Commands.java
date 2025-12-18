package me.touchie771.holograms;

import me.touchie771.minecraftCommands.api.annotations.Command;
import me.touchie771.minecraftCommands.api.annotations.Execute;
import me.touchie771.minecraftCommands.api.annotations.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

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

    @Execute(name = "create")
    @Permission("holograms.create")
    public void createHologram(Player player, String[] args) {
        if (args.length == 0) {
            player.sendMessage(Component.text("Usage: /holograms create <text>", NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }

        String text = String.join(" ", args).trim();
        if (text.isEmpty()) {
            player.sendMessage(Component.text("Usage: /holograms create <text>", NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }

        int id = manager().create(player, text);
        player.sendMessage(Component.text("Hologram created successfully! with id: " + id, NamedTextColor.GREEN));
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
                    "#" + entry.id() + " @ " + l.getWorld().getName() + " " + l.getBlockX() + " " + l.getBlockY() + " " + l.getBlockZ(),
                    NamedTextColor.GRAY
            ));
        }
    }

    @Execute(name = "edit")
    @Permission("holograms.edit")
    public void editHologram(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Component.text("Usage: /holograms edit <id> <text>", NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }

        Integer id = parseId(sender, args[0]);
        if (id == null) {
            return;
        }

        String text = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length)).trim();
        if (text.isEmpty()) {
            sender.sendMessage(Component.text("Usage: /holograms edit <id> <text>", NamedTextColor.RED, TextDecoration.BOLD));
            return;
        }

        if (!manager().edit(id, text)) {
            sender.sendMessage(Component.text("Could not find a hologram with id: " + id, NamedTextColor.RED, TextDecoration.BOLD));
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