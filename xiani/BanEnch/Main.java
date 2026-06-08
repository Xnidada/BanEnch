package xiani.BanEnch;

import java.io.File;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {
  private EnchListener enchListener;
  
  private EnchLogger enchLogger;
  
  private EnchantmentAdapter enchantmentAdapter;
  
  private String configFileName;
  
  public void onEnable() {
    // 检测服务器版本
    String version = VersionUtils.getMinecraftVersion();
    VersionUtils.VersionRange versionRange = VersionUtils.getVersionRange();
    getLogger().info("BanEnch已加载! 检测到服务器版本: " + version + " (" + versionRange + ")");
    getLogger().info("需要更多定制与低价12900K服务器租用可联系QQ:2650297783");
    
    // 根据版本加载配置文件
    this.configFileName = EnchantmentAdapterFactory.getConfigFileName();
    saveResource(configFileName, false);
    
    // 加载版本对应的配置文件
    File configFile = new File(getDataFolder(), configFileName);
    YamlConfiguration pluginConfig = YamlConfiguration.loadConfiguration(configFile);
    
    // 获取版本适配器
    this.enchantmentAdapter = EnchantmentAdapterFactory.getAdapter();
    
    // 初始化组件
    this.enchLogger = new EnchLogger(this);
    this.enchListener = new EnchListener(this, this.enchLogger, this.enchantmentAdapter, pluginConfig);
    getServer().getPluginManager().registerEvents(this.enchListener, (Plugin)this);
    getCommand("banench").setExecutor(new CommandListener(this, this.enchListener, this.enchantmentAdapter));
    int pluginId = 19779;
    Metrics metrics = new Metrics(this, pluginId);
  }
  
  public void onDisable() {
    getLogger().info("BanEnch已卸载!需要更多定制与低价12900K服务器租用可联系QQ:2650297783");
  }
}