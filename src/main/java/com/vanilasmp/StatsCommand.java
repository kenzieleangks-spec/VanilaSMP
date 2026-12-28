package com.vanilasmp;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class StatsCommand implements CommandExecutor {

    private final VanilaSMP plugin;

    public StatsCommand(VanilaSMP plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("§cOnly players can open this GUI.");
            return true;
        }

        int points = plugin.getPoints(p);
        var rank = plugin.getRankManager().getRank(points);
        var next = plugin.getRankManager().getNextRank(points);
        int percent = plugin.getRankManager().getProgressPercent(points);

        Inventory gui = Bukkit.createInventory(null, 27, "§8Vanila SMP §7- §fStats");

        ItemStack glass = glassPane();
        for (int i = 0; i < 27; i++) {
            gui.setItem(i, glass);
        }

        gui.setItem(10, item(Material.GOLD_BLOCK, "§6Rank",
                "§7Rank: §f" + rank.name,
                "§7Rank points: §f" + points + "/" + (next != null ? next.points : points) +
                        " §7(" + percent + "%)"));

        gui.setItem(11, item(Material.REDSTONE, "§cDeaths",
                "§7" + p.getStatistic(Statistic.DEATHS)));

        gui.setItem(12, item(Material.IRON_SWORD, "§cPlayer kills",
                "§7" + p.getStatistic(Statistic.PLAYER_KILLS)));

        gui.setItem(13, item(Material.ZOMBIE_HEAD, "§cMob kills",
                "§7" + p.getStatistic(Statistic.MOB_KILLS)));

        gui.setItem(14, item(Material.FEATHER, "§bJumps",
                "§7" + p.getStatistic(Statistic.JUMP)));

        gui.setItem(15, item(Material.OAK_BOAT, "§bDistance walked",
                "§7" + String.format("%.2f km", p.getStatistic(Statistic.WALK_ONE_CM) / 100000.0)));

        gui.setItem(16, item(Material.CLOCK, "§ePlaytime",
                "§7" + String.format("%.2f h", p.getStatistic(Statistic.PLAY_ONE_MINUTE) / 72000.0)));

        int blocksBroken = plugin.getConfig().getInt("stats." + p.getUniqueId() + ".blocks_broken", 0);
        int blocksPlaced = plugin.getConfig().getInt("stats." + p.getUniqueId() + ".blocks_placed", 0);
        int itemsCrafted = plugin.getConfig().getInt("stats." + p.getUniqueId() + ".items_crafted", 0);

        gui.setItem(19, item(Material.GRASS_BLOCK, "§aBlocks broken",
                "§7" + blocksBroken));

        gui.setItem(20, item(Material.DIRT, "§aBlocks placed",
                "§7" + blocksPlaced));

        gui.setItem(21, item(Material.CRAFTING_TABLE, "§aItems crafted",
                "§7" + itemsCrafted));

        gui.setItem(22, item(Material.DIAMOND_SWORD, "§cDamage dealt",
                "§7" + String.format("%.2f", p.getStatistic(Statistic.DAMAGE_DEALT) / 10.0)));

        gui.setItem(23, item(Material.SHIELD, "§cDamage taken",
                "§7" + String.format("%.2f", p.getStatistic(Statistic.DAMAGE_TAKEN) / 10.0)));

        p.openInventory(gui);
        return true;
    }

    private ItemStack glassPane() {
        ItemStack it = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = it.getItemMeta();
        meta.setDisplayName(" ");
        it.setItemMeta(meta);
        return it;
    }

    private ItemStack item(Material mat, String name, String... lore) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(lore));
        it.setItemMeta(meta);
        return it;
    }
}
