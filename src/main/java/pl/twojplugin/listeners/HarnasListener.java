package pl.twojplugin.listeners;

import java.util.List;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import pl.twojplugin.utils.ItemFactory;

public class HarnasListener implements Listener {

    private final JavaPlugin plugin;

    public HarnasListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    private void applyCombatEffects(Player player) {
        int seconds = plugin.getConfig().getInt("przedmioty.harnas.czas-efektow-sekundy", 180);
        int durationTicks = seconds * 20;

        List<String> effectsList = plugin.getConfig().getStringList("przedmioty.harnas.efekty");
        for (String entry : effectsList) {
            String[] parts = entry.split(":");
            if (parts.length == 2) {
                PotionEffectType type = Registry.EFFECT.get(NamespacedKey.minecraft(parts[0].toLowerCase().trim()));
                if (type == null) {
                    type = PotionEffectType.getByName(parts[0].toUpperCase().trim());
                }
                if (type != null) {
                    try {
                        int level = Integer.parseInt(parts[1].trim());
                        int amplifier = Math.max(0, level - 1);
                        player.addPotionEffect(new PotionEffect(type, durationTicks, amplifier));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }

        player.sendMessage("§6§lHARNAŚ! §aOtrzymałeś efekty bojowe z configu!");
        player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_DRINK, 1.0f, 1.0f);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.2f);
    }

    @EventHandler
    public void onConsumeHarnas(PlayerItemConsumeEvent event) {
        ItemStack item = event.getItem();
        if (!ItemFactory.isHarnas(item)) return;
        applyCombatEffects(event.getPlayer());
    }

    @EventHandler
    public void onQuickDrinkHarnas(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (!ItemFactory.isHarnas(item)) return;

        event.setCancelled(true);
        item.setAmount(item.getAmount() - 1);
        applyCombatEffects(player);
    }
}
