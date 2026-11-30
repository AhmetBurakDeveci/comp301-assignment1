package edu.yeditepe.comp301.vehicle.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "service_appointments")
@NamedQueries({
        @NamedQuery(
                name = "ServiceAppointment.findByVehicleIdOrderByDate",
                query = "SELECT a FROM ServiceAppointment a WHERE a.vehicle.id = :vehicleId ORDER BY a.appointmentDate ASC"
        ),
        @NamedQuery(
                name = "ServiceAppointment.calculateTotalEstimatedByCustomerId",
                query = "SELECT COALESCE(SUM(a.estimatedTotal), 0) FROM ServiceAppointment a WHERE a.customer.id = :customerId"
        )
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceAppointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private LocalDate appointmentDate;

    private String status;

    private BigDecimal estimatedTotal;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @OneToMany(mappedBy = "appointment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<AppointmentItem> items = new ArrayList<>();

    public void addItem(AppointmentItem item) {
        items.add(item);
        item.setAppointment(this);
    }
}