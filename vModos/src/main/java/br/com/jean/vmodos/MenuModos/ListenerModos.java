package br.com.jean.vmodos.MenuModos;

import br.com.jean.vmodos.Main;
import br.com.jean.vmodos.PlayerModes.PlayerModeManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.EventHandler;
import noppes.npcs.api.entity.IPlayer;
import noppes.npcs.scripted.NpcAPI;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;

public class ListenerModos implements Listener {

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        IPlayer iPlayer = NpcAPI.Instance().getPlayer(player.getName());

        if (iPlayer != null) {
            PlayerModeManager.loadPlayerModes(player);
            Set<String> activatedModes = PlayerModeManager.getActivatedModes(player);
            for (String mode : activatedModes) {
                ConfigurationSection configModo = Main.getPluginConfig().getConfigurationSection("Modos." + mode);
                if (configModo != null) {
                    int str = configModo.getInt("stats.str", 0);
                    int dex = configModo.getInt("stats.dex", 0);
                    int con = configModo.getInt("stats.con", 0);
                    int wil = configModo.getInt("stats.wil", 0);
                    int spi = configModo.getInt("stats.spi", 0);
                }
            }
        }
    }

    public static class CommandArmour {
        private static HashMap<Player, String> modosAtivos = new HashMap<>();

        static public boolean armourset(Player player, String keyModo) {
            ConfigurationSection modos = Main.getPluginConfig().getConfigurationSection("Modos");
            if (modos == null) return false;

            ConfigurationSection configModo = modos.getConfigurationSection(keyModo);
            if (configModo == null) return false;

            ArrayList<String> armours = (ArrayList<String>) configModo.getStringList("armour");
            if (armours.isEmpty()) return false;

            for (String armour : armours) {
                String commands = "armourers setSkin " + player.getName() + " 8 " + "\"" + armour + "\"";
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), commands);
            }

            modosAtivos.put(player, keyModo);
            return true;
        }

        static public boolean armourclear(Player player) {
            if (!modosAtivos.containsKey(player)) return false;

            String clearCommand = "armourers clearSkins " + player.getName();
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), clearCommand);
            modosAtivos.remove(player);

            String ultimoModoAtivo = PlayerModeManager.getLastActivatedModo(player);
            if (ultimoModoAtivo != null) {
                return armourset(player, ultimoModoAtivo);
            }
            return true;
        }
    }
}
