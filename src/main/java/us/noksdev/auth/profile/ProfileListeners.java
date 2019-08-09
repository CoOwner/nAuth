package us.noksdev.auth.profile;

import net.md_5.bungee.api.event.*;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import us.noksdev.auth.nAuth;
import us.noksdev.auth.profile.tasks.LoadPlayerTask;
import us.noksdev.auth.profile.tasks.RemovePlayerTask;
import us.noksdev.auth.profile.tasks.ServerConnectTask;
import us.noksdev.auth.profile.tasks.ServerDisconnectTask;

public class ProfileListeners implements Listener {

    @EventHandler
    public void onAysncPlayerPostLoginEvent(PostLoginEvent event) {
        nAuth.getInstance().getProxy().getScheduler().runAsync(nAuth.getInstance(), new LoadPlayerTask(event.getPlayer()));
    }

    @EventHandler
    public void onPlayerDisconnectEvent(PlayerDisconnectEvent event) {
        nAuth.getInstance().getProxy().getScheduler().runAsync(nAuth.getInstance(), new RemovePlayerTask(event.getPlayer()));
    }

    @EventHandler
    public void onServerConnectEvent(ServerConnectedEvent event) {
        nAuth.getInstance().getProxy().getScheduler().runAsync(nAuth.getInstance(), new ServerConnectTask(event.getPlayer(), event.getServer().getInfo().getName()));
    }

    @EventHandler
    public void onServerDisconnectEvent(ServerDisconnectEvent event) {
        nAuth.getInstance().getProxy().getScheduler().runAsync(nAuth.getInstance(), new ServerDisconnectTask(event.getPlayer(), event.getTarget().getName()));
    }
}
