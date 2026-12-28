package com.vanilasmp;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class VanilaSMP extends JavaPlugin {

    private long startTime;
    private RankManager rankManager;
    private TabPrefixManager tabPrefixManager;
    private LoginManager loginManager;
    private HomeManager homeManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        startTime = System.currentTimeMillis();

        rankManager = new RankManager(this);
        tabPrefixManager = new TabPrefixManager(this);
        loginManager = new LoginManager(this);
        homeManager = new HomeManager(this);

        // Commands lama
        if (getCommand("stats") != null) getCommand("stats").setExecutor(new StatsCommand(this));
        if (getCommand("top") != null) getCommand("top").setExecutor(new TopCommand(this));
        if (getCommand("ranks") != null) getCommand("ranks").setExecutor(new RanksCommand(this));

        // Commands baru
        if (getCommand("register") != null) getCommand("register").setExecutor(new RegisterCommand(this));
        if (getCommand("login") != null) getCommand("login").setExecutor(new LoginCommand(this));
        if (getCommand("sethome") != null) getCommand("sethome").setExecutor(new SetHomeCommand(this));
        if (getCommand("home") != null) getCommand("home").setExecutor(new HomeCommand(this));
        if (getCommand("delhome") != null) getCommand("delhome").setExecutor(new DelHomeCommand(this));
        if (getCommand("listhome") != null) getCommand("listhome").setExecutor(new ListHomeCommand(this));

        // Listener
        getServer().getPluginManager().registerEvents(new PointsListener(this), this);
        getServer().getPluginManager().registerEvents(tabPrefixManager, this);
        getServer().getPluginManager().registerEvents(new LoginListener(this), this);
        getServer().getPluginManager().registerEvents(new AntiPluginCheckListener(this), this);
        getServer().getPluginManager().registerEvents(new HomeGuiListener(this), this);

        // TabTask
        new TabTask(this).runTaskTimer(this, 0L, 20L);

        // Reward playtime + update prefix
        getServer().getScheduler().runTaskTimer(this, () -> {
            tabPrefixManager.updateAll();
            for (Player p : Bukkit.getOnlinePlayers()) {
                int mins = p.getStatistic(org.bukkit.Statistic.PLAY_ONE_MINUTE) / 1200;
                String path = "last_playtime." + p.getUniqueId();
                int last = getConfig().getInt(path, 0);
                int rewardMins = getConfig().getInt("playtime_reward.minutes", 10);
                int rewardPts = getConfig().getInt("playtime_reward.points", 10);
                if (mins / rewardMins > last / rewardMins) {
                    addPoints(p, rewardPts);
                    getConfig().set(path, mins);
                    saveConfig();
                }
            }
        }, 6000L, 6000L);

        // ClearLag otomatis tiap 20 menit
        int intervalMinutes = getConfig().getInt("clearlag.interval_minutes", 20);
        long ticks = intervalMinutes * 60L * 20L;
        ClearLagTask clearLagTask = new ClearLagTask(this);
        clearLagTask.runTaskTimer(this, ticks, ticks);

        // Command /clearlag manual (OP only)
        if (getCommand("clearlag") != null) {
            getCommand("clearlag").setExecutor((sender, command, label, args) -> {
                clearLagTask.clear();
                sender.sendMessage("§a[VanilaSMP] §fClearLag dijalankan!");
                return true;
            });
        }

        getLogger().info("Vanila SMP enabled! Ranks: " + rankManager.getRanks().size());
    }

    public RankManager getRankManager() {
        return rankManager;
    }

    public TabPrefixManager getTabPrefixManager() {
        return tabPrefixManager;
    }

    public LoginManager getLoginManager() {
        return loginManager;
    }

    public HomeManager getHomeManager() {
        return homeManager;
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
