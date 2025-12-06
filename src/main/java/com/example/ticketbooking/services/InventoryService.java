package com.example.ticketbooking.services;

import com.example.ticketbooking.dtos.SeatDto;
import com.example.ticketbooking.entities.Show;
import com.example.ticketbooking.entities.ShowSeat;
import com.example.ticketbooking.exceptions.ResourceNotFoundException;
import com.example.ticketbooking.exceptions.SeatNotAvailableException;
import com.example.ticketbooking.repositories.ShowRepository;
import com.example.ticketbooking.repositories.ShowSeatRepository;
import com.example.ticketbooking.utils.RedisLockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final RedisLockService redisLockService;

    @Transactional(readOnly = true)
    @Cacheable(value = "seatMap", key = "#showId")
    public List<SeatDto> getSeatMapForShow(Long showId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with id: " + showId));

        List<ShowSeat> showSeats = showSeatRepository.findByShowIdWithSeat(showId);

        return showSeats.stream()
                .map(this::toSeatDto)
                .collect(Collectors.toList());
    }

    /**
     * Attempts to acquire distributed locks for a list of seats.
     * Implements an "All-or-Nothing" strategy:
     * - If ALL seats can be locked, returns the list of locked IDs.
     * - If ANY seat cannot be locked, releases ALL previously acquired locks and
     * throws exception.
     */
    @Transactional
    public List<Long> lockSeats(Long showId, List<Long> showSeatIds, Long userId) {
        List<Long> lockedSeats = new ArrayList<>();

        try {
            for (Long showSeatId : showSeatIds) {
                // Atomic SETNX operation in Redis
                boolean locked = redisLockService.tryLock(showId, showSeatId, userId);

                if (!locked) {
                    log.warn("Failed to lock seat {} for show {}", showSeatId, showId);
                    // Rollback: Release all locks acquired so far in this transaction
                    releaseSeats(showId, lockedSeats);
                    throw new SeatNotAvailableException("One or more seats are not available");
                }

                lockedSeats.add(showSeatId);
            }

            log.info("Successfully locked {} seats for show {} and user {}",
                    lockedSeats.size(), showId, userId);

            return lockedSeats;

        } catch (Exception e) {
            // Safety net: Ensure no dangling locks remain on error
            releaseSeats(showId, lockedSeats);
            throw e;
        }
    }

    /**
     * Release seat locks
     */
    public void releaseSeats(Long showId, List<Long> showSeatIds) {
        for (Long showSeatId : showSeatIds) {
            redisLockService.releaseLock(showId, showSeatId);
        }
        log.info("Released {} seat locks for show {}", showSeatIds.size(), showId);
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
