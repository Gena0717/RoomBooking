# Room Booking API

Javalin-based REST API for managing room bookings.

## Getting Started
1) Set MongoDB connection: `export MONGO_URI="mongodb+srv://<user>:<pwd>@cluster..."`
2) Build the project: `mvn clean package`
3) Run the application: `mvn exec:java -Dexec.mainClass="org.example.roombooking.Main"`

Server runs on: http://localhost:7070

## Quick Examples
- Get all rooms: `curl http://localhost:7070/rooms`
- Get room details: `curl http://localhost:7070/rooms/<roomId>`
- Check availability: `curl "http://localhost:7070/rooms/<roomId>/availability?date=2026-01-15"`
- Create a booking:
`curl -X POST http://localhost:7070/bookings` \
  `-H "Content-Type: application/json"` \
  `-d '{"roomId":"<roomId>","username":"Genadij","date":"2026-01-15","start":9,"end":11}'`

- Get bookings (optional `?date=2026-01-15`): `curl "http://localhost:7070/bookings?date=2026-01-15"`
- Delete a booking: `curl -X DELETE http://localhost:7070/bookings/<bookingId>`
