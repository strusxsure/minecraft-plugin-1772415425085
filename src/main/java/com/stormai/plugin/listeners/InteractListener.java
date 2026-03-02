package com.stormai.plugin.listeners;

import com.stormai.plugin.SoulBoundSMP;
import com.stormai.plugin.storage.DataManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.ItemDespawnEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;

import java.util.Random;

public class InteractListener implements Listener {

    private final SoulBoundSMP plugin;

    private static final NamespacedKey SOUL_CAP_KEY = new NamespacedKey("soul", "cap");

    public InteractListener(SoulBoundSMP plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        EquipmentSlot hand = event.getHand();
        if (hand == null || hand != EquipmentSlot.HAND) return; 

        ItemStack itemInHand = event.getPlayer().getInventory().getItemInMainHand();
        Player player = event.getPlayer();

        if (itemInHand.getType().equals(Material.SOUL_TORCH)) {
            ItemMeta meta = itemInHand.getItemMeta();

            Component displayName = meta.displayName();
            if (displayName == null || !displayName.examinableEquals(Component.text("Soul Fragment"))) {
                return;
            }

            int currentSouls = DataManager.getPlayer(player.getUniqueId()).getSouls();
            Random r = new Random();
            if (r.nextBoolean()) {
                DataManager.addSoulsToPlayer(player, 1);
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.f, 1.f);
                player.sendMessage(Component.text("You picked up a stray soul essence.", NamedTextColor.LIGHT_PURPLE));
                if (!plugin.getConfig().getBoolean("consume-picked-souls", true))
                    itemInHand.subtract(); // delete item unless keep mode
            } else {
                player.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                        new net.md_5.bungee.api.chat.TextComponent("âš¡ Absorbing Soul..."));
            }
        }
    }
}