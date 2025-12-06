# Online Ticket Booking System 

## Core Features

- **Event & Show Management** - Browse events and shows
- **Real-time Seat Status** - Live seat availability
- **Distributed Seat Locking** - Redis-based seat locking with TTL
- **Booking Creation** - Atomic booking with pessimistic locking
- **Idempotency** - Prevent duplicate bookings
- **Concurrency Control** - Handle multiple users booking same seats
