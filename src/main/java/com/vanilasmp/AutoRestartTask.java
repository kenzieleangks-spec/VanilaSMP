package com.vanilasmp;

import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

public class AutoRestartTask extends BukkitRunnable {

    private final VanilaSMP plugin;
    private int remainingSeconds;

    public AutoRestartTask(VanilaSMP plugin) {
        this.plugin = plugin;
        int hours = plugin.getConfig().getInt("auto_restart.interval_hours", 4);
        this.remainingSeconds = hours * 3600;
    }

    @Override
    public void run() {
        if (!plugin.getConfig().getBoolean("auto_restart.enabled", true)) return;

        remainingSeconds--;

        var warnList = plugin.getConfig().getIntegerList("auto_restart.warn_seconds");
        if (warnList.contains(remainingSeconds)) {
            String msg = "§c[AutoRestart] §fServer akan restart dalam §e" + remainingSeconds + " detik!";
            Bukkit.broadcastMessage(msg);
        }

        if (remainingSeconds <= 0) {
            Bukkit.broadcastMessage("§c[AutoRestart] §fServer sedang restart sekarang...");
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "restart");
            cancel();
        }
    }
}
