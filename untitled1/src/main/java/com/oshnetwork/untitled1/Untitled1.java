package com.oshnetwork.untitled1;

import com.oshnetwork.untitled1.Commands.RegisterCommand;
import io.nats.client.Connection;
import io.nats.client.Nats;
import io.nats.client.Options;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class Untitled1 extends JavaPlugin implements Listener {
    private Connection connection;
    private final Set<UUID> authPlayer = new HashSet<>();

    @Override
    public void onEnable() {
        // Plugin startup logic
        try {
            Options options = new Options.Builder().server("nats://auth-nats:4222").build();
            connection = Nats.connect(options);
            getLogger().info("NATS Baglantisi Basarili!");
        } catch (Exception e) {
            getLogger().severe("Nats Bağlanmadı" + e.getMessage());
        }

        getServer().getPluginManager().registerEvents(this, this);
        getCommand("register").setExecutor(new RegisterCommand(this));
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if(!authPlayer.contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
    public Connection getNatsConnection() { return connection; }
    public void setAuthPlayers(UUID uuid) { authPlayer.add(uuid); }
}
