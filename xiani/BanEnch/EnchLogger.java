package xiani.BanEnch;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class EnchLogger {
  private final JavaPlugin plugin;
  
  private final File logFile;
  
  private final YamlConfiguration logConfig;
  
  public EnchLogger(JavaPlugin plugin) {
    this.plugin = plugin;
    this.logFile = new File(plugin.getDataFolder(), "logs.yml");
    this.logConfig = YamlConfiguration.loadConfiguration(this.logFile);
  }
  
  public void logEnchantmentChange(String playerName, String enchantmentKey, int originalLevel, int newLevel) {
    String timeStamp = (new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")).format(new Date());
    String logEntry = String.format("[%s] %s 的附魔: %s, 原等级 %d, 变更为 %d", new Object[] { timeStamp, playerName, 
          enchantmentKey, Integer.valueOf(originalLevel), Integer.valueOf(newLevel) });
    List<String> logs = this.logConfig.getStringList("logs");
    logs.add(logEntry);
    this.logConfig.set("logs", logs);
    try {
      this.logConfig.save(this.logFile);
    } catch (IOException e) {
      e.printStackTrace();
    } 
  }
}
