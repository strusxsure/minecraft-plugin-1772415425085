package com.stormai.plugin.listeners;

import com.stormai.plugin.SoulBoundSMP;
import com.stormai.plugin.storage.DataManager;
import com.stormai.plugin.storage.PlayerData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DeathListener implements Listener {

    private final SoulBoundSMP plugin;

    public DeathListener(SoulBoundSMP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        PlayerData victimData = DataManager.getPlayer(victim.getUniqueId());

        // Drop soul item
        ItemStack soulItem = new ItemStack(Material.SOUL_TORCH);

        ItemMeta soulMeta = soulItem.getItemMeta();
        soulMeta.displayName(Component.text("Soul Fragment", NamedTextColor.AQUA));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("Dropped by " + victim.getName(), NamedTextColor.GRAY));
        soulMeta.lore(lore);
        soulItem.setItemMeta(soulMeta);

        // Make sure it stays on ground after death
        Location location = victim.getLocation();
        World world = location.getWorld();

        assert world != null;
        world.dropItemNaturally(location, soulItem).setPickupDelay(40);

        // Broadcast death message (optional)
        event.deathMessage(null); // Remove default death message

        if (victimData != null && victimData.getSouls() > 0) {
            victim.sendMessage(Component.text("You've lost one soul of vitality!", NamedTextColor.RED));
            DataManager.removeSoulsFromPlayer(victim, 1);
            victim.playSound(victim.getLocation(), Sound.ENTITY_WITHER_DEATH, 1f, 1f);
        }

        if (killer == null || !(killer instanceof Player)) return;

        UUID killerUUID = killer.getUniqueId();
        PlayerData killerData = DataManager.getPlayer(killerUUID);

        long currentTime = System.currentTimeMillis();
        
        Long lastKillTime = killerData.getLastKillTimestamp();
        int delaySecondsRequired = plugin.getConfig().getInt("kill-cooldown-seconds", 60);

        if (lastKillTime != null && ((currentTime - lastKillTime) / 1000) <= delaySecondsRequired) {
            int secondsLeft = (int) ((delaySecondsRequired * 1000 - (currentTime - lastKillTime)) / 1000);
            killer.sendMessage(Component.text("You must wait another " + secondsLeft + " seconds before claiming more souls.", NamedTextColor.YELLOW));
            return;
        }

        killer.sendMessage(Component.text("Claimed the soul of " + victim.getName(), NamedTextColor.GREEN));
        killer.setLevel(killer.getLevel() + 1);
        killer.playSound(killer.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);

        DataManager.addSoulsToPlayer(killer, 1);
        killerData.setLastKillTimestamp(currentTime);
    }
}