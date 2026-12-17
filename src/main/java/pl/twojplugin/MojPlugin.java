package pl.twojplugin;

import org.bukkit.plugin.java.JavaPlugin;
import pl.twojplugin.commands.EventoweczkiCommand;
import pl.twojplugin.listeners.AdminWandListener;
import pl.twojplugin.listeners.AnarchicSetListener;
import pl.twojplugin.listeners.BlockEventsListener;
import pl.twojplugin.listeners.EntityEventsListener;
import pl.twojplugin.listeners.HandcuffsListener;
import pl.twojplugin.listeners.HarnasListener;
import pl.twojplugin.listeners.InventoryEventsListener;
import pl.twojplugin.listeners.PlayerEventsListener;
import pl.twojplugin.utils.ItemFactory;

public class MojPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ItemFactory.init(this);

        getServer().getPluginManager().registerEvents(new PlayerEventsListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockEventsListener(this), this);
        getServer().getPluginManager().registerEvents(new EntityEventsListener(this), this);
        getServer().getPluginManager().registerEvents(new InventoryEventsListener(this), this);
        getServer().getPluginManager().registerEvents(new HandcuffsListener(this), this);
        getServer().getPluginManager().registerEvents(new AnarchicSetListener(this), this);
        getServer().getPluginManager().registerEvents(new HarnasListener(this), this);
        getServer().getPluginManager().registerEvents(new AdminWandListener(this), this);

        if (getCommand("eventoeczki") != null) {
            getCommand("eventoeczki").setExecutor(new EventoweczkiCommand(this));
        }

        getLogger().info("Plugin zostal wlaczony! Wszystkie ustawienia zaladowane z config.yml.");
    }

    @Override
    public void onDisable() {
        getLogger().info("Plugin zostal wylaczony!");
    }
}
