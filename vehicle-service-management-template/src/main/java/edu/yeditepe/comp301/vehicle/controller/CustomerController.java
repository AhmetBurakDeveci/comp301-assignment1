package edu.yeditepe.comp301.vehicle.controller;

import edu.yeditepe.comp301.vehicle.dto.CustomerRequest;
import edu.yeditepe.comp301.vehicle.dto.VehicleRequest;
import edu.yeditepe.comp301.vehicle.entity.Customer;
import edu.yeditepe.comp301.vehicle.entity.Vehicle;
import edu.yeditepe.comp301.vehicle.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final VehicleService vehicleService;

    @PostMapping
    public ResponseEntity<Customer> registerCustomer(@Valid @RequestBody CustomerRequest request) {
        return new ResponseEntity<>(vehicleService.registerCustomer(request), HttpStatus.CREATED);
    }

    @PostMapping("/{id}/vehicles")
    public ResponseEntity<Vehicle> registerVehicle(@PathVariable Long id,
                                                   @Valid @RequestBody VehicleRequest request) {
        return new ResponseEntity<>(vehicleService.registerVehicle(id, request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}/vehicles")
    public ResponseEntity<List<Vehicle>> getCustomerVehicles(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.getVehiclesByCustomer(id));
    }
}