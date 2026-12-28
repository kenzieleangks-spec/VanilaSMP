package com.vanilasmp;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

public class CommandGuardListener implements Listener {

    private final VanilaSMP plugin;

    public CommandGuardListener(VanilaSMP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent e) {
        Player p = e.getPlayer();
        String msg = e.getMessage().trim().toLowerCase();
        String cmd = msg.split(" ")[0];

        // Blokir command plugin check untuk non-OP/admin
        if (!p.isOp() && !p.hasPermission("vanilasmp.admin")) {
            if (cmd.equals("/plugin") || cmd.equals("/pl")
                    || cmd.equals("/plugins") || cmd.equals("/bukkit:pl")
                    || cmd.equals("/bukkit:plugin") || cmd.equals("/bukkit:plugins")
                    || cmd.equals("/paper:plugins") || cmd.equals("/paper:pl")) {
                e.setCancelled(true);
                p.sendMessage("§c[VanilaSMP] §fKamu tidak punya akses melihat daftar plugin!");
                return;
            }
        }

        // Kalau non-OP ngetik /top, pastikan diarahkan ke command kita (kalau bentrok)
        if (cmd.equals("/top")) {
            if (!p.hasPermission("vanilasmp.admin") && false) return; // no-op
        }
    }
}
