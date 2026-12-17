package pl.twojplugin.listeners;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import pl.twojplugin.utils.ItemFactory;

public class AnarchicSetListener implements Listener {

    private final JavaPlugin plugin;
    private final Map<UUID, Integer> sneakCount = new HashMap<>();
    private final Map<UUID, Long> lastSneakTime = new HashMap<>();
    private final Map<UUID, Long> setCooldown = new HashMap<>();
    private final Map<UUID, Long> frozenUntil = new HashMap<>();

    public AnarchicSetListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    private boolean hasFullAnarchicSet(Player player) {
        ItemStack[] armor = player.getInventory().getArmorContents();
        if (armor == null || armor.length < 4) return false;
        for (ItemStack piece : armor) {
            if (!ItemFactory.isAnarchicPiece(piece)) {
                return false;
            }
        }
        return true;
    }

    @EventHandler
    public void onTripleSneak(PlayerToggleSneakEvent event) {
        if (!event.isSneaking()) return;

        Player player = event.getPlayer();
        if (!hasFullAnarchicSet(player)) return;

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();

        if (now - lastSneakTime.getOrDefault(uuid, 0L) > 1500L) {
            sneakCount.put(uuid, 0);
        }

        int count = sneakCount.getOrDefault(uuid, 0) + 1;
        sneakCount.put(uuid, count);
        lastSneakTime.put(uuid, now);

        if (count >= 3) {
            sneakCount.put(uuid, 0);

            if (setCooldown.getOrDefault(uuid, 0L) > now) {
                long left = (setCooldown.get(uuid) - now) / 1000L + 1;
                player.sendMessage("§cUmiejętność Anarchicznego Setu odnowi się za §e" + left + "s§c!");
                return;
            }

            double radius = plugin.getConfig().getDouble("przedmioty.anarchiczny-set.zasieg-kratek", 8.0);
            Player nearestEnemy = null;
            double nearestDist = radius;

            for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
                if (entity instanceof Player target && !target.equals(player)) {
                    double dist = target.getLocation().distance(player.getLocation());
                    if (dist < nearestDist) {
                        nearestDist = dist;
                        nearestEnemy = target;
                    }
                }
            }

            if (nearestEnemy == null) {
                player.sendMessage("§cW pobliżu (" + (int) radius + " kratek) nie ma żadnego przeciwnika do zamrożenia!");
                return;
            }

            int cdSeconds = plugin.getConfig().getInt("przedmioty.anarchiczny-set.cooldown-sekundy", 45);
            int freezeSeconds = plugin.getConfig().getInt("przedmioty.anarchiczny-set.czas-zamrozenia-sekundy", 10);
            int strengthLevel = plugin.getConfig().getInt("przedmioty.anarchiczny-set.poziom-sily-dla-ciebie", 2);
            int strengthSeconds = plugin.getConfig().getInt("przedmioty.anarchiczny-set.czas-sily-sekundy", 10);

            setCooldown.put(uuid, now + (cdSeconds * 1000L));

            int amplifier = Math.max(0, strengthLevel - 1);
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, strengthSeconds * 20, amplifier));
            player.sendMessage("§4§lANARCHICZNY SET! §aZamroziłeś §e" + nearestEnemy.getName() + " §ai otrzymałeś §cSiłę " + strengthLevel + " §ana " + strengthSeconds + "s!");
            player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.8f, 1.2f);

            Player finalTarget = nearestEnemy;
            int freezeTicks = freezeSeconds * 20;
            frozenUntil.put(finalTarget.getUniqueId(), now + (freezeSeconds * 1000L));
            finalTarget.setFreezeTicks(freezeTicks + 40);
            finalTarget.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, freezeTicks, 255));
            finalTarget.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, freezeTicks, 128));
            finalTarget.sendMessage("§b§lZOSTAŁEŚ ZAMROŻONY! §7Gracz §e" + player.getName() + " §7użył Anarchicznego Setu (" + freezeSeconds + "s)!");
            finalTarget.getWorld().spawnParticle(Particle.SNOWFLAKE, finalTarget.getLocation().add(0, 1, 0), 40, 0.5, 1, 0.5, 0.05);
            finalTarget.playSound(finalTarget.getLocation(), Sound.BLOCK_GLASS_BREAK, 1.0f, 0.5f);

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                frozenUntil.remove(finalTarget.getUniqueId());
                if (finalTarget.isOnline()) {
                    finalTarget.setFreezeTicks(0);
                    finalTarget.sendMessage("§aLód puścił! Możesz się znowu ruszać.");
                }
            }, freezeTicks);
        }
    }

    @EventHandler
    public void onFrozenMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Long until = frozenUntil.get(player.getUniqueId());
        if (until == null) return;

        if (System.currentTimeMillis() > until) {
            frozenUntil.remove(player.getUniqueId());
            return;
        }

        if (event.getFrom().getX() != event.getTo().getX()
                || event.getFrom().getY() != event.getTo().getY()
                || event.getFrom().getZ() != event.getTo().getZ()) {
            event.setTo(event.getFrom());
        }
    }
}
