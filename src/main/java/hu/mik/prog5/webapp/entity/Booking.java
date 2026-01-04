package hu.mik.prog5.webapp.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(
        name = "booking",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_sitter_start_time",
                columnNames = {"sitter_id", "start_time"}
        )
)
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // sok foglalás - egy gazda
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private Owner owner;

    // sok foglalás - egy sitter
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "sitter_id", nullable = false)
    private Sitter sitter;

    // sok foglalás - egy kutya
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "dog_id", nullable = false)
    private Dog dog;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;   // :00 vagy :30

    @Column(name = "duration_slots", nullable = false)
    private Integer durationSlots;     // 1 = 30 perc

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private BookingStatus status;

    @Column(name = "price_per_half_hour", nullable = false)
    private Integer pricePerHalfHour;

    @Column(name = "total_price", nullable = false)
    private Integer totalPrice;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
