package com.stormai.plugin;

import com.stormai.plugin.commands.SoulsCommand;
import com.stormai.plugin.listeners.DeathListener;
import com.stormai.plugin.listeners.InteractListener;
import com.stormai.plugin.storage.DataManager;
import com.stormai.plugin.storage.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class SoulBoundSMP extends JavaPlugin {

    private static SoulBoundSMP instance;

    private FileConfiguration config;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        config = getConfig();

        DataManager.setup(this);

        getServer().getPluginManager().registerEvents(new DeathListener(this), this);
        getServer().getPluginManager().registerEvents(new InteractListener(this), this);

        getCommand("souls").setExecutor(new SoulsCommand(this));
        getCommand("souls").setTabCompleter(new SoulsCommand(this));

        getLogger().info("[SoulBoundSMP] Plugin loaded successfully.");
        
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> {
            for (PlayerData pd : DataManager.getAllPlayerDatas()) {
                int souls = pd.getSouls();
                
                if (souls <= 0 && !pd.isRevived()) {
                    float currentMax = (float) pd.getPlayer().getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
                    
                    // Prevent repeatedly setting base value
                    if (currentMax >= 10)
                        pd.getPlayer().getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(8.0); 
                } else if (!pd.isRevived() && pd.getPlayer().getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue() < getWeaknessHealthLimit()) {
                    pd.getPlayer().getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(getStandardMaxHealth());
                }

                // Check active effects

                pd.checkActiveEffects();
            }
        }, 1L, 20L); // Run once a second asynchronously
    }

    @Override
    public void onDisable() {}

    public static SoulBoundSMP getInstance() {
        return instance;
    }

    public double getStandardMaxHealth() {
        return getConfig().getDouble("standard-health", 20.0);
    }

    public double getWeaknessHealthLimit() {
        return getConfig().getDouble("revive-mode.health", 8.0);
    }

    public FileConfiguration getCustomConfig() {
        return config;
    }
}