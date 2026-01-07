package br.com.jean.vmodos.MenuModos;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.PlayerInventory;

public class ArmourManager {

    public static void setPlayerArmor(Player p, ConfigurationSection configModo) {
        ConfigurationSection armorConfig = configModo.getConfigurationSection("armor");
        if (armorConfig == null) return;

        ItemStack[] armorPieces = new ItemStack[4]; // Capacete, Peitoral, Calça, Botas

        // Loop para configurar cada peça de armadura
        for (String piece : armorConfig.getKeys(false)) {
            String materialName = armorConfig.getString(piece + ".id");
            String name = armorConfig.getString(piece + ".name", "");
            ConfigurationSection enchants = armorConfig.getConfigurationSection(piece + ".enchants");

            ItemStack item = null;

            // Se for um nome de material (1.13+)
            if (materialName != null) {
                Material material = Material.getMaterial(materialName.toUpperCase());
                if (material != null) {
                    item = new ItemStack(material);
                }
            }

            // Se for um ID numérico para versões anteriores como 1.7.10
            if (item == null && materialName != null) {
                try {
                    int materialId = Integer.parseInt(materialName);
                    item = new ItemStack(Material.getMaterial(materialId)); // Usando o ID numérico
                } catch (NumberFormatException e) {
                    // Se não for um ID numérico válido, o item será nulo
                    item = null;
                }
            }

            if (item != null) {
                // Configura o nome e encantamentos da armadura
                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
                    if (enchants != null) {
                        for (String enchant : enchants.getKeys(false)) {
                            Enchantment enchantment = Enchantment.getByName(enchant.toUpperCase());
                            if (enchantment != null) {
                                int level = enchants.getInt(enchant);
                                meta.addEnchant(enchantment, level, true);
                            }
                        }
                    }
                    item.setItemMeta(meta);
                }

                // Atribui a peça de armadura ao jogador
                switch (piece.toLowerCase()) {
                    case "helmet":
                        armorPieces[3] = item;
                        break;
                    case "chestplate":
                        armorPieces[2] = item;
                        break;
                    case "leggings":
                        armorPieces[1] = item;
                        break;
                    case "boots":
                        armorPieces[0] = item;
                        break;
                    default:
                        p.getInventory().addItem(item); // Caso seja um item fora da armadura
                        break;
                }
            }
        }

        // Aplica a armadura configurada ao jogador
        p.getInventory().setArmorContents(armorPieces);
    }

    public static void clearPlayerArmor(Player p) {
        ItemStack[] emptyArmor = new ItemStack[4]; // Array vazio de armaduras (capacete, peitoral, calças, botas)
        p.getInventory().setArmorContents(emptyArmor); // Limpa as peças de armadura do jogador
    }

    public static boolean isSameItem(ItemStack item, String configItemId) {
    if (configItemId == null || item == null) return false;

    try {
        int id = Integer.parseInt(configItemId);
        return item.getTypeId() == id;
    } catch (NumberFormatException e) {
        return item.getType().name().equalsIgnoreCase(configItemId);
    }
}


}
