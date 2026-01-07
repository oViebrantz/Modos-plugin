package br.com.jean.vmodos.Commands;

import br.com.jean.vmodos.Main;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class ReloadCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("vmodos.admin")) {
            sender.sendMessage("§cVocê não tem permissão para executar este comando!");
            return true;
        }
            if (command.getName().equalsIgnoreCase("vmodos") && args.length > 0) {
                if (args[0].equalsIgnoreCase("reload")) {
                    Main.getInstance().reloadConfig();
                    sender.sendMessage("§aConfiguração recarregada com sucesso!");
                    return true;
                }

            }
            sender.sendMessage("§cvModos by §4DaxBalas");
            sender.sendMessage("§4§m------------------");
            sender.sendMessage("§cComandos:");
            sender.sendMessage("");
            sender.sendMessage("§c/vmodos reload");
            sender.sendMessage("");
            sender.sendMessage("§4§m------------------");
        return false;
    }
}


