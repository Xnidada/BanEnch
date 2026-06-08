package xiani.BanEnch;

import java.io.File;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class CommandListener implements CommandExecutor {
  private final JavaPlugin plugin;
  
  private final EnchListener enchListener;
  
  private final EnchantmentAdapter enchantmentAdapter;
  
  public CommandListener(JavaPlugin plugin, EnchListener enchListener, EnchantmentAdapter enchantmentAdapter) {
    this.plugin = plugin;
    this.enchListener = enchListener;
    this.enchantmentAdapter = enchantmentAdapter;
  }
  
  public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
    if (label.equalsIgnoreCase("banench")) {
      if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
        if (sender.hasPermission("banench.reload")) {
          String configFileName = EnchantmentAdapterFactory.getConfigFileName();
          File configFile = new File(plugin.getDataFolder(), configFileName);
          YamlConfiguration pluginConfig = YamlConfiguration.loadConfiguration(configFile);
          this.enchListener.reloadConfig(pluginConfig);
          sender.sendMessage("§f[§bBanEnch§f]§a插件配置已重新加载。");
        } else {
          sender.sendMessage("§f[§bBanEnch§f]§c你没有权限执行该命令。");
        } 
        return true;
      } 
      if (args.length == 1 && args[0].equalsIgnoreCase("show")) {
        if (sender instanceof Player && sender.hasPermission("banench.show")) {
          Player player = (Player)sender;
          ItemStack heldItem = player.getInventory().getItemInMainHand();
          if (heldItem != null) {
            player.sendMessage("§f[§bBanEnch§f]§a附魔列表：");
            for (Enchantment enchantment : heldItem.getEnchantments().keySet()) {
              String enchantKey = this.enchantmentAdapter.getEnchantmentKey(enchantment);
              player.sendMessage("§a附魔:§d" + enchantKey);
            } 
          } else {
            player.sendMessage("§f[§bBanEnch§f]§c你手中没有物品。");
          } 
        } else {
          sender.sendMessage("§f[§bBanEnch§f]§c你没有权限执行该命令，或者该命令只能游戏内执行。");
        } 
        return true;
      }
      if (args.length == 2 && args[0].equalsIgnoreCase("remove")) {
        if (sender instanceof Player && sender.hasPermission("banench.remove")) {
          Player player = (Player)sender;
          ItemStack heldItem = player.getInventory().getItemInMainHand();
          if (heldItem != null && heldItem.getType() != org.bukkit.Material.AIR) {
            String enchantKey = args[1];
            if (this.enchantmentAdapter.hasEnchantment(heldItem, enchantKey)) {
              this.enchantmentAdapter.removeEnchantment(heldItem, enchantKey);
              player.sendMessage("§f[§bBanEnch§f]§a成功移除附魔: §d" + enchantKey);
            } else {
              player.sendMessage("§f[§bBanEnch§f]§c该物品不包含此附魔。");
            }
          } else {
            player.sendMessage("§f[§bBanEnch§f]§c你手中没有物品。");
          }
        } else {
          sender.sendMessage("§f[§bBanEnch§f]§c你没有权限执行该命令，或者该命令只能游戏内执行。");
        }
        return true;
      }
      if (args.length == 3 && args[0].equalsIgnoreCase("removeplayer")) {
        if (sender.hasPermission("banench.remove")) {
          String targetPlayerName = args[1];
          Player targetPlayer = plugin.getServer().getPlayer(targetPlayerName);
          if (targetPlayer != null) {
            String enchantKey = args[2];
            ItemStack heldItem = targetPlayer.getInventory().getItemInMainHand();
            if (heldItem != null && heldItem.getType() != org.bukkit.Material.AIR) {
              if (this.enchantmentAdapter.hasEnchantment(heldItem, enchantKey)) {
                this.enchantmentAdapter.removeEnchantment(heldItem, enchantKey);
                sender.sendMessage("§f[§bBanEnch§f]§a成功移除玩家 §e" + targetPlayerName + " §a手持物品的附魔: §d" + enchantKey);
                targetPlayer.sendMessage("§f[§bBanEnch§f]§a已移除手持物品的附魔: §d" + enchantKey);
              } else {
                sender.sendMessage("§f[§bBanEnch§f]§c该玩家手持物品不包含此附魔。");
                targetPlayer.sendMessage("§f[§bBanEnch§f]§c手持物品不包含此附魔");
              }
            } else {
              sender.sendMessage("§f[§bBanEnch§f]§c该玩家手中没有物品。");
              targetPlayer.sendMessage("§f[§bBanEnch§f]§c手中没有物品");
            }
          } else {
            sender.sendMessage("§f[§bBanEnch§f]§c找不到玩家: " + targetPlayerName);
          }
        } else {
          sender.sendMessage("§f[§bBanEnch§f]§c你没有权限执行该命令。");
        }
        return true;
      } 
    } 
    return false;
  }
}
