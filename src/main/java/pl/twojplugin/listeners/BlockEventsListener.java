package pl.twojplugin.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class BlockEventsListener implements Listener {

    private final JavaPlugin plugin;

    public BlockEventsListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
    }
}
