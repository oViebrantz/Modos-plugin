package br.com.jean.vmodos.MysqlStorage;

import br.com.jean.vmodos.MenuModos.CommandAppearance;
import br.com.jean.vmodos.PlayerModes.PlayerModeManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.io.File;
import java.sql.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import noppes.npcs.api.entity.IPlayer;
import noppes.npcs.scripted.NpcAPI;

public class StorageModos {

    private static Connection con = null;

    public static void openConnection() {
        File file = new File(Bukkit.getPluginManager().getPlugin("vModos").getDataFolder(), "modos.db");
        String url = "jdbc:sqlite:" + file.getAbsolutePath();

        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection(url);
            criarTabela();
        } catch (Exception e) {
            Bukkit.getLogger().severe("Não foi possível se conectar ao banco de dados SQLite.");
            e.printStackTrace();
        }
    }

    public static void criarTabela() {
        if (con == null) {
            Bukkit.getLogger().warning("Conexão com o banco de dados não está aberta.");
            return;
        }

        try (Statement stmt = con.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS PLAYER (" +
                    "ID VARCHAR(36) PRIMARY KEY, " +
                    "STR INT, " +
                    "DEX INT, " +
                    "CON INT, " +
                    "WIL INT, " +
                    "SPI INT, " +
                    "MODOS TEXT, " +
                    "APARENCIA_ORIGINAL TEXT" +
                    ");");
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Não foi possível criar a tabela no banco de dados.");
            e.printStackTrace();
        }
    }

    public static boolean hasJogador(Player player) {
        UUID id = player.getUniqueId();
        String query = "SELECT ID FROM PLAYER WHERE ID = ?";

        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setString(1, id.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Erro ao verificar se o jogador está no banco de dados.");
            e.printStackTrace();
            return false;
        }
    }

    public static void getPlayer(Player player) {
        UUID id = player.getUniqueId();
        String query = "SELECT * FROM PLAYER WHERE ID = ?";

        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setString(1, id.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    IPlayer iPlayer = NpcAPI.Instance().getPlayer(player.getName());
                    if (iPlayer != null) {
                        iPlayer.getDBCPlayer().setStat("str", rs.getInt("STR"));
                        iPlayer.getDBCPlayer().setStat("dex", rs.getInt("DEX"));
                        iPlayer.getDBCPlayer().setStat("con", rs.getInt("CON"));
                        iPlayer.getDBCPlayer().setStat("wil", rs.getInt("WIL"));
                        iPlayer.getDBCPlayer().setStat("spi", rs.getInt("SPI"));

                        String modos = rs.getString("MODOS");
                        if (modos != null && !modos.isEmpty()) {
                            String[] modosArray = modos.split(",");
                            for (String modo : modosArray) {
                                PlayerModeManager.activateModo(player, modo);
                            }
                        }

                        String aparenciaOriginal = rs.getString("APARENCIA_ORIGINAL");
                        if (aparenciaOriginal != null && !aparenciaOriginal.isEmpty()) {
                            CommandAppearance.setStringNBT(player, "originalDNS", aparenciaOriginal);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Erro ao obter os dados do jogador do banco de dados.");
            e.printStackTrace();
        }
    }

    public static void addPlayer(Player player, String originalDNS, String originalDNSH) {
        UUID id = player.getUniqueId();
        IPlayer iPlayer = NpcAPI.Instance().getPlayer(player.getName());
        if (iPlayer == null) {
            Bukkit.getLogger().warning("Não foi possível encontrar o jogador na API.");
            return;
        }

        String query = "INSERT OR REPLACE INTO PLAYER (ID, STR, DEX, CON, WIL, SPI, MODOS, APARENCIA_ORIGINAL) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setString(1, id.toString());
            stmt.setInt(2, iPlayer.getDBCPlayer().getStat("str"));
            stmt.setInt(3, iPlayer.getDBCPlayer().getStat("dex"));
            stmt.setInt(4, iPlayer.getDBCPlayer().getStat("con"));
            stmt.setInt(5, iPlayer.getDBCPlayer().getStat("wil"));
            stmt.setInt(6, iPlayer.getDBCPlayer().getStat("spi"));

            Set<String> modos = PlayerModeManager.getActivatedModes(player);
            String modosString = String.join(",", modos);
            stmt.setString(7, modosString);

            stmt.setString(8, originalDNS + ";" + originalDNSH);

            int rowsAffected = stmt.executeUpdate();
            Bukkit.getLogger().info("Atualização do jogador: " + player.getName() + " - Linhas afetadas: " + rowsAffected);
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Erro ao adicionar ou atualizar o jogador no banco de dados.");
            e.printStackTrace();
        }
    }

    public static void removePlayer(Player player) {
        UUID id = player.getUniqueId();
        String query = "DELETE FROM PLAYER WHERE ID = ?";

        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setString(1, id.toString());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                Bukkit.getLogger().info("Jogador removido do banco de dados: " + player.getName());
            } else {
                Bukkit.getLogger().warning("Nenhum registro encontrado para o jogador: " + player.getName());
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Erro ao remover o jogador do banco de dados.");
            e.printStackTrace();
        }
    }

    public static void closeConnection() {
        if (con != null) {
            try {
                con.close();
                con = null;
            } catch (SQLException e) {
                Bukkit.getLogger().severe("Erro ao fechar a conexão com o banco de dados.");
                e.printStackTrace();
            }
        }
    }

    public static void updatePlayerAppearance(Player player, String aparenciaOriginal) {
        UUID id = player.getUniqueId();
        String query = "UPDATE PLAYER SET APARENCIA_ORIGINAL = ? WHERE ID = ?";

        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setString(1, aparenciaOriginal);
            stmt.setString(2, id.toString());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                Bukkit.getLogger().info("Aparência original do jogador atualizada no banco de dados: " + player.getName());
            } else {
                Bukkit.getLogger().warning("Nenhum registro encontrado para o jogador: " + player.getName());
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Erro ao atualizar a aparência original do jogador no banco de dados.");
            e.printStackTrace();
        }
    }

    public static Set<String> getPlayerModes(Player player) {
        UUID id = player.getUniqueId();
        String query = "SELECT MODOS FROM PLAYER WHERE ID = ?";

        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setString(1, id.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String modos = rs.getString("MODOS");
                    if (modos != null && !modos.isEmpty()) {
                        return new HashSet<>(Arrays.asList(modos.split(",")));
                    }
                }
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Erro ao obter os modos do jogador do banco de dados.");
            e.printStackTrace();
        }
        return new HashSet<>();
    }

    public static void updatePlayerModes(Player player) {
        UUID id = player.getUniqueId();
        String modos = String.join(",", PlayerModeManager.getActivatedModes(player));

        String query = "UPDATE PLAYER SET MODOS = ? WHERE ID = ?";

        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setString(1, modos);
            stmt.setString(2, id.toString());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                Bukkit.getLogger().info("Modos do jogador atualizados no banco de dados: " + player.getName());
            } else {
                Bukkit.getLogger().warning("Nenhum registro encontrado para o jogador: " + player.getName());
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Erro ao atualizar os modos do jogador no banco de dados.");
            e.printStackTrace();
        }
    }

    // Novo método para obter a aparência original
    public static String getOriginalAppearance(Player player) {
        UUID id = player.getUniqueId();
        String query = "SELECT APARENCIA_ORIGINAL FROM PLAYER WHERE ID = ?";

        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setString(1, id.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("APARENCIA_ORIGINAL");
                }
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Erro ao obter a aparência original do jogador do banco de dados.");
            e.printStackTrace();
        }
        return null;
    }
}
