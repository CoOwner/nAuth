package us.noksdev.auth.profile.command;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import us.noksdev.auth.nAuth;
import us.noksdev.auth.profile.Profile;
import us.noksdev.auth.profile.tasks.SendEmailTask;
import us.noksdev.auth.util.DateUtil;

import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;

import java.util.*;

public class ProfileRegisterCommand extends Command {

    private Map<UUID, Long> cooldown = new HashMap<>();

    public ProfileRegisterCommand() {
        super("register");
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(!(sender instanceof ProxiedPlayer)) {
            return;
        }

        ProxiedPlayer player = (ProxiedPlayer) sender;

        Profile profile = Profile.getByUuid(player.getUniqueId());

        if (cooldown.containsKey(player.getUniqueId())) {
            long timeLeft = (cooldown.get(player.getUniqueId() ) - System.currentTimeMillis());
            if (timeLeft >= 0) {
                player.sendMessage(ChatColor.RED + "You must wait " + DateUtil.readableTime(timeLeft) + "before attempting to register again.");
                return;
            }
        }

        profile.load();

        if (profile.isRegistered()) {
            player.sendMessage(ChatColor.RED + "You're already registered.");
            return;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.RED + "Usage: /register <email>");
            return;
        }

        String email = StringUtils.join(args);

        if (!(isValidEmailAddress(email))) {
            player.sendMessage(ChatColor.RED + "Please specify a valid email address.");
            return;
        }

        cooldown.put(player.getUniqueId(), System.currentTimeMillis() + (120000) + 999);

        profile.setConfirmationId(RandomStringUtils.randomAlphanumeric(16));
        profile.setEmail(email);
        profile.save();

        nAuth.getInstance().getProxy().getScheduler().runAsync(nAuth.getInstance(), new SendEmailTask(email, profile.getConfirmationId(), profile));
        player.sendMessage(ChatColor.DARK_PURPLE + "Please check your email at " + ChatColor.LIGHT_PURPLE + email + ChatColor.DARK_PURPLE + " to complete your registration.");
    }

    private boolean isValidEmailAddress(String email) {
        String ePattern = "^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@((\\[[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}\\])|(([a-zA-Z\\-0-9]+\\.)+[a-zA-Z]{2,}))$";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(ePattern);
        java.util.regex.Matcher m = p.matcher(email);
        return m.matches();
    }
}
