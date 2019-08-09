package us.noksdev.auth.profile.tasks;

import net.md_5.bungee.api.connection.ProxiedPlayer;
import us.noksdev.auth.nAuth;
import us.noksdev.auth.profile.Profile;

public class LoadPlayerTask implements Runnable {

    private ProxiedPlayer player;

    public LoadPlayerTask(ProxiedPlayer player) {
        this.player = player;
    }

    @Override
    public void run() {
        Profile profile = new Profile(player.getUniqueId(), true);

        profile.setAddress(player.getAddress().getAddress().getHostAddress());

        if (!(profile.getAddresses().contains(profile.getAddress()))) {
            profile.getAddresses().add(profile.getAddress());
        }

        profile.setOnline(true);
        profile.setCountry(nAuth.getInstance().getLookupService().getLocation(profile.getAddress()).countryCode);

        if (profile.getName() == null) {
            profile.setName(player.getName());
        }

        profile.save();
    }
}
