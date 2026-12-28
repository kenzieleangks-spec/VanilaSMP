package com.vanilasmp;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class RanksCommand implements CommandExecutor {

    private final VanilaSMP plugin;

    public RanksCommand(VanilaSMP plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("§cOnly players can open this GUI.");
            return true;
        }

        int points = plugin.getPoints(p);
        var current = plugin.getRankManager().getRank(points);
        List<RankManager.Rank> ranks = plugin.getRankManager().getRanks();

        int size = ((ranks.size() - 1) / 9 + 1) * 9;
        size = Math.min(54, Math.max(27, size));

        Inventory gui = Bukkit.createInventory(null, size, "§8Vanila SMP §7- §fRanks");

        int slot = 0;
        for (var r : ranks) {
            if (slot >= size) break;
            String color = plugin.getConfig().getString("tab.rank_colors." + r.name, "§7");
            boolean isCurrent = r.name.equals(current.name);

            gui.setItem(slot, item(
                    isCurrent ? Material.GOLD_BLOCK : Material.PAPER,
                    color + r.name + (isCurrent ? " §7(You)" : ""),
                    "§7Required points: §f" + r.points,
                    isCurrent ? "§aYour current rank!" : "§7Keep grinding!"
            ));
            slot++;
        }

        p.openInventory(gui);
        return true;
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
