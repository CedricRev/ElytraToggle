package com.github.cedricrev.elytratoggle.listener;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ElytraJumpListener implements Listener {

    private static final int GLIDE_START_GRACE_TICKS = 2;
    private static final EquipmentSlot[] GLIDER_SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private final boolean customGliders;
    private final Map<UUID, Integer> glideStartedAt = new HashMap<>();

    public ElytraJumpListener(boolean customGliders) {
        this.customGliders = customGliders;
    }

    @EventHandler
    public void onInput(PlayerInputEvent event) {

        Player player = event.getPlayer();

        if (!event.getInput().isJump() || player.getCurrentInput().isJump())
            return;

        if (!player.isGliding() || !player.hasPermission("elytratoggle.use"))
            return;

        if (!isWearingGlider(player))
            return;

        Integer startedAt = glideStartedAt.get(player.getUniqueId());
        if (startedAt == null || player.getTicksLived() - startedAt < GLIDE_START_GRACE_TICKS)
            return;

        player.setGliding(false);
    }

    private boolean isWearingGlider(Player player) {

        ItemStack chest = player.getInventory().getChestplate();
        if (chest != null && chest.getType() == Material.ELYTRA)
            return true;

        if (!customGliders)
            return false;

        EntityEquipment equipment = player.getEquipment();
        if (equipment == null)
            return false;

        for (EquipmentSlot slot : GLIDER_SLOTS) {
            ItemStack item = equipment.getItem(slot);
            if (item == null || !item.hasItemMeta())
                continue;

            ItemMeta meta = item.getItemMeta();
            if (meta.isGlider() && meta.hasEquippable() && meta.getEquippable().getSlot() == slot)
                return true;
        }

        return false;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onToggleGlide(EntityToggleGlideEvent event) {

        if (!(event.getEntity() instanceof Player player))
            return;

        if (event.isGliding())
            glideStartedAt.put(player.getUniqueId(), player.getTicksLived());
        else
            glideStartedAt.remove(player.getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        glideStartedAt.remove(event.getPlayer().getUniqueId());
    }

}
