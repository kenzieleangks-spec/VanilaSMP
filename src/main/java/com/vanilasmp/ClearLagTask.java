package com.vanilasmp;

import org.bukkit.Bukkit;
import org.bukkit.entity.Item;
import org.bukkit.scheduler.BukkitRunnable;

public class ClearLagTask extends BukkitRunnable {

    private final VanilaSMP plugin;

    public ClearLagTask(VanilaSMP plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        clear();
    }

    public void clear() {
        int count = 0;
        for (var world : Bukkit.getWorlds()) {
            for (var entity : world.getEntities()) {
                if (entity instanceof Item) {
                    entity.remove();
                    count++;
                }
            }
        }
        String msg = plugin.getConfig().getString("clearlag.message",
                "§e[ClearLag] §fSemua item di ground telah dibersihkan!");
        Bukkit.broadcastMessage(msg + (count > 0 ? " §7(" + count + " items)" : ""));
    }
}
