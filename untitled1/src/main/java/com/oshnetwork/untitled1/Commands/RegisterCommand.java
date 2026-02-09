package com.oshnetwork.untitled1.Commands;

import com.google.gson.Gson;
import com.oshnetwork.untitled1.Untitled1;
import com.oshnetwork.untitled1.models.AuthPacket;
import io.nats.client.Message;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class RegisterCommand implements CommandExecutor {
    private final Untitled1 plugin;
    private final Gson gson = new Gson();

    public RegisterCommand(Untitled1 plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if(!(sender instanceof Player player)) return true;

        if(args.length < 2) {
            player.sendMessage(ChatColor.RED + "Kullanım: /register <şifre> <şifre>");
            return true;
        }

        if(!args[0].equals(args[1])) {
            player.sendMessage(ChatColor.RED + "Hata: Girdiğiniz şifreler birbiriyle eşleşmiyor!");
            return true;
        }

        AuthPacket packet = new AuthPacket(player.getName(), args[0]);
        byte[] data = gson.toJson(packet).getBytes();

        player.sendMessage(ChatColor.YELLOW + "Kaydınız işleniyor, lütfen bekleyin...");
            plugin.getNatsConnection().request("auth.register", data).orTimeout(2, TimeUnit.SECONDS).thenAccept(msg -> {
                String result = new String(msg.getData());
                Bukkit.getScheduler().runTask(plugin, () -> {
                    switch (result) {
                        case "SUCCESS":
                            plugin.setAuthPlayers(player.getUniqueId());
                            player.sendMessage(ChatColor.GREEN + "Başarıyla kayıt oldunuz ve giriş yapıldı!");
                            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1);
                            break;
                        case "ALREADY_EXISTS":
                            player.sendMessage(ChatColor.RED + "Bu kullanıcı adı zaten kayıtlı!");
                            break;
                        default:
                            player.sendMessage(ChatColor.RED + "Bir hata oluştu: " + result);
                            break;
                    }
                });
            });

        return true;
    }
}
