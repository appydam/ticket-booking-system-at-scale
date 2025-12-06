package com.example.ticketbooking.repositories;

import com.example.ticketbooking.entities.SeatStatus;
import com.example.ticketbooking.entities.ShowSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

        @Query("SELECT ss FROM ShowSeat ss " +
                        "JOIN FETCH ss.seat s " +
                        "WHERE ss.show.id = :showId " +
                        "ORDER BY s.rowLabel, s.seatNumber")
        List<ShowSeat> findByShowIdWithSeat(@Param("showId") Long showId);

        // Acquires a PESSIMISTIC_WRITE lock on the selected rows.
        // This prevents other transactions from reading or writing to these rows
        // until the current transaction commits or rolls back.
        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("SELECT ss FROM ShowSeat ss WHERE ss.id IN :ids")
        List<ShowSeat> findByIdInWithLock(@Param("ids") List<Long> ids);

        @Modifying
        @Query("UPDATE ShowSeat ss SET ss.status = :newStatus " +
                        "WHERE ss.id IN :ids AND ss.status = :currentStatus")
        int updateStatusBatch(
                        @Param("ids") List<Long> ids,
                        @Param("currentStatus") SeatStatus currentStatus,
                        @Param("newStatus") SeatStatus newStatus);

        @Modifying
        @Query("UPDATE ShowSeat ss SET ss.status = :status, ss.lockExpiresAt = :expiresAt " +
                        "WHERE ss.id IN :ids")
        void updateStatusAndLockExpiry(
                        @Param("ids") List<Long> ids,
                        @Param("status") SeatStatus status,
                        @Param("expiresAt") LocalDateTime expiresAt);

        @Query("SELECT ss FROM ShowSeat ss WHERE ss.lockExpiresAt < :now AND ss.status = :status")
        List<ShowSeat> findExpiredLocks(
                        @Param("now") LocalDateTime now,
                        @Param("status") SeatStatus status);
}
