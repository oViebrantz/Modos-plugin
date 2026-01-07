package br.com.jean.vmodos.MenuModos;

import br.com.gokan.mcustomhud.NCMajin;
import br.com.jean.vmodos.Main;
import br.com.jean.vmodos.MysqlStorage.StorageModos;
import br.com.jean.vmodos.ParticlesModes.ParticleModeOn;
import br.com.jean.vmodos.PlayerModes.PlayerModeManager;
import noppes.npcs.api.entity.IPlayer;
import noppes.npcs.scripted.NpcAPI;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.UUID;

public class ModosToggle {

    private static final HashMap<UUID, HashMap<String, Long>> cooldowns = new HashMap<>(); // Mapa para armazenar cooldowns por jogador e modo

    static public void toggleModo(Player p, String keyModo) {
        IPlayer iPlayer = NpcAPI.Instance().getPlayer(p.getName());
        ConfigurationSection modos = Main.getPluginConfig().getConfigurationSection("Modos");
        ConfigurationSection configModo = modos.getConfigurationSection(keyModo);

        if (configModo == null) return;

        int str = configModo.getInt("stats.str");
        int dex = configModo.getInt("stats.dex");
        int con = configModo.getInt("stats.con");
        int wil = configModo.getInt("stats.wil");
        int spi = configModo.getInt("stats.spi");

        String message = Main.getPluginConfig().getString("Message/icon.message");
        String message2 = Main.getPluginConfig().getString("Message/icon.message2");
        String name = configModo.getString("name");

        boolean isActivated = PlayerModeManager.isModoActivated(p, keyModo);

        // Verifica o cooldown
        long cooldownTime = configModo.getInt("cooldown", 0) * 1000; // Tempo em milissegundos
        long currentTime = System.currentTimeMillis();

        // Inicializa o mapa de cooldown para o jogador, se não existir
        cooldowns.putIfAbsent(p.getUniqueId(), new HashMap<>());
        long lastToggleTime = cooldowns.get(p.getUniqueId()).getOrDefault(keyModo, 0L);

        if (currentTime - lastToggleTime < cooldownTime && !isActivated) {
            long remainingTime = cooldownTime - (currentTime - lastToggleTime);
            p.sendMessage(ChatColor.RED + "Você precisa esperar " + (remainingTime / 1000) + " segundos para ativar o modo: " + keyModo);
            return;
        }

        // Atualiza o tempo do último toggle para o modo específico
        cooldowns.get(p.getUniqueId()).put(keyModo, currentTime);

        if (isActivated) {
            // Desativa o modot
            PlayerModeManager.deactivateModo(p, keyModo);



            // Remove os stats do modo
            iPlayer.getDBCPlayer().setStat("str", iPlayer.getDBCPlayer().getStat("str") - str);
            iPlayer.getDBCPlayer().setStat("dex", iPlayer.getDBCPlayer().getStat("dex") - dex);
            iPlayer.getDBCPlayer().setStat("con", iPlayer.getDBCPlayer().getStat("con") - con);
            iPlayer.getDBCPlayer().setStat("wil", iPlayer.getDBCPlayer().getStat("wil") - wil);
            iPlayer.getDBCPlayer().setStat("spi", iPlayer.getDBCPlayer().getStat("spi") - spi);

            // Limpa a armadura ao desativar o modo
            ListenerModos.CommandArmour.armourclear(p);
            p.sendMessage(ChatColor.translateAlternateColorCodes('&', message2 + name));

            // Verifica se ainda há modos ativos
            if (PlayerModeManager.getActivatedModes(p).isEmpty()) {
                // Restaura a aparência original
                CommandAppearance.restoreOriginalAppearance(p);
                NCMajin.setForm("nenhum", p.getUniqueId());

                // Remove o jogador do banco de dados
                StorageModos.removePlayer(p);
                ArmourManager.clearPlayerArmor(p);

                // Desativa as partículas, pois todos os modos foram desativados
                ParticleModeOn.stopSpiralEffect(p);
            } else {
                // Restaura a aparência do último modo ativo
                String ultimoModoAtivo = PlayerModeManager.getLastActivatedModo(p);
                if (ultimoModoAtivo != null) {
                    ConfigurationSection configUltimoModo = modos.getConfigurationSection(ultimoModoAtivo);
                    String dnsUltimo = configUltimoModo.getString("appearance.changeDNS");
                    String dnshUltimo = configUltimoModo.getString("appearance.changeDNSH");
                    NCMajin.setForm(ultimoModoAtivo, p.getUniqueId());

                    if (dnsUltimo != null && dnshUltimo != null) {
                        CommandAppearance.setStringNBT(p, "jrmcDNS", dnsUltimo);
                        CommandAppearance.setStringNBT(p, "jrmcDNSH", dnshUltimo);
                    }
                }
            }
        } else {
            // Salva a aparência original ao ativar o primeiro modo
            if (PlayerModeManager.getActivatedModes(p).isEmpty()) {
                String[] aparenciaOriginal = CommandAppearance.getCurrentAppearance(p);
                CommandAppearance.saveOriginalAppearance(p);
                StorageModos.addPlayer(p, aparenciaOriginal[0], aparenciaOriginal[1]);
            }

            AnimationSet.setAnimation(p, keyModo);
            p.playSound(p.getLocation(), Sound.ORB_PICKUP, 3.0F, 3.0F);
            p.sendMessage(ChatColor.translateAlternateColorCodes('&', message + name));

            // Pega o delay da configuração
            int delay = configModo.getInt("delayon", 20); // 20 ticks por padrão (1 segundo)
            String colorHex = configModo.getString("particle.color", "#FFFFFF"); // Cor padrão branca se não definida
            float[] rgbColor = hexToRGB(colorHex);
            World world = p.getWorld();
            ParticleModeOn.stopSpiralEffect(p);

            // Ativa o modo após o delay definido na configuração
            new BukkitRunnable() {
                @Override
                public void run() {
                    // Ativa o modo
                    PlayerModeManager.activateModo(p, keyModo);
                    NCMajin.setForm(keyModo, p.getUniqueId());

                    // Aplica a armadura do modo
                    ListenerModos.CommandArmour.armourset(p, keyModo);
                    ArmourManager.setPlayerArmor(p, configModo);

                    // Inicia as partículas com a cor definida
                    ParticleModeOn.startSpiralEffect(p, rgbColor[0], rgbColor[1], rgbColor[2]);
                    world.strikeLightningEffect(p.getLocation());

                    // Adiciona os stats do modo
                    iPlayer.getDBCPlayer().setStat("str", iPlayer.getDBCPlayer().getStat("str") + str);
                    iPlayer.getDBCPlayer().setStat("dex", iPlayer.getDBCPlayer().getStat("dex") + dex);
                    iPlayer.getDBCPlayer().setStat("con", iPlayer.getDBCPlayer().getStat("con") + con);
                    iPlayer.getDBCPlayer().setStat("wil", iPlayer.getDBCPlayer().getStat("wil") + wil);
                    iPlayer.getDBCPlayer().setStat("spi", iPlayer.getDBCPlayer().getStat("spi") + spi);

                    // Define a nova aparência do jogador
                    String dns = configModo.getString("appearance.changeDNS");
                    String dnsh = configModo.getString("appearance.changeDNSH");

                    if (dns != null && dnsh != null) {
                        CommandAppearance.setStringNBT(p, "jrmcDNS", dns);
                        CommandAppearance.setStringNBT(p, "jrmcDNSH", dnsh);
                    }
                }
            }.runTaskLater(Main.getPlugin(Main.class), delay); // Usa o delay da configuração
        }
    }

    // Função para converter o valor hexadecimal em valores RGB flutuantes
    public static float[] hexToRGB(String hex) {
        int color = Integer.parseInt(hex.replace("#", ""), 16);
        float red = ((color >> 16) & 0xFF) / 255.0F;
        float green = ((color >> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;
        return new float[]{red, green, blue};
    }
}