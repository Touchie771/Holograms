package me.touchie771.holograms;

import org.bukkit.Location;

public record HologramEntry(int id, HologramType type, Location location, String data) {}