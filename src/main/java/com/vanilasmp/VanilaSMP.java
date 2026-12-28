package com.vanilasmp;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class VanilaSMP extends JavaPlugin {

    private long startTime;
    private RankManager rankManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        startTime = System.currentTimeMillis();
        rankManager = new RankManager(this);

        if (getCommand("stats") != null) {
            getCommand("stats").setExecutor(new StatsCommand(this));
        }

        getServer().getPluginManager().registerEvents(new PointsListener(this), this);

        new TabTask(this).runTaskTimer(this, 0L, 20L);

        getLogger().info("Vanila SMP enabled! Ranks loaded: " + rankManager.getRanks().size());
    }

    public RankManager getRankManager() {
        return rankManager;
    }

    public String getUptime() {
        long sec = (System.currentTimeMillis() - startTime) / 1000;
        long h = sec / 3600;
        long m = (sec % 3600) / 60;
        long s = sec % 60;
        return String.format("%dh %dm %ds", h, m, s);
    }

    public int getPoints(Player p) {
        return getConfig().getInt("points." + p.getUniqueId(), 0);
    }

    public void addPoints(Player p, int amount) {
        getConfig().set("points." + p.getUniqueId(), getPoints(p) + amount);
        saveConfig();
    }
}
