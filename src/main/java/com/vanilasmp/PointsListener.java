package com.vanilasmp;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;

public class PointsListener implements Listener {

    private final VanilaSMP plugin;

    public PointsListener(VanilaSMP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        plugin.addPoints(e.getPlayer(), 1);
        String path = "stats." + e.getPlayer().getUniqueId() + ".blocks_broken";
        plugin.getConfig().set(path, plugin.getConfig().getInt(path, 0) + 1);
        plugin.saveConfig();
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        plugin.addPoints(e.getPlayer(), 1);
        String path = "stats." + e.getPlayer().getUniqueId() + ".blocks_placed";
        plugin.getConfig().set(path, plugin.getConfig().getInt(path, 0) + 1);
        plugin.saveConfig();
    }

    @EventHandler
    public void onCraft(CraftItemEvent e) {
        if (e.getWhoClicked() instanceof Player p) {
            plugin.addPoints(p, 2);
            String path = "stats." + p.getUniqueId() + ".items_crafted";
            plugin.getConfig().set(path, plugin.getConfig().getInt(path, 0) + 1);
            plugin.saveConfig();
        }
    }

    @EventHandler
    public void onMobKill(EntityDeathEvent e) {
        if (e.getEntity().getKiller() != null) {
            plugin.addPoints(e.getEntity().getKiller(), 5);
        }
    }

    @EventHandler
    public void onPlayerKill(PlayerDeathEvent e) {
        Player killer = e.getEntity().getKiller();
        if (killer != null) {
            plugin.addPoints(killer, 25);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        String path = "last_login." + p.getUniqueId();
        long now = System.currentTimeMillis();
        long last = plugin.getConfig().getLong(path, 0);

        if (now - last >= 86_400_000L) {
            plugin.addPoints(p, 50);
            plugin.getConfig().set(path, now);
            plugin.saveConfig();
        }
    }
}
