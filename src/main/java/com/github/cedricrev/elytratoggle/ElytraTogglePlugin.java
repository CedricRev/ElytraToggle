package com.github.cedricrev.elytratoggle;

import com.github.cedricrev.elytratoggle.listener.ElytraJumpListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class ElytraTogglePlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(new ElytraJumpListener(), this);
    }

}
