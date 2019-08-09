package us.noksdev.auth.profile.tasks;

import net.md_5.bungee.api.connection.ProxiedPlayer;
import us.noksdev.auth.profile.Profile;

public class RemovePlayerTask implements Runnable {

    private ProxiedPlayer player;

    public RemovePlayerTask(ProxiedPlayer player) {
        this.player = player;
    }

    @Override
    public void run() {
        Profile profile = Profile.getByUuid(player.getUniqueId());

        if (profile != null) {
            profile.setOnline(false);
            profile.setLastSeen(System.currentTimeMillis());
            profile.save();
            Profile.getProfiles().remove(profile);
        }
    }
}

