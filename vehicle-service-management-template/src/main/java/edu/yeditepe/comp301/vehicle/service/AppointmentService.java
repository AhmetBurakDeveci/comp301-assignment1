package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.dto.AvailabilityResponse;
import edu.yeditepe.comp301.vehicle.dto.PartResponse;
import edu.yeditepe.comp301.vehicle.entity.AppointmentItem;
import edu.yeditepe.comp301.vehicle.entity.Customer;
import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;
import edu.yeditepe.comp301.vehicle.entity.Vehicle;
import edu.yeditepe.comp301.vehicle.exception.InsufficientStockException;
import edu.yeditepe.comp301.vehicle.exception.ResourceNotFoundException;
import edu.yeditepe.comp301.vehicle.repository.CustomerRepository;
import edu.yeditepe.comp301.vehicle.repository.ServiceAppointmentRepository;
import edu.yeditepe.comp301.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final ServiceAppointmentRepository appointmentRepository;
    private final PartsInventoryClient partsInventoryClient;

    @Transactional
    public ServiceAppointment createAppointment(AppointmentRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + request.getCustomerId()));

        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + request.getVehicleId()));

        if (!vehicle.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalArgumentException("Vehicle does not belong to the specified customer.");
        }

        ServiceAppointment appointment = ServiceAppointment.builder()
                .appointmentDate(request.getAppointmentDate())
                .status("SCHEDULED")
                .customer(customer)
                .vehicle(vehicle)
                .build();

        BigDecimal totalEstimated = BigDecimal.ZERO;

        for (AppointmentRequest.AppointmentItemRequest itemReq : request.getItems()) {
            if (itemReq.getQuantity() == null || itemReq.getQuantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than zero.");
            }

            PartResponse part = partsInventoryClient.getPartById(itemReq.getPartId());
            if (part == null) {
                throw new ResourceNotFoundException("Part not found with ID: " + itemReq.getPartId());
            }

            AvailabilityResponse availability = partsInventoryClient.checkAvailability(itemReq.getPartId(), itemReq.getQuantity());
            if (availability == null || !availability.isAvailable()) {
                throw new InsufficientStockException("Insufficient stock for part ID: " + itemReq.getPartId());
            }

            BigDecimal unitPrice = part.getUnitPrice();
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalEstimated = totalEstimated.add(subtotal);

            String desc = (itemReq.getDescription() != null && !itemReq.getDescription().isBlank())
                    ? itemReq.getDescription()
                    : part.getPartName();

            AppointmentItem item = AppointmentItem.builder()
                    .description(desc)
                    .partId(itemReq.getPartId())
                    .quantity(itemReq.getQuantity())
                    .unitPrice(unitPrice)
                    .build();

            appointment.addItem(item);
        }

        appointment.setEstimatedTotal(totalEstimated);
        return appointmentRepository.save(appointment);
    }

    @Transactional(readOnly = true)
    public ServiceAppointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<ServiceAppointment> getAppointmentsByCustomerId(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found with ID: " + customerId);
        }
        return appointmentRepository.findAppointmentsByCustomerId(customerId);
    }

    @Transactional(readOnly = true)
    public List<ServiceAppointment> getAppointmentsByVehicleId(Long vehicleId) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId);
        }
        return appointmentRepository.findAppointmentsByVehicleId(vehicleId);
    }

    @Transactional(readOnly = true)
    public BigDecimal getCustomerAppointmentsTotal(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found with ID: " + customerId);
        }
        return appointmentRepository.calculateTotalEstimatedByCustomerId(customerId);
    }

    @Transactional(readOnly = true)
    public List<ServiceAppointment> getAppointmentsByStatusAndDateAfter(String status, LocalDate date) {
        return appointmentRepository.findByStatusAndDateAfter(status, date);
    }
}