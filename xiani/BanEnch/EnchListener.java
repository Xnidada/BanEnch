package xiani.BanEnch;

import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public class EnchListener implements Listener {
  private final JavaPlugin plugin;
  
  private final EnchLogger enchLogger;
  
  private final EnchantmentAdapter enchantmentAdapter;
  
  private FileConfiguration config;
  
  public EnchListener(JavaPlugin plugin, EnchLogger enchLogger, EnchantmentAdapter enchantmentAdapter) {
    this.plugin = plugin;
    this.enchLogger = enchLogger;
    this.enchantmentAdapter = enchantmentAdapter;
    this.config = plugin.getConfig();
  }
  
  public EnchListener(JavaPlugin plugin, EnchLogger enchLogger, EnchantmentAdapter enchantmentAdapter, FileConfiguration config) {
    this.plugin = plugin;
    this.enchLogger = enchLogger;
    this.enchantmentAdapter = enchantmentAdapter;
    this.config = config;
  }
  
  public void reloadConfig(FileConfiguration config) {
    this.config = config;
  }
  
  @EventHandler
  public void onPlayerItemHeld(PlayerItemHeldEvent event) {
    Player player = event.getPlayer();
    ItemStack heldItem = player.getInventory().getItem(event.getNewSlot());
    checkItemEnchantments(player, heldItem);
  }
  
  @EventHandler
  public void onInventoryClick(InventoryClickEvent event) {
    if (!(event.getWhoClicked() instanceof Player))
      return;
    
    Player player = (Player) event.getWhoClicked();
    ItemStack clickedItem = event.getCurrentItem();
    
    if (clickedItem != null) {
      checkItemEnchantments(player, clickedItem);
    }
  }
  
  @EventHandler
  public void onPlayerInteract(PlayerInteractEvent event) {
    Player player = event.getPlayer();
    ItemStack mainHand = player.getInventory().getItemInMainHand();
    ItemStack offHand = player.getInventory().getItemInOffHand();
    
    if (mainHand != null && mainHand.getType() != org.bukkit.Material.AIR) {
      checkItemEnchantments(player, mainHand);
    }
    
    if (offHand != null && offHand.getType() != org.bukkit.Material.AIR) {
      checkItemEnchantments(player, offHand);
    }
  }
  
  /**
   * 检查物品附魔是否符合限制
   */
  private void checkItemEnchantments(Player player, ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == org.bukkit.Material.AIR)
      return;
    
    // 1. 首先检测是否有不检测附魔的lore
    if (hasNoCheckLore(itemStack))
      return; 
      
    ConfigurationSection bannedEnchantsSection = this.config.getConfigurationSection("banned-enchants");
    if (bannedEnchantsSection != null)
      for (String enchantKey : bannedEnchantsSection.getKeys(false)) {
        ConfigurationSection enchantSection = bannedEnchantsSection.getConfigurationSection(enchantKey);
        int maxLevel = enchantSection.getInt("max-level");
        boolean remove = enchantSection.getBoolean("remove");
        
        // 使用适配器获取附魔
        if (this.enchantmentAdapter.hasEnchantment(itemStack, enchantKey)) {
          int currentLevel = this.enchantmentAdapter.getEnchantmentLevel(itemStack, enchantKey);
          
          // 2. 检查lore中是否有该附魔的豁免等级
          int exemptLevel = getExemptEnchantmentLevel(itemStack, enchantKey);
          if (exemptLevel >= currentLevel) {
            // 如果lore中的豁免等级大于等于当前等级，则跳过检测
            continue;
          }
          
          // 3. 检查玩家权限允许的最大等级
          int highestLevel = 0;
          for (int i = currentLevel; i >= 0; i--) {
            if (player.hasPermission("banench." + enchantKey + "." + i)) {
              highestLevel = i;
              break;
            } 
          } 
          
          if (highestLevel > 0) {
            if (currentLevel > highestLevel) {
              this.enchantmentAdapter.setEnchantmentLevel(itemStack, enchantKey, highestLevel);
              this.enchLogger.logEnchantmentChange(player.getName(), enchantKey, currentLevel, highestLevel);
              String message = ChatColor.translateAlternateColorCodes('&', enchantSection
                  .getString("message"));
              player.sendMessage("§f[§bBanEnch§f]§c" + message);
            } 
            continue;
          } 
          
          // 4. 最后检查配置文件中的最大等级
          if (currentLevel > maxLevel) {
            if (remove || maxLevel == 0) {
              this.enchantmentAdapter.removeEnchantment(itemStack, enchantKey);
              this.enchLogger.logEnchantmentChange(player.getName(), enchantKey, currentLevel, 0);
              String str = ChatColor.translateAlternateColorCodes('&', enchantSection
                  .getString("message"));
              player.sendMessage("§f[§bBanEnch§f]§c" + str);
              continue;
            } 
            this.enchantmentAdapter.setEnchantmentLevel(itemStack, enchantKey, maxLevel);
            this.enchLogger.logEnchantmentChange(player.getName(), enchantKey, currentLevel, maxLevel);
            String message = ChatColor.translateAlternateColorCodes('&', enchantSection
                .getString("message"));
            player.sendMessage("§f[§bBanEnch§f]§c" + message);
          } 
        } 
      }  
  }
  
  private boolean hasNoCheckLore(ItemStack itemStack) {
    if (itemStack.hasItemMeta()) {
      ItemMeta meta = itemStack.getItemMeta();
      if (meta.hasLore()) {
        List<String> lore = meta.getLore();
        String noCheck = ChatColor.translateAlternateColorCodes('&', this.config.getString("no_check.lore"));
        for (String line : lore) {
          if (line.contains(noCheck))
            return true; 
        } 
      } 
    } 
    return false;
  }
  
  /**
   * 解析lore中的附魔豁免信息
   * 格式: §e附魔<key>: §blv<Level>
   */
  private int getExemptEnchantmentLevel(ItemStack itemStack, String enchantKey) {
    if (!itemStack.hasItemMeta()) return -1;
    
    ItemMeta meta = itemStack.getItemMeta();
    if (!meta.hasLore()) return -1;
    
    List<String> lore = meta.getLore();
    String pattern = "§e附魔" + enchantKey + ": §blv";
    
    for (String line : lore) {
      if (line.contains(pattern)) {
        try {
          // 提取lv后面的等级数字
          int startIndex = line.indexOf("lv") + 2;
          if (startIndex >= 2 && startIndex < line.length()) {
            String levelStr = line.substring(startIndex).trim();
            // 移除可能的颜色代码并提取数字
            levelStr = levelStr.replaceAll("[^0-9]", "");
            if (!levelStr.isEmpty()) {
              return Integer.parseInt(levelStr);
            }
          }
        } catch (Exception e) {
          // 解析失败，返回-1
          return -1;
        }
      }
    }
    return -1;
  }
}
