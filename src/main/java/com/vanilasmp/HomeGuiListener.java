package com.vanilasmp;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.Map;

public class HomeGuiListener implements Listener {

    private final VanilaSMP plugin;

    public HomeGuiListener(VanilaSMP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (e.getView().getTitle() == null) return;
        if (!e.getView().getTitle().equals("§8Vanila SMP §7- §fHomes")) return;

        e.setCancelled(true);

        var item = e.getCurrentItem();
        if (item == null || item.getType() == Material.GRAY_STAINED_GLASS_PANE) return;
        if (!item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) return;

        String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());

        Map<String, Location> homes = plugin.getHomeManager().getHomes(p);
        Location loc = homes.get(name);

        if (loc == null) {
            p.sendMessage("§cHome tidak ditemukan!");
            p.closeInventory();
            return;
        }

        p.closeInventory();
        p.teleport(loc);
        p.sendMessage("§a[VanilaSMP] §fTeleported ke home §e" + name);
    }
}
