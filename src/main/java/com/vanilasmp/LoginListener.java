package com.vanilasmp;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public class LoginListener implements Listener {

    private final VanilaSMP plugin;

    public LoginListener(VanilaSMP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        if (!plugin.getLoginManager().isRegistered(p)) {
            p.sendMessage("§e[VanilaSMP] §fSilakan daftar dulu: §a/register <pass> <pass>");
        } else if (!plugin.getLoginManager().isLoggedIn(p)) {
            p.sendMessage("§e[VanilaSMP] §fSilakan login: §a/login <pass>");
            int timeout = plugin.getConfig().getInt("login.timeout_seconds", 60);
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (p.isOnline() && !plugin.getLoginManager().isLoggedIn(p)) {
                    p.kickPlayer("§cWaktu login habis! Silakan join lagi.");
                }
            }, timeout * 20L);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player p = e.getPlayer();
        if (!plugin.getLoginManager().isLoggedIn(p)) {
            if (e.getFrom().getBlockX() != e.getTo().getBlockX()
                    || e.getFrom().getBlockZ() != e.getTo().getBlockZ()) {
                e.setTo(e.getFrom());
            }
        }
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent e) {
        if (!plugin.getLoginManager().isLoggedIn(e.getPlayer())) {
            e.setCancelled(true);
            e.getPlayer().sendMessage("§cLogin dulu sebelum chat!");
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        if (!plugin.getLoginManager().isLoggedIn(e.getPlayer())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        if (!plugin.getLoginManager().isLoggedIn(e.getPlayer())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (!plugin.getLoginManager().isLoggedIn(e.getPlayer())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player p && !plugin.getLoginManager().isLoggedIn(p)) {
            e.setCancelled(true);
        }
        if (e.getEntity() instanceof Player p && !plugin.getLoginManager().isLoggedIn(p)) {
            e.setCancelled(true);
        }
    }
}
