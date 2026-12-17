package pl.twojplugin.listeners;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import pl.twojplugin.utils.ItemFactory;

public class HandcuffsListener implements Listener {

    private final JavaPlugin plugin;
    private final Map<UUID, Long> cuffedUntil = new HashMap<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public HandcuffsListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean isCuffed(UUID uuid) {
        Long end = cuffedUntil.get(uuid);
        if (end == null) return false;
        if (System.currentTimeMillis() > end) {
            cuffedUntil.remove(uuid);
            return false;
        }
        return true;
    }

    @EventHandler
    public void onHitWithHandcuffs(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!(event.getEntity() instanceof Player target)) return;

        ItemStack handItem = attacker.getInventory().getItemInMainHand();
        if (!ItemFactory.isHandcuffs(handItem)) return;

        long now = System.currentTimeMillis();
        if (cooldowns.getOrDefault(attacker.getUniqueId(), 0L) > now) {
            long left = (cooldowns.get(attacker.getUniqueId()) - now) / 1000L + 1;
            attacker.sendMessage("§cMusisz poczekac jeszcze §e" + left + "s §cprzed kolejnym uzyciem kajdanek!");
            return;
        }

        int blockSeconds = plugin.getConfig().getInt("przedmioty.kajdanki.czas-blokady-sekundy", 30);
        int cdSeconds = plugin.getConfig().getInt("przedmioty.kajdanki.cooldown-sekundy", 45);

        cuffedUntil.put(target.getUniqueId(), now + (blockSeconds * 1000L));
        cooldowns.put(attacker.getUniqueId(), now + (cdSeconds * 1000L));

        if (target.isFlying()) {
            target.setFlying(false);
        }
        target.setAllowFlight(false);
        if (target.isGliding()) {
            target.setGliding(false);
        }

        attacker.sendMessage("§aUderzyłeś i zakułeś gracza §e" + target.getName() + " §ana §c" + blockSeconds + " sekund§a!");
        target.sendMessage("§cZostałeś zakuty przez §e" + attacker.getName() + "§c! Nie możesz rzucać pereł ani latać przez §e" + blockSeconds + " sekund§c!");
        target.playSound(target.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 1.5f);
    }

    @EventHandler
    public void onPearlThrow(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.ENDER_PEARL) return;

        Player player = event.getPlayer();
        if (isCuffed(player.getUniqueId())) {
            event.setCancelled(true);
            long left = (cuffedUntil.get(player.getUniqueId()) - System.currentTimeMillis()) / 1000L + 1;
            player.sendMessage("§cJesteś zakuty! Nie możesz rzucać pereł przez jeszcze §e" + left + "s§c!");
        }
    }

    @EventHandler
    public void onToggleFlight(PlayerToggleFlightEvent event) {
        Player player = event.getPlayer();
        if (isCuffed(player.getUniqueId())) {
            event.setCancelled(true);
            player.setFlying(false);
            player.setAllowFlight(false);
            player.sendMessage("§cJesteś zakuty! Latanie jest zablokowane!");
        }
    }

    @EventHandler
    public void onElytraGlide(EntityToggleGlideEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.isGliding() && isCuffed(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage("§cJesteś zakuty! Nie możesz latać na elytrze!");
        }
    }
}
