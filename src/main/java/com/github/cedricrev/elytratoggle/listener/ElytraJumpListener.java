package com.github.cedricrev.elytratoggle.listener;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ElytraJumpListener implements Listener {

    private static final int GLIDE_START_GRACE_TICKS = 2;

    private final Map<UUID, Integer> glideStartedAt = new HashMap<>();

    @EventHandler
    public void onInput(PlayerInputEvent event) {

        Player player = event.getPlayer();

        if (!event.getInput().isJump() || player.getCurrentInput().isJump())
            return;

        if (!player.isGliding() || !player.hasPermission("elytratoggle.use"))
            return;

        ItemStack chest = player.getInventory().getChestplate();
        if (chest == null || chest.getType() != Material.ELYTRA)
            return;

        Integer startedAt = glideStartedAt.get(player.getUniqueId());
        if (startedAt == null || player.getTicksLived() - startedAt < GLIDE_START_GRACE_TICKS)
            return;

        player.setGliding(false);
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
