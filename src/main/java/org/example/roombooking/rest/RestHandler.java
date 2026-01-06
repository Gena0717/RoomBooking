package org.example.roombooking.rest;

import io.javalin.Javalin;
import io.javalin.validation.BodyValidator;
import io.javalin.json.JavalinJackson;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.roombooking.model.Booking;
import org.example.roombooking.model.Room;
import org.example.roombooking.service.BookingService;
import org.example.roombooking.service.RoomService;


public class RestHandler {

    public RestHandler() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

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
            Room body = ctx.bodyAsClass(Room.class);
            ctx.status(200).json(body);
        });

        app.get("/rooms/{id}", ctx -> {
            int id = ctx.pathParamAsClass("id", Integer.class).get();
            ctx.status(200).json(roomService.getRoomById(id));
        });

        app.post("/bookings", ctx -> {
            BodyValidator<BookingRequest> bookingRequest = ctx.bodyValidator(BookingRequest.class);
            bookingRequest.check((body) -> body.roomId() != null, "roomId should not be null" );
            bookingRequest.check((body) -> body.date() != null, "date should not be null" );
            bookingRequest.check((body) -> body.start() != null, "start should not be null" );
            bookingRequest.check((body) -> body.end() != null, "end should not be null" );
            bookingRequest.check((body) -> body.username() != null && !body.username().isBlank(), "username should not be null" );
            bookingRequest.check((body) -> body.start() != null && body.end() != null && body.start() < body.end(), "start time should be less than end time." );
            bookingRequest.check((body) -> body.start() != null && 8 <= body.start() && body.start() <= 17 , "start time should be in range of 8-17" );
            bookingRequest.check((body) -> body.end() != null && 8 <= body.end() && body.end() <= 18 , "end time should be in range of 8-18." );
            bookingRequest.check((body) -> body.date() != null && bookingService.checkDate(body.date()) , "date must be valid and in format yyyy-MM-dd");

            BookingRequest req = bookingRequest.get();
            Room room = roomService.getRoomById(req.roomId());

            if (room == null) {
                ctx.status(404).result("Room not found");
                return;
            }

            if (bookingService.isBookingOverlapping(req)) {
                ctx.status(409).result("Room already booked in this time range");
                return;
            }

            bookingService.createBookingAndAddBooking(req, room);

            //get room

            //check if there are duplicate bookings for room (409)

            //create booking object class

            //add booking object to array
            ctx.status(200).json(bookingRequest.get());
        });

        app.get("/bookings", ctx -> {
            ctx.status(200).json(bookingService.getBookingList());
        });

        app.get("/bookings/{id}", ctx -> {
            int id = ctx.pathParamAsClass("id", Integer.class).get();
            ctx.status(200).json(bookingService.getBookingById(id));
        });

        app.delete("/bookings/{id}", ctx -> {
            ctx.status(200).result("Cancel a booking");
        });


    }
}
