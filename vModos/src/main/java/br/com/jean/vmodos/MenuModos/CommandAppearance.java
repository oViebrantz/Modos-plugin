package br.com.jean.vmodos.MenuModos;

import br.com.jean.vmodos.Main;
import br.com.jean.vmodos.PlayerModes.PlayerModeManager;
import net.minecraft.server.v1_7_R4.EntityPlayer;
import net.minecraft.server.v1_7_R4.NBTTagCompound;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.craftbukkit.v1_7_R4.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class CommandAppearance {

    // Mapeia cada jogador para o último modo ativado
    private static HashMap<Player, String> modosAtivos = new HashMap<>();

    // Aplica a aparência do modo atual e salva o modo como ativo
    static public boolean setAppearance(Player player, String keyModo) {
        ConfigurationSection modos = Main.getPluginConfig().getConfigurationSection("Modos");
        if (modos == null) {
            return false;
        }

        ConfigurationSection configModo = modos.getConfigurationSection(keyModo);
        if (configModo == null) {
            return false;
        }

        String dns = configModo.getString("appearance.changeDNS");
        String dnsh = configModo.getString("appearance.changeDNSH");

        if (dns == null || dnsh == null || dns.isEmpty() || dnsh.isEmpty()) {
            return false;
        }

        // Verifica se a aparência original já foi salva antes
        if (getStringNBT(player, "originalDNS") == null || getStringNBT(player, "originalDNS").isEmpty()) {
            saveOriginalAppearance(player);
        }

        // Define a nova aparência
        setStringNBT(player, "jrmcDNS", dns);
        setStringNBT(player, "jrmcDNSH", dnsh);

        // Salva o modo atual como o último modo ativado
        modosAtivos.put(player, keyModo);

        return true;
    }

    // Remove a aparência e restaura a do último modo ativo, se houver
    static public boolean clearAppearance(Player player) {
        // Remove o modo atual do mapa de modos ativos
        modosAtivos.remove(player);

        // Verifica se ainda há modos ativos
        String ultimoModoAtivo = PlayerModeManager.getLastActivatedModo(player);
        if (ultimoModoAtivo != null) {
            // Aplica a aparência do último modo ativo
            return setAppearance(player, ultimoModoAtivo);
        }

        // Se não houver modos ativos, restaura a aparência original
        return restoreOriginalAppearance(player);
    }

    // Salva a aparência original do jogador (apenas uma vez)
    static public void saveOriginalAppearance(Player p) {
        String originalDNS = getStringNBT(p, "jrmcDNS");
        String originalDNSH = getStringNBT(p, "jrmcDNSH");

        // Armazena a aparência original em um NBT customizado
        setStringNBT(p, "originalDNS", originalDNS);
        setStringNBT(p, "originalDNSH", originalDNSH);
    }

    // Restaura a aparência original do jogador (quando todos os modos forem desativados)
    static public boolean restoreOriginalAppearance(Player p) {
        String originalDNS = getStringNBT(p, "originalDNS");
        String originalDNSH = getStringNBT(p, "originalDNSH");

        if (originalDNS != null && !originalDNS.isEmpty()) {
            setStringNBT(p, "jrmcDNS", originalDNS);
        }
        if (originalDNSH != null && !originalDNSH.isEmpty()) {
            setStringNBT(p, "jrmcDNSH", originalDNSH);
        }

        return true;
    }

    // Método para obter a aparência atual do jogador
    static public String[] getCurrentAppearance(Player p) {
        String currentDNS = getStringNBT(p, "jrmcDNS");
        String currentDNSH = getStringNBT(p, "jrmcDNSH");
        return new String[]{currentDNS, currentDNSH};
    }

    // Método para setar valores NBT de string
    static public void setStringNBT(Player p, String nbtKey, String value) {
        EntityPlayer entityPlayer = ((CraftPlayer) p).getHandle();
        NBTTagCompound playerData = new NBTTagCompound();
        entityPlayer.e(playerData); // Carrega os dados do jogador

        NBTTagCompound forgeData = playerData.getCompound("ForgeData");
        NBTTagCompound playerPersisted = forgeData.getCompound("PlayerPersisted");

        playerPersisted.setString(nbtKey, value);
        forgeData.set("PlayerPersisted", playerPersisted);
        playerData.set("ForgeData", forgeData);

        entityPlayer.f(playerData); // Salva os dados de volta ao jogador
    }

    // Método para pegar valores NBT de string
    static public String getStringNBT(Player p, String nbtKey) {
        EntityPlayer entityPlayer = ((CraftPlayer) p).getHandle();
        NBTTagCompound playerData = new NBTTagCompound();
        entityPlayer.e(playerData); // Carrega os dados do jogador

        NBTTagCompound forgeData = playerData.getCompound("ForgeData");
        NBTTagCompound playerPersisted = forgeData.getCompound("PlayerPersisted");

        return playerPersisted.getString(nbtKey);
    }
}
