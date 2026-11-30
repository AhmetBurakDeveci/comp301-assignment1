package edu.yeditepe.comp301.vehicle.repository;

import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ServiceAppointmentRepository extends JpaRepository<ServiceAppointment, Long> {

    // A. JPQL: Belirli bir müşteriye ait tüm randevuları getir
    @Query("SELECT a FROM ServiceAppointment a WHERE a.customer.id = :customerId")
    List<ServiceAppointment> findAppointmentsByCustomerId(@Param("customerId") Long customerId);

    // B. Named Query: Belirli bir araca ait randevuları tarihe göre sıralı getir
    @Query(name = "ServiceAppointment.findByVehicleIdOrderByDate")
    List<ServiceAppointment> findAppointmentsByVehicleId(@Param("vehicleId") Long vehicleId);

    // C. Named Query: Müşterinin randevularının toplam tahmini tutarını hesapla
    @Query(name = "ServiceAppointment.calculateTotalEstimatedByCustomerId")
    BigDecimal calculateTotalEstimatedByCustomerId(@Param("customerId") Long customerId);

    // D. JPQL: Belirli bir statüye sahip ve belirtilen tarihten sonraki randevuları getir
    @Query("SELECT a FROM ServiceAppointment a WHERE a.status = :status AND a.appointmentDate > :date")
    List<ServiceAppointment> findByStatusAndDateAfter(@Param("status") String status, @Param("date") LocalDate date);
}