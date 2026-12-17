package pl.twojplugin.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import pl.twojplugin.utils.ItemFactory;

public class EventoweczkiCommand implements CommandExecutor {

    private final JavaPlugin plugin;

    public EventoweczkiCommand(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cTa komenda jest dostepna tylko dla graczy!");
            return true;
        }

        if (!player.hasPermission("mojplugin.admin")) {
            player.sendMessage("§cBrak uprawnien!");
            return true;
        }

        // /eventoeczki reload - przeladowuje config.yml
        if (args.length >= 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            player.sendMessage("§aPrzeladowano plik config.yml!");
            return true;
        }

        // /eventoeczki cmd <numer> - opcjonalna szybka zmiana CustomModelData w rece
        if (args.length >= 2 && args[0].equalsIgnoreCase("cmd")) {
            try {
                int modelData = Integer.parseInt(args[1]);
                ItemStack inHand = player.getInventory().getItemInMainHand();
                if (inHand.getType().isAir()) {
                    player.sendMessage("§cTrzymaj przedmiot w rece!");
                    return true;
                }
                ItemMeta meta = inHand.getItemMeta();
                if (meta != null) {
                    meta.setCustomModelData(modelData);
                    inHand.setItemMeta(meta);
                    player.sendMessage("§aUstawiono CustomModelData na: §e" + modelData);
                }
            } catch (NumberFormatException e) {
                player.sendMessage("§cPodaj poprawna liczbe! Przyklad: /eventoeczki cmd 1001");
            }
            return true;
        }

        player.getInventory().addItem(ItemFactory.createHandcuffs());
        player.getInventory().addItem(ItemFactory.createHarnas());
        player.getInventory().addItem(ItemFactory.createAdminWand());
        player.getInventory().addItem(ItemFactory.createAnarchicSet());
        player.sendMessage("§aOtrzymales wszystkie eventowki skonfigurowane w §econfig.yml§a!");
        return true;
    }
}
