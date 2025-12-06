package com.example.ticketbooking.services;

import com.example.ticketbooking.dtos.BookingResponse;
import com.example.ticketbooking.dtos.CreateBookingRequest;
import com.example.ticketbooking.dtos.SeatDto;
import com.example.ticketbooking.dtos.ShowDto;
import com.example.ticketbooking.entities.*;
import com.example.ticketbooking.exceptions.ResourceNotFoundException;
import com.example.ticketbooking.exceptions.SeatNotAvailableException;
import com.example.ticketbooking.repositories.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final InventoryService inventoryService;

    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request) {
        // 1. Idempotency Check: Prevent duplicate bookings for the same request
        if (request.getIdempotencyKey() != null) {
            var existingBooking = bookingRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existingBooking.isPresent()) {
                log.info("Duplicate booking request detected with idempotency key: {}",
                        request.getIdempotencyKey());
                return buildBookingResponse(existingBooking.get());
            }
        }

        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() -> new ResourceNotFoundException("Show not found"));

        // Generate a temporary lock owner ID for this request context
        Long lockUserId = System.currentTimeMillis();

        // 2. Distributed Lock (Redis): Fail-fast mechanism
        // We attempt to acquire a distributed lock for all requested seats.
        // If any seat is already locked by another user, this will fail immediately,
        // preventing unnecessary database transactions.
        List<Long> lockedSeatIds = inventoryService.lockSeats(
                request.getShowId(),
                request.getShowSeatIds(),
                lockUserId);

        try {
            // 3. Pessimistic Lock (Database): Data Integrity
            // Once we pass the Redis layer, we acquire a PESSIMISTIC_WRITE lock on the DB
            // rows.
            // This ensures that no other transaction can modify these rows until we commit.
            List<ShowSeat> showSeats = showSeatRepository.findByIdInWithLock(request.getShowSeatIds());

            if (showSeats.size() != request.getShowSeatIds().size()) {
                throw new ResourceNotFoundException("One or more seats not found");
            }

            // 4. Validation: Ensure seats are actually AVAILABLE in the DB
            for (ShowSeat seat : showSeats) {
                if (seat.getStatus() != SeatStatus.AVAILABLE) {
                    throw new SeatNotAvailableException(
                            "Seat " + seat.getSeat().getRowLabel() +
                                    seat.getSeat().getSeatNumber() + " is not available");
                }
            }

            BigDecimal totalAmount = showSeats.stream()
                    .map(ShowSeat::getPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Booking booking = Booking.builder()
                    .customerName(request.getCustomerName())
                    .customerEmail(request.getCustomerEmail())
                    .show(show)
                    .status(BookingStatus.CONFIRMED)
                    .totalAmount(totalAmount)
                    .bookingRef(generateBookingRef())
                    .idempotencyKey(request.getIdempotencyKey())
                    .build();

            booking = bookingRepository.save(booking);

            List<BookingItem> bookingItems = new ArrayList<>();
            for (ShowSeat showSeat : showSeats) {
                BookingItem item = BookingItem.builder()
                        .booking(booking)
                        .showSeat(showSeat)
                        .price(showSeat.getPrice())
                        .build();
                bookingItems.add(item);
            }
            bookingItemRepository.saveAll(bookingItems);

            // 5. Finalize: Update seat status to BOOKED
            showSeatRepository.updateStatusBatch(
                    request.getShowSeatIds(),
                    SeatStatus.AVAILABLE,
                    SeatStatus.BOOKED);

            // 6. Cleanup: Release Redis locks as the DB transaction is now committed
            inventoryService.releaseSeats(request.getShowId(), lockedSeatIds);

            log.info("Booking created successfully: {}", booking.getBookingRef());

            return buildBookingResponse(booking, showSeats);

        } catch (Exception e) {
            // Critical: Release Redis locks if any step fails to avoid deadlocks
            // (though TTL would eventually expire them)
            inventoryService.releaseSeats(request.getShowId(), lockedSeatIds);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        return buildBookingResponse(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        List<Booking> bookings = bookingRepository.findAll();

        return bookings.stream()
                .map(this::buildBookingResponse)
                .collect(Collectors.toList());
    }

    private String generateBookingRef() {
        return "BK" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private BookingResponse buildBookingResponse(Booking booking) {
        List<BookingItem> items = bookingItemRepository.findByBookingId(booking.getId());

        List<SeatDto> seats = items.stream()
                .map(item -> toSeatDto(item.getShowSeat()))
                .collect(Collectors.toList());

        return BookingResponse.builder()
                .bookingId(booking.getId())
                .bookingRef(booking.getBookingRef())
                .customerName(booking.getCustomerName())
                .customerEmail(booking.getCustomerEmail())
                .status(booking.getStatus().name())
                .totalAmount(booking.getTotalAmount())
                .createdAt(booking.getCreatedAt())
                .show(toShowDto(booking.getShow()))
                .seats(seats)
                .build();
    }

    private BookingResponse buildBookingResponse(Booking booking, List<ShowSeat> showSeats) {
        List<SeatDto> seats = showSeats.stream()
                .map(this::toSeatDto)
                .collect(Collectors.toList());

        return BookingResponse.builder()
                .bookingId(booking.getId())
                .bookingRef(booking.getBookingRef())
                .customerName(booking.getCustomerName())
                .customerEmail(booking.getCustomerEmail())
                .status(booking.getStatus().name())
                .totalAmount(booking.getTotalAmount())
                .createdAt(booking.getCreatedAt())
                .show(toShowDto(booking.getShow()))
                .seats(seats)
                .build();
    }

    private ShowDto toShowDto(Show show) {
        return ShowDto.builder()
                .id(show.getId())
                .eventId(show.getEvent().getId())
                .eventTitle(show.getEvent().getTitle())
                .screenId(show.getScreen().getId())
                .screenName(show.getScreen().getName())
                .venueName(show.getScreen().getVenue().getName())
                .venueCity(show.getScreen().getVenue().getCity())
                .startTime(show.getStartTime())
                .endTime(show.getEndTime())
                .basePrice(show.getBasePrice())
                .status(show.getStatus().name())
                .build();
    }

    private SeatDto toSeatDto(ShowSeat showSeat) {
        return SeatDto.builder()
                .seatId(showSeat.getSeat().getId())
                .showSeatId(showSeat.getId())
                .rowLabel(showSeat.getSeat().getRowLabel())
                .seatNumber(showSeat.getSeat().getSeatNumber())
                .seatType(showSeat.getSeat().getSeatType().name())
                .status(showSeat.getStatus().name())
                .price(showSeat.getPrice())
                .build();
    }
}
