package us.noksdev.auth.util.database;

import java.util.Arrays;

import org.bson.Document;

import com.mongodb.MongoClient;
import com.mongodb.MongoCredential;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import us.noksdev.auth.nAuth;

public class AuthDatabase {

	private final MongoClient client;
	private final MongoDatabase database;
	private final MongoCollection<Document> profiles;

	public MongoClient getClient() {
		return this.client;
	}

	public MongoDatabase getDatabase() {
		return this.database;
	}

	public MongoCollection<Document> getProfiles() {
		return this.profiles;
	}

	public AuthDatabase(nAuth main) {
		if (main.getConfigFile().getBoolean("DATABASE.MONGO.AUTHENTICATION.ENABLED")) {
			client = new MongoClient(new ServerAddress(main.getConfigFile().getString("DATABASE.MONGO.HOST"), main.getConfigFile().getInt("DATABASE.MONGO.PORT")), Arrays.asList(MongoCredential.createCredential(main.getConfigFile().getString("DATABASE.MONGO.AUTHENTICATION.USER"), main.getConfigFile().getString("DATABASE.MONGO.AUTHENTICATION.DATABASE"), main.getConfigFile().getString("DATABASE.MONGO.AUTHENTICATION.PASSWORD").toCharArray())));
		} else {
			client = new MongoClient(new ServerAddress(main.getConfigFile().getString("DATABASE.MONGO.HOST"), main.getConfigFile().getInt("DATABASE.MONGO.PORT")));
		}
		database = client.getDatabase("auth");
		profiles = database.getCollection("profiles");
	}
}
