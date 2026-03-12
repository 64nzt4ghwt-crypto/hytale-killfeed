package com.howlstudio.killfeed;
import com.hypixel.hytale.component.Ref; import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public class KillManager {
    private final List<String> recentKills=new ArrayList<>();
    private final Map<String,Integer> streaks=new ConcurrentHashMap<>();
    private static final int MAX_FEED=20;
    private static final String[] STREAK_NAMES={"","","Double Kill","Triple Kill","Quad Kill","Penta Kill","Rampage","Unstoppable","Godlike","Legendary"};
    private void broadcast(String msg){try{for(PlayerRef p:Universe.get().getPlayers())p.sendMessage(Message.raw(msg));}catch(Exception e){}}
    public void recordKill(String killer,String victim,String weapon){
        int streak=streaks.merge(killer,1,Integer::sum);
        streaks.put(victim,0);
        String streakSuffix="";
        if(streak>=2&&streak<STREAK_NAMES.length)streakSuffix=" §c("+STREAK_NAMES[Math.min(streak,STREAK_NAMES.length-1)]+"!)";
        String entry="§e"+killer+"§r killed §c"+victim+"§r with §6"+weapon+streakSuffix;
        synchronized(recentKills){recentKills.add(entry);if(recentKills.size()>MAX_FEED)recentKills.remove(0);}
        broadcast("☠ "+entry);
    }
    public AbstractPlayerCommand getKillFeedCommand(){
        return new AbstractPlayerCommand("killfeed","View recent kills. /killfeed"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                synchronized(recentKills){if(recentKills.isEmpty()){playerRef.sendMessage(Message.raw("[KillFeed] No kills yet."));return;}playerRef.sendMessage(Message.raw("=== Recent Kills ("+recentKills.size()+") ==="));int start=Math.max(0,recentKills.size()-10);for(String k:recentKills.subList(start,recentKills.size()))playerRef.sendMessage(Message.raw("  "+k));}
            }
        };
    }
    public AbstractPlayerCommand getKillCommand(){
        return new AbstractPlayerCommand("registerkill","[Admin/Game] Register a kill. /registerkill <killer> <victim> <weapon>"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String[]args=ctx.getInputString().trim().split("\\s+",3);
                if(args.length<3){playerRef.sendMessage(Message.raw("Usage: /registerkill <killer> <victim> <weapon>"));return;}
                recordKill(args[0],args[1],args[2]);
                playerRef.sendMessage(Message.raw("[KillFeed] Registered."));
            }
        };
    }
}
