package pl.twojplugin.listeners;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import pl.twojplugin.utils.ItemFactory;

public class AdminWandListener implements Listener {

    private final JavaPlugin plugin;
    private final Set<UUID> pendingSpawnTeleport = new HashSet<>();

    public AdminWandListener(JavaPlugin plugin) {
        this.plugin = plugin;

        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                updateWandPrivileges(player);
            }
        }, 10L, 10L);
    }

    private boolean isHoldingWand(Player player) {
        ItemStack main = player.getInventory().getItemInMainHand();
        ItemStack off = player.getInventory().getItemInOffHand();
        return ItemFactory.isAdminWand(main) || ItemFactory.isAdminWand(off);
    }

    private void updateWandPrivileges(Player player) {
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }
        boolean allowFly = plugin.getConfig().getBoolean("przedmioty.rozdzka-admina.latanie-w-rece", true);
        boolean godMode = plugin.getConfig().getBoolean("przedmioty.rozdzka-admina.niesmiertelnosc-w-rece", true);

        if (isHoldingWand(player)) {
            if (allowFly && !player.getAllowFlight()) {
                player.setAllowFlight(true);
            }
            if (godMode && !player.isInvulnerable()) {
                player.setInvulnerable(true);
            }
        } else {
            if (player.isInvulnerable()) {
                player.setInvulnerable(false);
            }
            if (player.getAllowFlight() && !player.hasPermission("essentials.fly")) {
                player.setFlying(false);
                player.setAllowFlight(false);
            }
        }
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent event) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> updateWandPrivileges(event.getPlayer()), 1L);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        updateWandPrivileges(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        player.setInvulnerable(false);
        pendingSpawnTeleport.remove(player.getUniqueId());
    }

    @EventHandler
    public void onAdminDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        boolean godMode = plugin.getConfig().getBoolean("przedmioty.rozdzka-admina.niesmiertelnosc-w-rece", true);
        if (godMode && isHoldingWand(player)) {
            event.setCancelled(true);
            player.setFireTicks(0);
        }
    }

    @EventHandler
    public void onWandAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player admin)) return;
        if (!(event.getEntity() instanceof Player target)) return;

        if (!ItemFactory.isAdminWand(admin.getInventory().getItemInMainHand())) return;

        event.setCancelled(true);
        executeAdminPunishment(admin, target);
    }

    @EventHandler
    public void onWandInteract(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!(event.getRightClicked() instanceof Player target)) return;

        Player admin = event.getPlayer();
        if (!ItemFactory.isAdminWand(admin.getInventory().getItemInMainHand())) return;

        event.setCancelled(true);
        executeAdminPunishment(admin, target);
    }

    private void executeAdminPunishment(Player admin, Player target) {
        target.setInvulnerable(false);

        // Obrazenia 100^100^100 (Double.MAX_VALUE)
        target.damage(Double.MAX_VALUE, admin);
        if (!target.isDead()) {
            target.setHealth(0.0);
        }

        if (plugin.getConfig().getBoolean("przedmioty.rozdzka-admina.wyslij-na-spawn", true)) {
            pendingSpawnTeleport.add(target.getUniqueId());
        }

        target.getWorld().strikeLightningEffect(target.getLocation());
        target.getWorld().spawnParticle(Particle.EXPLOSION, target.getLocation(), 5);
        admin.playSound(admin.getLocation(), Sound.ENTITY_WITHER_DEATH, 1.0f, 1.0f);

        admin.sendMessage("§4§lRÓŻDŻKA ADMINA! §cZadałeś §4100^100^100 §cobrażeń graczowi §e" + target.getName() + "§c!");
        target.sendMessage("§4§lZOSTAŁEŚ ZGŁADZONY PRZEZ ADMINA! §cOtrzymałeś §4100^100^100 §cobrażeń!");
    }

    @EventHandler
    public void onVictimRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (pendingSpawnTeleport.remove(player.getUniqueId())) {
            Location spawnLoc = player.getWorld().getSpawnLocation();
            event.setRespawnLocation(spawnLoc);
            String spawnCmd = plugin.getConfig().getString("przedmioty.rozdzka-admina.komenda-spawn", "spawn");
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                player.performCommand(spawnCmd);
            }, 2L);
        }
    }
}
