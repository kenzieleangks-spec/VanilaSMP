package com.vanilasmp;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class LoginCommand implements CommandExecutor {

    private final VanilaSMP plugin;

    public LoginCommand(VanilaSMP plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("§cOnly players can login.");
            return true;
        }

        if (!plugin.getLoginManager().isRegistered(p)) {
            p.sendMessage("§cKamu belum terdaftar! Gunakan /register <pass> <pass>");
            return true;
        }

        if (plugin.getLoginManager().isLoggedIn(p)) {
            p.sendMessage("§aKamu sudah login!");
            return true;
        }

        if (args.length < 1) {
            p.sendMessage("§eUsage: /login <password>");
            return true;
        }

        if (plugin.getLoginManager().login(p, args[0])) {
            p.sendMessage("§a[VanilaSMP] §fLogin berhasil! Selamat bermain.");
        } else {
            p.sendMessage("§cPassword salah!");
        }
        return true;
    }
}
