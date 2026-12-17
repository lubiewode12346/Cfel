package pl.twojplugin.utils;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class ItemFactory {

    private static JavaPlugin plugin;

    public static final NamespacedKey HANDCUFFS_KEY = new NamespacedKey("mojplugin", "kajdanki");
    public static final NamespacedKey ANARCHIC_SET_KEY = new NamespacedKey("mojplugin", "anarchiczny_set");
    public static final NamespacedKey HARNAS_KEY = new NamespacedKey("mojplugin", "harnas");
    public static final NamespacedKey ADMIN_WAND_KEY = new NamespacedKey("mojplugin", "rozdzka_admina");

    public static void init(JavaPlugin instance) {
        plugin = instance;
    }

    public static String color(String text) {
        if (text == null) return "";
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public static List<String> colorList(List<String> lines) {
        List<String> result = new ArrayList<>();
        if (lines != null) {
            for (String line : lines) {
                result.add(color(line));
            }
        }
        return result;
    }

    private static Material getMaterial(String path, Material def) {
        if (plugin == null) return def;
        String matName = plugin.getConfig().getString(path);
        if (matName == null) return def;
        Material mat = Material.matchMaterial(matName.toUpperCase());
        return mat != null ? mat : def;
    }

    public static ItemStack createHandcuffs() {
        Material mat = getMaterial("przedmioty.kajdanki.material", Material.IRON_BARS);
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String name = plugin.getConfig().getString("przedmioty.kajdanki.nazwa", "&c&lKajdanki");
            meta.setDisplayName(color(name));
            meta.setLore(colorList(plugin.getConfig().getStringList("przedmioty.kajdanki.lore")));
            meta.addEnchant(Enchantment.UNBREAKING, 10, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

            int cmd = plugin.getConfig().getInt("przedmioty.kajdanki.custom-model-data", 1001);
            if (cmd > 0) meta.setCustomModelData(cmd);

            meta.getPersistentDataContainer().set(HANDCUFFS_KEY, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static boolean isHandcuffs(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(HANDCUFFS_KEY, PersistentDataType.BYTE);
    }

    public static ItemStack createHarnas() {
        Material mat = getMaterial("przedmioty.harnas.material", Material.POTION);
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String name = plugin.getConfig().getString("przedmioty.harnas.nazwa", "&6&lHarnaś");
            meta.setDisplayName(color(name));
            if (meta instanceof PotionMeta potionMeta) {
                potionMeta.setColor(Color.fromRGB(255, 190, 0));
            }
            meta.setLore(colorList(plugin.getConfig().getStringList("przedmioty.harnas.lore")));
            meta.addItemFlags(ItemFlag.HIDE_ADDITIONAL_TOOLTIP);

            int cmd = plugin.getConfig().getInt("przedmioty.harnas.custom-model-data", 1002);
            if (cmd > 0) meta.setCustomModelData(cmd);

            meta.getPersistentDataContainer().set(HARNAS_KEY, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static boolean isHarnas(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(HARNAS_KEY, PersistentDataType.BYTE);
    }

    public static ItemStack createAdminWand() {
        Material mat = getMaterial("przedmioty.rozdzka-admina.material", Material.BLAZE_ROD);
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String name = plugin.getConfig().getString("przedmioty.rozdzka-admina.nazwa", "&4&lRóżdżka Admina");
            meta.setDisplayName(color(name));
            meta.setLore(colorList(plugin.getConfig().getStringList("przedmioty.rozdzka-admina.lore")));
            meta.addEnchant(Enchantment.UNBREAKING, 10, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

            int cmd = plugin.getConfig().getInt("przedmioty.rozdzka-admina.custom-model-data", 1003);
            if (cmd > 0) meta.setCustomModelData(cmd);

            meta.getPersistentDataContainer().set(ADMIN_WAND_KEY, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static boolean isAdminWand(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(ADMIN_WAND_KEY, PersistentDataType.BYTE);
    }

    public static ItemStack[] createAnarchicSet() {
        String helm = plugin.getConfig().getString("przedmioty.anarchiczny-set.helm-nazwa", "&4&lAnarchiczny Hełm III");
        String klata = plugin.getConfig().getString("przedmioty.anarchiczny-set.klata-nazwa", "&4&lAnarchiczna Klata III");
        String spodnie = plugin.getConfig().getString("przedmioty.anarchiczny-set.spodnie-nazwa", "&4&lAnarchiczne Spodnie III");
        String buty = plugin.getConfig().getString("przedmioty.anarchiczny-set.buty-nazwa", "&4&lAnarchiczne Buty III");

        return new ItemStack[]{
                createAnarchicPiece(Material.NETHERITE_BOOTS, buty),
                createAnarchicPiece(Material.NETHERITE_LEGGINGS, spodnie),
                createAnarchicPiece(Material.NETHERITE_CHESTPLATE, klata),
                createAnarchicPiece(Material.NETHERITE_HELMET, helm)
        };
    }

    private static ItemStack createAnarchicPiece(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(color(name));
            meta.setLore(colorList(plugin.getConfig().getStringList("przedmioty.anarchiczny-set.lore")));
            meta.addEnchant(Enchantment.PROTECTION, 4, true);
            meta.addEnchant(Enchantment.UNBREAKING, 3, true);

            int cmd = plugin.getConfig().getInt("przedmioty.anarchiczny-set.custom-model-data", 1004);
            if (cmd > 0) meta.setCustomModelData(cmd);

            meta.getPersistentDataContainer().set(ANARCHIC_SET_KEY, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static boolean isAnarchicPiece(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(ANARCHIC_SET_KEY, PersistentDataType.BYTE);
    }
}
