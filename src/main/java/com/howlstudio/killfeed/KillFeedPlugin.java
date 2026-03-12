package com.howlstudio.killfeed;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
/** KillFeed — Server-wide kill announcements with streaks, weapon, and recent feed. /killfeed to view. */
public final class KillFeedPlugin extends JavaPlugin {
    private KillManager mgr;
    public KillFeedPlugin(JavaPluginInit init){super(init);}
    @Override protected void setup(){
        System.out.println("[KillFeed] Loading...");
        mgr=new KillManager();
        CommandManager.get().register(mgr.getKillFeedCommand());
        CommandManager.get().register(mgr.getKillCommand());
        System.out.println("[KillFeed] Ready.");
    }
    @Override protected void shutdown(){System.out.println("[KillFeed] Stopped.");}
}
