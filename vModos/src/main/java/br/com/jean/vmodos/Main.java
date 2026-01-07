package br.com.jean.vmodos;

import br.com.jean.vmodos.Commands.ReloadCommand;
import br.com.jean.vmodos.MenuModos.*;
import br.com.jean.vmodos.MysqlStorage.StorageModos;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {

    private static Main instance;

    @Override
    public void onEnable() {
        instance = this; // Salva a instância do plugin

        Bukkit.getLogger().info("----------------------");
        Bukkit.getLogger().info("Plugin feito por: DaxBalas");
        Bukkit.getLogger().info("Discord: https://discord.gg/SY97YrnjeN");
        Bukkit.getLogger().info("Plugin iniciado com sucesso!");
        Bukkit.getLogger().info("----------------------");

        this.getCommand("modos").setExecutor(new OpenMenu());
        this.getCommand("vmodos").setExecutor(new ReloadCommand());

        this.getServer().getPluginManager().registerEvents(new InteractMenu(), this);
        this.getServer().getPluginManager().registerEvents(new ListenerModos(), this);
        getServer().getPluginManager().registerEvents(new ArmourListener(getConfig()), this);


        StorageModos.openConnection();
        saveDefaultConfig();
    }

    @Override
    public void onDisable() {
        saveConfig();
        StorageModos.closeConnection();
        Bukkit.getLogger().info("----------------------");
        Bukkit.getLogger().info("Plugin feito por: DaxBalas");
        Bukkit.getLogger().info("Discord: https://discord.gg/SY97YrnjeN");
        Bukkit.getLogger().info("Plugin desligado com sucesso!");
        Bukkit.getLogger().info("----------------------");
    }

    // Método para obter a instância do plugin
    public static Main getInstance() {
        return instance;
    }

    // Método para obter a configuração SEM armazenar como variável estática
    public static FileConfiguration getPluginConfig() {
        return instance.getConfig(); // Sempre retorna a versão atual da config
    }
}
