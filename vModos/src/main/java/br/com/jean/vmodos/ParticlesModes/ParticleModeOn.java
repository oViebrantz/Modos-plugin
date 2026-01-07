package br.com.jean.vmodos.ParticlesModes;

import br.com.jean.vmodos.Main;
import net.minecraft.server.v1_7_R4.PacketPlayOutWorldParticles;
import org.bukkit.craftbukkit.v1_7_R4.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;

public class ParticleModeOn {

    private static double angle = 0;

    // Mapa para armazenar as tarefas de partículas ativas por jogador
    private static final Map<Player, BukkitRunnable> activeTasks = new HashMap<>();

    // Mapa para controlar a quantidade de modos ativos por jogador
    private static final Map<Player, Integer> activeModesCount = new HashMap<>();

    // Método para iniciar as partículas de forma contínua e criar uma explosão inicial
    static public void startSpiralEffect(Player p, float red, float green, float blue) {
        // Incrementa o número de modos ativos
        activeModesCount.put(p, activeModesCount.getOrDefault(p, 0) + 1);

        // Se já existe uma tarefa para esse jogador, não cria uma nova
        if (activeTasks.containsKey(p)) {
            return;
        }

        // Explosão de partículas inicial ao ativar o modo
        createParticleBubbleExplosion(p, red, green, blue);

        // Cria uma nova tarefa para gerar as partículas em espiral
        BukkitRunnable task = new BukkitRunnable() {
            @Override
            public void run() {
                if (!p.isOnline()) {
                    this.cancel();
                    activeTasks.remove(p);  // Remove a tarefa se o jogador sair
                    return;
                }

                setSpiralParticle(p, red, green, blue);
            }
        };

        // Inicia a tarefa de partículas e a armazena no mapa
        task.runTaskTimer(Main.getPlugin(Main.class), 0L, 2L); // Repetir a cada 2 ticks
        activeTasks.put(p, task);
    }

    // Método para parar as partículas apenas quando o último modo é desativado
    static public void stopSpiralEffect(Player p) {
        // Verifica quantos modos estão ativos
        if (!activeModesCount.containsKey(p)) {
            return;
        }

        int currentModeCount = activeModesCount.get(p);
        if (currentModeCount > 1) {
            // Reduz o contador de modos ativos
            activeModesCount.put(p, currentModeCount - 1);
        } else {
            // Se for o último modo, desativa as partículas e remove o jogador do mapa
            activeModesCount.remove(p);
            if (activeTasks.containsKey(p)) {
                activeTasks.get(p).cancel();
                activeTasks.remove(p);
            }
        }
    }

    // Método para criar uma explosão de partículas em bolha
    static public void createParticleBubbleExplosion(Player p, float red, float green, float blue) {
        int particleCount = 600; // Número de partículas na explosão
        double bubbleRadius = 2.0; // Raio da bolha de explosão
        double playerX = p.getLocation().getX();
        double playerY = p.getLocation().getY() + 1.5; // Elevar as partículas para aparecer perto do jogador
        double playerZ = p.getLocation().getZ();

        // Criar uma bolha de partículas ao redor do jogador
        for (int i = 0; i < particleCount; i++) {
            double theta = Math.random() * 2 * Math.PI; // Ângulo theta (0 a 2π)
            double phi = Math.random() * Math.PI; // Ângulo phi (0 a π)

            // Calcular deslocamentos x, y e z usando as fórmulas para coordenadas esféricas
            double xOffset = bubbleRadius * Math.sin(phi) * Math.cos(theta);
            double yOffset = bubbleRadius * Math.cos(phi);
            double zOffset = bubbleRadius * Math.sin(phi) * Math.sin(theta);

            // Criar o pacote de partículas para cada posição ao redor do jogador
            PacketPlayOutWorldParticles bubblePacket = new PacketPlayOutWorldParticles(
                "reddust",
                (float) (playerX + xOffset),
                (float) (playerY + yOffset),
                (float) (playerZ + zOffset),
                red, green, blue, 1,
                0
            );

            ((CraftPlayer) p).getHandle().playerConnection.sendPacket(bubblePacket);
        }
    }

    // Função para criar partículas que se movem em espiral ao redor do jogador
    static public void setSpiralParticle(Player p, float red, float green, float blue) {
        int particleCount = 40; // Partículas no círculo
        double radius = 1.3;
        double spiralRadius = 1.0; // Raio da espiral
        double playerX = p.getLocation().getX();
        double playerY = p.getLocation().getY();
        double playerZ = p.getLocation().getZ();

        // Atualiza o ângulo para manter a rotação
        angle += Math.PI / 30; // Ajusta a velocidade de rotação

        // Cria um círculo no chão
        for (int i = 0; i < particleCount; i++) {
            double currentAngle = (i * (2 * Math.PI / particleCount));
            double xOffset = Math.cos(currentAngle) * radius;
            double zOffset = Math.sin(currentAngle) * radius;

            PacketPlayOutWorldParticles packet = new PacketPlayOutWorldParticles(
                "reddust",
                (float) (playerX + xOffset),
                (float) playerY,
                (float) (playerZ + zOffset),
                red, green, blue, 1,
                0
            );

            ((CraftPlayer) p).getHandle().playerConnection.sendPacket(packet);
        }

        // Atualiza a altura e o ângulo da espiral
        for (int i = 0; i < particleCount; i++) {
            double currentAngle = angle + (i * (Math.PI / 15));
            double xOffset = Math.cos(currentAngle) * spiralRadius;
            double zOffset = Math.sin(currentAngle) * spiralRadius;

            double currentHeight = playerY + (i * 0.1);

            PacketPlayOutWorldParticles spiralPacket = new PacketPlayOutWorldParticles(
                "reddust",
                (float) (playerX + xOffset),
                (float) currentHeight,
                (float) (playerZ + zOffset),
                red, green, blue, 1,
                0
            );

            ((CraftPlayer) p).getHandle().playerConnection.sendPacket(spiralPacket);
        }
    }
}
