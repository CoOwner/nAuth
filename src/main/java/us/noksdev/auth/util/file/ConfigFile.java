package us.noksdev.auth.util.file;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.google.common.io.ByteStreams;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;

public class ConfigFile {

	private File file;
	private Configuration configuration;

	public File getFile() {
		return this.file;
	}

	public Configuration getConfiguration() {
		return this.configuration;
	}

	public ConfigFile(Plugin plugin, String name) {
		File folder = plugin.getDataFolder();

		if (!folder.exists()) folder.mkdir();
		file = new File(folder, name + ".yml");
		try {
			if (!file.exists()) {
				file.createNewFile();
				try (InputStream in = plugin.getResourceAsStream(name + ".yml");
					OutputStream out = new FileOutputStream(file)) {
					ByteStreams.copy(in, out);
				}
			}
			configuration = ConfigurationProvider.getProvider(YamlConfiguration.class).load(file);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public double getDouble(String path) {
		if (configuration.contains(path)) {
			return configuration.getDouble(path);
		}
		return 0;
	}

	public int getInt(String path) {
		if (configuration.contains(path)) {
			return configuration.getInt(path);
		}
		return 0;
	}

	public boolean getBoolean(String path) {
		if (configuration.contains(path)) {
			return configuration.getBoolean(path);
		}
		return false;
	}

	public String getString(String path) {
		if (configuration.contains(path)) {
			return ChatColor.translateAlternateColorCodes('&', configuration.getString(path));
		}
		return "ERROR: STRING NOT FOUND";
	}

	public String getString(String path, String callback, boolean colorize) {
		if (configuration.contains(path)) {
			if (colorize) {
				return ChatColor.translateAlternateColorCodes('&', configuration.getString(path));
			} else {
				return configuration.getString(path);
			}
		}
		return callback;
	}

	public List<String> getReversedStringList(String path) {
		List<String> list = getStringList(path);
		if (list != null) {
			int size = list.size();
			List<String> toReturn = new ArrayList<>();
			for (int i = size - 1; i >= 0; i--) {
				toReturn.add(list.get(i));
			}
			return toReturn;
		}
		return Arrays.asList("ERROR: STRING LIST NOT FOUND!");
	}

	public List<String> getStringList(String path) {
		if (configuration.contains(path)) {
			ArrayList<String> strings = new ArrayList<>();
			for (String string : configuration.getStringList(path)) {
				strings.add(ChatColor.translateAlternateColorCodes('&', string));
			}
			return strings;
		}
		return Arrays.asList("ERROR: STRING LIST NOT FOUND!");
	}

	public List<String> getStringListOrDefault(String path, List<String> toReturn) {
		if (configuration.contains(path)) {
			ArrayList<String> strings = new ArrayList<>();
			for (String string : configuration.getStringList(path)) {
				strings.add(ChatColor.translateAlternateColorCodes('&', string));
			}
			return strings;
		}
		return toReturn;
	}
}
