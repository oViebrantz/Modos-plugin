package br.com.jean.vmodos.MenuModos;

import br.com.jean.vmodos.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class OpenMenu implements CommandExecutor, Listener {

    private static final int TAMANHO_INV = 54;
    private static final Map<UUID, Integer> paginaAtual = new HashMap<>();

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cApenas jogadores podem usar este comando.");
            return true;
        }

        Player p = (Player) sender;
        abrirInventario(p, 1); // Sempre abre na página 1
        return true;
    }

    public void abrirInventario(Player p, int pagina) {
        // Pegando os IDs para "Próxima Página" e "Página Anterior" da configuração
        int itemprox = Main.getPluginConfig().getInt("itemprox", 262);  // ID do item para "Próxima Página"
        int itemvolt = Main.getPluginConfig().getInt("itemvolt", 262);  // ID do item para "Página Anterior"
        ConfigurationSection modos = Main.getPluginConfig().getConfigurationSection("Modos");
        if (modos == null) {
            p.sendMessage("§cNenhum modo configurado.");
            return;
        }

        Inventory invmodos = Bukkit.createInventory(null, TAMANHO_INV, "⌛ - Página " + pagina);
        boolean temProximaPagina = false;

        for (String keyModo : modos.getKeys(false)) {
            ConfigurationSection configModo = modos.getConfigurationSection(keyModo);
            if (configModo != null) {
                int modoPagina = configModo.getInt("page", 1);
                if (modoPagina == pagina) {
                    int slot = configModo.getInt("slots", 0);
                    String name = configModo.getString("name", "Modo Desconhecido");

                    List<String> loresConfig = configModo.getStringList("lores");
                    List<String> lores = new ArrayList<>();
                    for (String lore : loresConfig) {
                        lores.add(ChatColor.translateAlternateColorCodes('&', lore));
                    }

                    int itemID = configModo.getInt("icon", 1); // ID do item
                    ItemStack item = getItemById(itemID);

                    if (item == null) {
                        p.sendMessage("§cID de item inválido: " + itemID);
                        continue;
                    }

                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
                        meta.setLore(lores);
                        item.setItemMeta(meta);
                    }
                    invmodos.setItem(slot, item);
                } else if (modoPagina > pagina) {
                    temProximaPagina = true;
                }
            }
        }

        // Botão "Página Anterior"
        if (pagina > 1) {
            invmodos.setItem(45, criarItem(getItemById(itemvolt), "§aPágina Anterior")); // Usando itemvolt configurado
        }

        // Botão "Próxima Página"
        if (temProximaPagina) {
            invmodos.setItem(53, criarItem(getItemById(itemprox), "§aPróxima Página")); // Usando itemprox configurado
        }

        paginaAtual.put(p.getUniqueId(), pagina);
        p.openInventory(invmodos);
    }

    private ItemStack criarItem(ItemStack item, String nome) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(nome);
            item.setItemMeta(meta);
        }
        return item;
    }

    // Método para mudar a página
    public static void mudarPagina(Player p, int novaPagina) {
        new OpenMenu().abrirInventario(p, novaPagina);
    }

    private ItemStack getItemById(int id) {
        Material material = Material.getMaterial(id);  // Usando Material.getMaterial para pegar o item por ID
        if (material != null) {
            return new ItemStack(material);
        }
        return null;  // Retorna null se o material não for encontrado
    }

    @EventHandler
    public void aoFecharInventario(InventoryCloseEvent e) {
        Player p = (Player) e.getPlayer();
        paginaAtual.put(p.getUniqueId(), 1); // Sempre volta para a página 1 ao fechar o menu
    }
}
