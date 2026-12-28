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

import java.util.*;

public class TopCommand implements CommandExecutor {

    private final VanilaSMP plugin;

    public TopCommand(VanilaSMP plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("§cOnly players can open this GUI.");
            return true;
        }

        Inventory gui = Bukkit.createInventory(null, 27, "§8Vanila SMP §7- §fTop 10");
        ItemStack glass = glassPane();
        for (int i = 0; i < 27; i++) gui.setItem(i, glass);

        var section = plugin.getConfig().getConfigurationSection("points");
        Map<String, Integer> sorted = new HashMap<>();
        if (section != null) {
            for (String key : section.getKeys(false)) sorted.put(key, section.getInt(key));
        }

        List<Map.Entry<String, Integer>> list = new ArrayList<>(sorted.entrySet());
        list.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        int slot = 10;
        int rankNum = 1;
        for (var entry : list) {
            if (rankNum > 10 || slot > 16) break;
            String uuid = entry.getKey();
            int pts = entry.getValue();
            String name = Bukkit.getOfflinePlayer(UUID.fromString(uuid)).getName();
            if (name == null) name = "Unknown";
            var rank = plugin.getRankManager().getRank(pts);

            gui.setItem(slot, item(Material.PLAYER_HEAD,
                    "§6#" + rankNum + " §f" + name,
                    "§7Rank: §e" + rank.name,
                    "§7Points: §f" + pts));
            slot++;
            rankNum++;
        }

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
