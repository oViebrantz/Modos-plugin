package br.com.jean.vmodos.PlayerModes;

import br.com.jean.vmodos.MysqlStorage.StorageModos;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerModeManager {

    // Armazena modos ativados para cada jogador
    private static final Map<UUID, Set<String>> playerModes = new ConcurrentHashMap<>();

    // Verifica se um modo específico está ativado para o jogador
    public static boolean isModoActivated(Player player, String mode) {
        Set<String> modes = playerModes.get(player.getUniqueId());
        return modes != null && modes.contains(mode);
    }

    // Alterna entre ativar ou desativar um modo para o jogador
    public static void toggleModo(Player player, String mode) {
        if (isModoActivated(player, mode)) {
            deactivateModo(player, mode); // Desativa se já estiver ativo
        } else {
            activateModo(player, mode); // Ativa se estiver desativado
        }
    }

    // Ativa um modo para o jogador
    public static void activateModo(Player player, String mode) {
        UUID playerId = player.getUniqueId();
        playerModes.computeIfAbsent(playerId, k -> new HashSet<>()).add(mode);
        updatePlayerModesInDatabase(player); // Atualiza o banco de dados
    }

    // Desativa um modo específico para o jogador
    public static void deactivateModo(Player player, String mode) {
        UUID playerId = player.getUniqueId();
        Set<String> modes = playerModes.get(playerId);
        if (modes != null) {
            modes.remove(mode);
            if (modes.isEmpty()) {
                playerModes.remove(playerId);
            }
        }
        updatePlayerModesInDatabase(player); // Atualiza o banco de dados
    }

    // Desativa todos os modos do jogador
    public static void deactivateAllModes(Player player) {
        UUID playerId = player.getUniqueId();
        playerModes.remove(playerId); // Remove todos os modos do cache
        updatePlayerModesInDatabase(player); // Atualiza o banco de dados
    }

    // Remove todos os modos do jogador sem atualizá-los no banco de dados
    public static void clearModes(Player player) {
        UUID playerId = player.getUniqueId();
        playerModes.remove(playerId); // Remove todos os modos do cache, mas sem atualizar o banco de dados
    }

    // Retorna os modos ativados para o jogador
    public static Set<String> getActivatedModes(Player player) {
        return playerModes.getOrDefault(player.getUniqueId(), new HashSet<>());
    }

    // Carrega os modos do jogador a partir do banco de dados
    public static void loadPlayerModes(Player player) {
        Set<String> modes = StorageModos.getPlayerModes(player); // Carrega do banco de dados
        playerModes.put(player.getUniqueId(), modes); // Armazena no cache
    }

    // Define diretamente os modos para o jogador (substitui os atuais)
    public static void setPlayerModes(Player player, Set<String> newModes) {
        UUID playerId = player.getUniqueId();
        playerModes.put(playerId, newModes); // Atualiza o cache com os novos modos
        updatePlayerModesInDatabase(player); // Atualiza o banco de dados
    }

    // Retorna o último modo ativado pelo jogador
    public static String getLastActivatedModo(Player player) {
        Set<String> modosAtivos = getActivatedModes(player);

        // Verifica se há modos ativos e retorna o último ativado
        if (modosAtivos.isEmpty()) {
            return "Nenhum"; // Nenhum modo ativo
        }

        // Retorna o último modo ativado (último na ordem de inserção)
        return modosAtivos.stream().reduce((first, second) -> second).orElse(null);
    }

    // Método auxiliar para atualizar os modos do jogador no banco de dados
    private static void updatePlayerModesInDatabase(Player player) {
        StorageModos.updatePlayerModes(player); // Atualiza os modos no banco de dados
    }
}
