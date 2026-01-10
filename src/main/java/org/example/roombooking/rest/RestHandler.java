package org.example.roombooking.rest;

import io.javalin.Javalin;
import io.javalin.validation.BodyValidator;
import io.javalin.json.JavalinJackson;
import org.example.roombooking.model.Booking;
import org.example.roombooking.model.Room;
import org.example.roombooking.service.BookingService;
import org.example.roombooking.service.RoomService;


public class RestHandler {

    public RestHandler() {
        Javalin app = Javalin.create(config -> {
            config.jsonMapper(new JavalinJackson());
        }).start(7070);

        RoomService roomService = new RoomService();
        BookingService bookingService = new BookingService();

        app.get("/", ctx -> {
            ctx.status(200).result("Hello Gena");
        });

        app.get("/rooms", ctx -> {
            ctx.status(200).json(roomService.getAllRooms());
        });

        app.post("/rooms", ctx -> {
            BodyValidator<RoomRequest> roomRequest = ctx.bodyValidator(RoomRequest.class);
            roomRequest.check((body) -> body.name() != null, "name should not be null");
            roomRequest.check((body) -> body.capacity() > 0 , "capacity should be greater than 0");
            RoomRequest req = roomRequest.get();

            Room createdRoom = roomService.createRoomAndAddRoom(req);

            ctx.status(201).json(createdRoom);
        });

        app.get("/rooms/{id}", ctx -> {
            int id = ctx.pathParamAsClass("id", Integer.class).get();
            ctx.status(200).json(roomService.getRoomById(id));
        });

        app.post("/bookings", ctx -> {
            BookingRequest req = ctx.bodyAsClass(BookingRequest.class);
            roomService.getRoomById(req.roomId());
            Booking createdBooking = bookingService.createBookingAndAddBooking(req);
            ctx.status(201).json(createdBooking);
        });

        app.get("/bookings", ctx -> {
            ctx.status(200).json(bookingService.getAllBookings());
        });

        app.get("/bookings/{id}", ctx -> {
            int id = ctx.pathParamAsClass("id", Integer.class).get();
            ctx.status(200).json(bookingService.getBookingById(id));
        });

        app.delete("/bookings/{id}", ctx -> {
            String id = ctx.pathParamAsClass("id", String.class).get();
            ctx.status(200).json(bookingService.deleteBooking(id));
        });

    }
}
