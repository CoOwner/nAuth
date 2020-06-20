package us.noksdev.auth;

import java.io.File;

import com.maxmind.geoip.LookupService;

import net.md_5.bungee.api.plugin.Plugin;
import us.noksdev.auth.profile.ProfileListeners;
import us.noksdev.auth.profile.command.ProfileRegisterCommand;
import us.noksdev.auth.util.database.AuthDatabase;
import us.noksdev.auth.util.file.ConfigFile;

public class nAuth extends Plugin {

	private static nAuth instance;
	private ConfigFile configFile;

	private AuthDatabase authDatabase;
	private LookupService lookupService;

	public static nAuth getInstance() {
		return instance;
	}

	public ConfigFile getConfigFile() {
		return this.configFile;
	}

	public AuthDatabase getAuthDatabase() {
		return this.authDatabase;
	}

	public LookupService getLookupService() {
		return this.lookupService;
	}

	@Override
	public void onEnable() {
		instance = this;

		configFile = new ConfigFile(this, "config");
		authDatabase = new AuthDatabase(this);

		File file = new File(this.getDataFolder(), "geo.dat");

		try {
			this.lookupService = new LookupService(file, LookupService.GEOIP_CHECK_CACHE);
		} catch (Exception ex) {
		}

		setupListeners();
		setupCommands();
	}

	@Override
	public void onDisable() {
		if (this.lookupService != null) {
			this.lookupService.close();
		}
	}

	private void setupListeners() {
		this.getProxy().getPluginManager().registerListener(this, new ProfileListeners());
	}

	private void setupCommands() {
		 this.getProxy().getPluginManager().registerCommand(this, new ProfileRegisterCommand());
	}
}
