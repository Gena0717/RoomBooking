package org.example.roombooking.rest;

import io.javalin.Javalin;
import io.javalin.validation.BodyValidator;
import io.javalin.json.JavalinJackson;
import org.example.roombooking.model.Booking;
import org.example.roombooking.model.Room;
import org.example.roombooking.records.BookingRequest;
import org.example.roombooking.records.RoomRequest;
import org.example.roombooking.service.BookingService;
import org.example.roombooking.service.RoomService;

/**
 * REST API handler that configures and manages all HTTP endpoints
 */
public class RestHandler {

    /**
     * Initializes Javalin server on port 7070 and configures all routes
     */
    public RestHandler() {
        Javalin app = Javalin.create(config -> {
            config.jsonMapper(new JavalinJackson());
        }).start(7070);

        RoomService roomService = new RoomService();
        BookingService bookingService = new BookingService();

        // Health check endpoint
        app.get("/", ctx -> {
            ctx.status(200).result("Room Booking API is running...");
        });

        // Get all rooms
        app.get("/rooms", ctx -> {
            ctx.status(200).json(roomService.getRooms());
        });

        // Create a new room
        app.post("/rooms", ctx -> {
            BodyValidator<RoomRequest> roomRequest = ctx.bodyValidator(RoomRequest.class);
            roomRequest.check((body) -> body.name() != null, "name should not be null");
            roomRequest.check((body) -> body.capacity() > 0 , "capacity should be greater than 0");
            RoomRequest req = roomRequest.get();

            Room createdRoom = roomService.createRoomAndAddRoom(req);

            ctx.status(201).json(createdRoom);
        });

        // Check room availability for a specific date
        app.get("/rooms/{id}/availability", ctx -> {
            String id = ctx.pathParamAsClass("id", String.class).get();
            String date = ctx.queryParam("date");
            if (date == null) {
                throw new io.javalin.http.BadRequestResponse("date query param is required");
            }
            roomService.getRoomById(id);
            ctx.status(200).json(bookingService.getAvailability(id, date));
        });

        // Get room by ID
        app.get("/rooms/{id}", ctx -> {
            String id = ctx.pathParamAsClass("id", String.class).get();
            ctx.status(200).json(roomService.getRoomById(id));
        });

        // Create a new booking
        app.post("/bookings", ctx -> {
            BookingRequest req = ctx.bodyAsClass(BookingRequest.class);
            roomService.getRoomById(req.roomId());
            Booking createdBooking = bookingService.createBookingAndAddBooking(req);
            ctx.status(201).json(createdBooking);
        });

        // Get all bookings or by date if date parameter is provided
        app.get("/bookings", ctx -> {
            String date = ctx.queryParam("date");
            if (date != null) {
                ctx.status(200).json(bookingService.getBookingsByDate(date));
            } else {
                ctx.status(200).json(bookingService.getBookings());
            }
        });

        // Get booking by ID
        app.get("/bookings/{id}", ctx -> {
            String id = ctx.pathParamAsClass("id", String.class).get();
            ctx.status(200).json(bookingService.getBookingById(id));
        });

        // Delete a booking by ID
        app.delete("/bookings/{id}", ctx -> {
            String id = ctx.pathParamAsClass("id", String.class).get();
            ctx.status(200).json(bookingService.deleteBooking(id));
        });
    }
}
