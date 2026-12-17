package pl.twojplugin.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class EntityEventsListener implements Listener {

    private final JavaPlugin plugin;

    public EntityEventsListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
    }
}
