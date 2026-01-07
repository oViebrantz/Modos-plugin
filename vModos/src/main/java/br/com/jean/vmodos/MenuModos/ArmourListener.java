package br.com.jean.vmodos.MenuModos;

import br.com.jean.vmodos.MenuModos.ArmourManager;
import br.com.jean.vmodos.PlayerModes.PlayerModeManager;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.Set;

public class ArmourListener implements Listener {

    private final FileConfiguration config;

    public ArmourListener(FileConfiguration config) {
        this.config = config;
    }

    @EventHandler
    public void onArmorRemove(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        Player player = (Player) event.getWhoClicked();
        PlayerInventory inventory = player.getInventory();

        // Pegamos a lista de modos ATIVADOS do jogador
        Set<String> activeModes = PlayerModeManager.getActivatedModes(player);
        if (activeModes.isEmpty()) return; // Se não tiver modos ativos, não bloqueia

        // Verifica se o clique foi no slot da armadura (capacete, peitoral, calça, bota)
        if (event.getSlot() >= 36 && event.getSlot() <= 39) {
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem == null) return;

            // Percorre apenas os modos ATIVOS do jogador
            for (String mode : activeModes) {
                ConfigurationSection armorConfig = config.getConfigurationSection("Modos." + mode + ".armor");
                if (armorConfig == null) continue;

                for (String piece : armorConfig.getKeys(false)) {
                    String configItemId = armorConfig.getString(piece + ".id");

                    // Verifica se o item no inventário é igual ao definido na configuração do modo
                    if (ArmourManager.isSameItem(clickedItem, configItemId)) {
                        event.setCancelled(true); // Cancela a remoção
                        return;
                    }
                }
            }
        }
    }
}
