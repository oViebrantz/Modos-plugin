package br.com.jean.vmodos.MenuModos;

import br.com.jean.vmodos.Main;
import noppes.npcs.api.entity.IPlayer;
import noppes.npcs.api.handler.data.IAnimation;
import noppes.npcs.api.handler.data.IAnimationData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import noppes.npcs.scripted.NpcAPI;


public class AnimationSet {

    static public void setAnimation(Player p, String modoAtivo) {
        // Pega a seção "Modos" da configuração
        ConfigurationSection modos = Main.getPluginConfig().getConfigurationSection("Modos");

        // Verifica se o modo ativo está na configuração
        if (!modos.contains(modoAtivo)) {
            return;
        }

        // Pega a configuração do modo ativo
        ConfigurationSection configModo = modos.getConfigurationSection(modoAtivo);

        // Obtenha o player da API NPCs
        IPlayer iplayer = NpcAPI.Instance().getPlayer(p.getName());
        IAnimationData animation = iplayer.getAnimationData();

        // Puxa o ID da animação da config
        int id = configModo.getInt("animation.anim");

        // Busca a animação correspondente ao ID
        IAnimation valor = NpcAPI.Instance().getAnimations().get(id);

        if (valor != null) {
            // Aplica a animação ao jogador
            animation.setAnimation(valor);
            animation.setEnabled(true);
            animation.updateClient();
            iplayer.updateEntity();
        }
    }
}
