package org.example.roombooking.db;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.codecs.configuration.CodecRegistries;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;
import org.example.roombooking.model.Booking;
import org.example.roombooking.model.Room;

public final class MongoDB {
    private final MongoClient client;
    private final CodecRegistry registry;

    private MongoDB () {
        ConnectionString cs = new ConnectionString(
                getEnv("MONGO_URI")
        );
        CodecRegistry pojoRegistry = CodecRegistries.fromProviders(
                PojoCodecProvider.builder().automatic(true).build()
        );
        this.registry = CodecRegistries.fromRegistries(
                MongoClientSettings.getDefaultCodecRegistry(),
                pojoRegistry
        );
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(cs)
                .codecRegistry(registry)
                .build();
        this.client = MongoClients.create(settings);
        Runtime.getRuntime().addShutdownHook(new Thread(client::close));
    }

    private static String getEnv(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing environment variable: " + key);
        }
        return value;
    }

    private static class Holder {
        private static final MongoDB INSTANCE = new MongoDB();
    }

    public static MongoDB getInstance() {
        return Holder.INSTANCE;
    }

    public MongoDatabase getDatabase() {
        return this.client.getDatabase("RoomBooking");
    }

    public MongoCollection<Room> getRoomCollection() {
        return getDatabase().getCollection("Room", Room.class);
    }

    public MongoCollection<Booking> getBookingCollection() {
        return getDatabase().getCollection("Booking", Booking.class);
    }
}
