package us.noksdev.auth.profile.tasks;

import net.md_5.bungee.api.connection.ProxiedPlayer;
import us.noksdev.auth.profile.Profile;

public class ServerConnectTask implements Runnable {

    private ProxiedPlayer player;
    private String server;

    public ServerConnectTask(ProxiedPlayer player, String server) {
        this.player = player;
        this.server = server;
    }

    @Override
    public void run() {
        Profile profile = Profile.getByUuid(this.player.getUniqueId());

        if(profile == null) {
            return;
        }

        profile.setCurrentServer(server);
        profile.save();
    }
}
