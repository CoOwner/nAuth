package us.noksdev.auth.profile;

import static com.mongodb.client.model.Filters.eq;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.bson.Document;

import com.mongodb.client.model.UpdateOptions;

import net.md_5.bungee.api.connection.ProxiedPlayer;
import us.noksdev.auth.nAuth;

public class Profile {

	private static Set<Profile> profiles = new HashSet<>();
	private static nAuth main = nAuth.getInstance();

	private UUID uuid;
	private List<String> addresses;
	private String address;

	private String name;

	private String confirmationId;
	private boolean registered;
	private String email;

	private String currentServer;
	private String lastServer;
	private boolean online;
	private long lastSeen;

	private String country;

	public UUID getUuid() {
		return this.uuid;
	}

	public List<String> getAddresses() {
		return this.addresses;
	}

	public String getAddress() {
		return this.address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getConfirmationId() {
		return this.confirmationId;
	}

	public void setConfirmationId(String confirmationId) {
		this.confirmationId = confirmationId;
	}

	public boolean isRegistered() {
		return this.registered;
	}

	public void setRegistered(boolean registered) {
		this.registered = registered;
	}

	public String getEmail() {
		return this.email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getCurrentServer() {
		return this.currentServer;
	}

	public void setCurrentServer(String currentServer) {
		this.currentServer = currentServer;
	}

	public String getLastServer() {
		return this.lastServer;
	}

	public void setLastServer(String lastServer) {
		this.lastServer = lastServer;
	}

	public boolean isOnline() {
		return this.online;
	}

	public void setOnline(boolean online) {
		this.online = online;
	}

	public long getLastSeen() {
		return this.lastSeen;
	}

	public void setLastSeen(long lastSeen) {
		this.lastSeen = lastSeen;
	}

	public String getCountry() {
		return this.country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public Profile(UUID uuid, boolean cache) {
		this.uuid = uuid;
		this.addresses = new ArrayList<>();
		this.online = false;

		load();

		if (cache) {
			profiles.add(this);
		}
	}

	public void load() {
		Document document = (Document) main.getAuthDatabase().getProfiles().find(eq("uuid", uuid.toString())).first();

		if (document != null) {
			if (document.containsKey("registered")) {
				registered = document.getBoolean("registered");
			}

			if (document.containsKey("confirmationId") && !registered) {
				confirmationId = document.getString("confirmationId");
			}

			if (document.containsKey("email") && !registered) {
				email = document.getString("email");
			}

			if (document.containsKey("country")) {
				country = document.getString("country");
			}

			if (document.containsKey("currentServer")) {
				currentServer = document.getString("currentServer");
			}

			if (document.containsKey("lastServer")) {
				lastServer = document.getString("lastServer");
			}

			if (document.containsKey("online")) {
				online = document.getBoolean("online");
			}

			if (document.containsKey("lastSeen")) {
				lastSeen = document.getLong("lastSeen");
			}

			if (document.containsKey("ip")) {
				address = document.getString("ip");
			}

			if (document.containsKey("recentName")) {
				name = document.getString("recentName");
			}

			if (document.containsKey("ips")) {
				List<String> addressList = new ArrayList<>();
				for (String string : document.get("ips").toString().replace("[", "").replace("]", "").replace(" ", "")
						.split(",")) {
					if (!string.isEmpty()) {
						addressList.add(string);
					}
				}
				addresses.addAll(addressList);
			}
		}
	}

	public void save() {
		Document document = new Document();

		if (confirmationId != null) {
			if (!registered) {
				document.put("confirmationId", confirmationId);
			}
		}

		if (registered) {
			document.put("registered", registered);
		}

		if (!(registered)) {
			document.put("email", email);
		}

		document.put("uuid", uuid.toString());
		document.put("online", online);
		document.put("lastSeen", lastSeen);

		if (country != null) {
			document.put("country", country);
		}

		if (lastServer != null) {
			document.put("lastServer", lastServer);
		}

		if (currentServer != null) {
			document.put("currentServer", currentServer);
		}

		if (address != null) {
			document.put("ip", address);
		}

		if (!addresses.isEmpty()) {
			document.put("ips", addresses);
		}

		if (name != null) {
			document.put("recentName", name);
			document.put("recentNameLowercase", name.toLowerCase());
			document.put("recentNameLength", name.length());
		}

		main.getAuthDatabase().getProfiles().replaceOne(eq("uuid", uuid.toString()), document, new UpdateOptions().upsert(true));
	}

	private static Profile getByPlayer(ProxiedPlayer player) {
		for (Profile profile : profiles) {
			if (profile.getUuid().equals(player.getUniqueId())) {
				return profile;
			}
		}
		return new Profile(player.getUniqueId(), true);
	}

	public static Profile getByUuid(UUID uuid) {
		ProxiedPlayer player = main.getProxy().getPlayer(uuid);
		if (player != null) {
			return getByPlayer(player);
		}

		return new Profile(uuid, false);
	}

	public static Set<Profile> getProfiles() {
		return profiles;
	}
}
