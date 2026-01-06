package org.example.roombooking.service;

import io.javalin.http.NotFoundResponse;
import org.example.roombooking.model.Booking;
import org.example.roombooking.model.Room;
import org.example.roombooking.rest.BookingRequest;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class BookingService {


    private List<Booking> bookingList;

    public BookingService() {
        this.bookingList = new ArrayList<>();
    }

    public void createBookingAndAddBooking(BookingRequest req, Room room) {
        Booking booking = new Booking(req, room);
        bookingList.add(booking);
    }

    public List<Booking> getBookingList(){
        return bookingList;
    }

    public void addBooking(Booking booking) {
        bookingList.add(booking);
    }

    public Booking getBookingById(int id) {
        for (Booking booking : bookingList) {
            if (booking.getId() == id) {
                return booking;
            }
        }
        throw new NotFoundResponse();
    }

    public boolean checkDate(String date) {
        try {
            LocalDate.parse(date);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public boolean isBookingOverlapping(BookingRequest req) {
        LocalDate reqDate = LocalDate.parse(req.date());
        return bookingList.stream()
                .filter(b -> b.getDate().equals(reqDate))
                .anyMatch(b ->
                        req.start() < b.getEnd() &&
                                req.end() > b.getStart()
                );
    }
}
