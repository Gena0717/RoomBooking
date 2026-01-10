package org.example.roombooking.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import io.javalin.http.BadRequestResponse;
import io.javalin.http.ConflictResponse;
import io.javalin.http.NotFoundResponse;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.example.roombooking.db.MongoDB;
import org.example.roombooking.model.Booking;
import org.example.roombooking.rest.BookingRequest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class BookingService {

    private final MongoDB db;
    private final MongoCollection<Booking> collection;

    public BookingService() {
        this.db = MongoDB.getInstance();
        this.collection = db.getBookingCollection();
    }

    public void validateBookingRequest(BookingRequest req) {
        if (req.roomId() == null) throw new BadRequestResponse("roomId should not be null");
        if (req.date() == null) throw new BadRequestResponse("date should not be null");
        if (req.start() == null) throw new BadRequestResponse("start should not be null");
        if (req.end() == null) throw new BadRequestResponse("end should not be null");
        if (req.username() == null || req.username().isBlank()) throw new BadRequestResponse("username should not be null");

        LocalDate bookingDate;
        try {
            bookingDate = LocalDate.parse(req.date());
        } catch (DateTimeParseException e) {
            throw new BadRequestResponse("date must be valid and in format yyyy-MM-dd");
        }
        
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

    public Booking createBookingAndAddBooking(BookingRequest req) {
        validateBookingRequest(req);

        if (isBookingOverlapping(req)) {
            throw new ConflictResponse("Room " + req.roomId() + "is already booked between " + req.start() + " and " + req.end());
        }
        Booking booking = new Booking(req);
        collection.insertOne(booking);
        return booking;
    }

    public List<Booking> getAllBookings(){
        deleteExpiredBookings();
        List<Booking> bookings = new ArrayList<>();
        collection.find().into(bookings);
        return bookings;
    }

    public Booking getBookingById(int id) {
        for (Booking booking : bookingList) {
            if (booking.getId() == id) {
                return booking;
            }
        }
        throw new NotFoundResponse();
    }

    public boolean isBookingOverlapping(BookingRequest req) {
        LocalDate reqDate = LocalDate.parse(req.date());
        Bson filter = Filters.and(
                Filters.eq("room_id", req.roomId()),
                Filters.eq("date", reqDate),
                Filters.gt("end", req.start()),
                Filters.lt("start", req.end())
        );
        return collection.find(filter).first() != null;
    }

    public Booking deleteBooking(String id) {
        if (!ObjectId.isValid(id)) {
            throw new BadRequestResponse("Invalid booking id");
        }
        Booking deleted = collection.findOneAndDelete(Filters.eq("_id", new ObjectId(id)));
        if (deleted == null) {
            throw new NotFoundResponse("Booking not found");
        }
        return deleted;
    }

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

}
