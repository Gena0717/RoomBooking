package org.example.roombooking.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import io.javalin.http.BadRequestResponse;
import io.javalin.http.ConflictResponse;
import io.javalin.http.NotFoundResponse;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.example.roombooking.db.MongoDB;
import org.example.roombooking.model.Booking;
import org.example.roombooking.records.AvailabilitySlot;
import org.example.roombooking.records.BookingRequest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for managing room bookings with validation and conflict detection
 */
public class BookingService {

    private final MongoCollection<Booking> collection;

    public BookingService() {
        MongoDB db = MongoDB.getInstance();
        this.collection = db.getBookingCollection();
    }

    /**
     * Validates booking request parameters (time range, date, username)
     */
    public void validateBookingRequest(BookingRequest req) {
        if (req.roomId() == null) throw new BadRequestResponse("roomId should not be null");
        if (req.date() == null) throw new BadRequestResponse("date should not be null");
        if (req.start() == null) throw new BadRequestResponse("start should not be null");
        if (req.end() == null) throw new BadRequestResponse("end should not be null");
        if (req.username() == null || req.username().isBlank()) throw new BadRequestResponse("username should not be null");

        LocalDate bookingDate = parseDate(req.date());
        
        if (req.start() < 8 || req.start() > 17) {
            throw new BadRequestResponse("start time should be in range of 8-17");
        }
        if (req.end() < 8 || req.end() > 18) {
            throw new BadRequestResponse("end time should be in range of 8-18");
        }
        if (req.start() >= req.end()) {
            throw new BadRequestResponse("start time should be less than end time");
        }
        
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        
        if (bookingDate.isBefore(today)) {
            throw new BadRequestResponse("Cannot book in the past");
        }
        if (bookingDate.isEqual(today) && req.end() <= now.getHour()) {
            throw new BadRequestResponse("Booking time has already passed");
        }
    }

    /**
     * Creates a new booking after validation and overlap check
     */
    public Booking createBookingAndAddBooking(BookingRequest req) {
        validateBookingRequest(req);

        if (isBookingOverlapping(req)) {
            throw new ConflictResponse("Room " + req.roomId() + " is already booked between " + req.start() + " and " + req.end());
        }
        Booking booking = new Booking(req);
        collection.insertOne(booking);
        return booking;
    }

    /**
     * Returns all bookings after cleaning up expired ones
     */
    public List<Booking> getBookings(){
        deleteExpiredBookings();
        List<Booking> bookings = new ArrayList<>();
        collection.find().into(bookings);
        return bookings;
    }

    /**
     * Returns bookings filtered by date
     */
    public List<Booking> getBookingsByDate(String date) {
        deleteExpiredBookings();
        LocalDate filterDate = parseDate(date);
        List<Booking> bookings = new ArrayList<>();
        collection.find(Filters.eq("date", filterDate)).into(bookings);
        return bookings;
    }

    /**
     * Returns a booking by id
     */
    public Booking getBookingById(String id) {
        if (!ObjectId.isValid(id)) {
            throw new BadRequestResponse("Invalid booking id");
        }

        Booking booking = collection
                .find(Filters.eq("_id", new ObjectId(id)))
                .first();

        if (booking == null) {
            throw new NotFoundResponse("Booking Not Found");
        }
        return booking;
    }

    /**
     * Checks if a booking request overlaps with existing bookings
     */
    public boolean isBookingOverlapping(BookingRequest req) {
        LocalDate reqDate = parseDate(req.date());
        Bson filter = Filters.and(
                Filters.eq("room_id", req.roomId()),
                Filters.eq("date", reqDate),
                Filters.gt("end", req.start()),
                Filters.lt("start", req.end())
        );
        return collection.find(filter).first() != null;
    }

    /**
     * Calculates available time slots for a room on a specific date (8:00-18:00)
     */
    public List<AvailabilitySlot> getAvailability(String roomId, String date) {
        if (!ObjectId.isValid(roomId)) {
            throw new BadRequestResponse("Invalid room id");
        }
        LocalDate reqDate = parseDate(date);

        List<Booking> bookings = new ArrayList<>();
        collection.find(Filters.and(
                Filters.eq("room_id", roomId),
                Filters.eq("date", reqDate)
        )).sort(Sorts.ascending("start")).into(bookings);

        Byte dayStart = 8;
        Byte dayEnd = 18;
        List<AvailabilitySlot> slots = new ArrayList<>();
        Byte current = dayStart;

        for (Booking booking : bookings) {
            if (booking.getStart() > current) {
                slots.add(new AvailabilitySlot( current, booking.getStart()));
            }
            current = booking.getEnd();
        }

        if (current < dayEnd) {
            slots.add(new AvailabilitySlot( current, dayEnd));
        }

        return slots;
    }

    /**
     * Deletes a booking by ID
     */
    public Booking deleteBooking(String id) {
        if (!ObjectId.isValid(id)) {
            throw new BadRequestResponse("Invalid booking id");
        }
        Booking deleted = collection.findOneAndDelete(Filters.eq("_id", new ObjectId(id)));
        if (deleted == null) {
            throw new NotFoundResponse("Booking Not Found");
        }
        return deleted;
    }

    /**
     * Removes all bookings that have already passed
     */
    public void deleteExpiredBookings() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        collection.deleteMany(
                Filters.or(
                        Filters.lt("date", today),
                        Filters.and(
                                Filters.eq("date", today),
                                Filters.lt("end", now.getHour())
                        )
                )
        );
    }

    /**
     * Parse date string with validation (format: yyyy-MM-dd)
     */
    private LocalDate parseDate(String date) {
        try {
            return LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            throw new BadRequestResponse("date must be valid and in format yyyy-MM-dd");
        }
    }
}
