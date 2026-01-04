package hu.mik.prog5.webapp.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "v_booking_revenue")
@Data
public class BookingRevenueView {

    @Id
    @Column(name = "booking_id")
    private Long bookingId;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "total_price")
    private Integer totalPrice;
}
