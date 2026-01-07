package br.com.jean.vmodos.MenuModos;

import br.com.jean.vmodos.Main;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

public class InteractMenu implements Listener {

    @EventHandler
    public void PlayerClickModos(InventoryClickEvent e) {
        Player p = (Player) e.getWhoClicked();

        if (e.getView().getTitle().contains("⌛ - Página")) {
            e.setCancelled(true);

            ConfigurationSection modos = Main.getPluginConfig().getConfigurationSection("Modos");
            if (modos == null) {
                return;
            }

            int paginaAtual = Integer.parseInt(e.getView().getTitle().replaceAll("[^0-9]", ""));
            ItemStack itemClicado = e.getCurrentItem();

            // Verifica se o item não é nulo e não é ar antes de mudar de página
            if (itemClicado != null && itemClicado.getType() != Material.AIR) {
                if (e.getRawSlot() == 45) { // Botão Página Anterior
                    new OpenMenu().mudarPagina(p, paginaAtual - 1);
                    return;
                }
                if (e.getRawSlot() == 53) { // Botão Próxima Página
                    new OpenMenu().mudarPagina(p, paginaAtual + 1);
                    return;
                }
            }

            Set<String> todosmodos = modos.getKeys(false);
            for (String keyModo : todosmodos) {
                ConfigurationSection configModo = modos.getConfigurationSection(keyModo);
                if (configModo != null) {
                    int slots = configModo.getInt("slots");
                    int pagina = configModo.getInt("page");
                    String name = configModo.getString("name");
                    String permission = configModo.getString("permission");
                    String permissionMessage = Main.getPluginConfig().getString("Message/icon.permission-message");

                    if (pagina == paginaAtual && e.getRawSlot() == slots) {
                        if (p.hasPermission(permission)) {
                            ModosToggle.toggleModo(p, keyModo);
                            p.closeInventory();
                        } else {
                            p.sendMessage(ChatColor.translateAlternateColorCodes('&', permissionMessage + name));
                        }
                        return;
                    }
                }
            }
        }
    }
}
