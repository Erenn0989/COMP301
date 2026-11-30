package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.dto.*;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.*;
import java.util.*;

@Service
public class AppointmentService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(CustomerRepository c, VehicleRepository v, ServiceAppointmentRepository a, PartsInventoryClient i) {
        customers = c;
        vehicles = v;
        appointments = a;
        inventory = i;
    }

    @Transactional
    public AppointmentResponse create(AppointmentRequest r) {
        Customer customer = customers.findById(r.customerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + r.customerId()));
        Vehicle vehicle = vehicles.findById(r.vehicleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found: " + r.vehicleId()));

        if (!vehicle.getCustomer().getId().equals(customer.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vehicle " + vehicle.getId() + " does not belong to customer " + customer.getId());
        }

        ServiceAppointment appointment = new ServiceAppointment(r.appointmentDate(), "SCHEDULED", customer, vehicle);
        BigDecimal total = BigDecimal.ZERO;
        for (AppointmentRequest.ItemRequest item : r.items()) {
            PartsInventoryClient.PartResponse part = inventory.getPart(item.partId());
            PartsInventoryClient.AvailabilityResponse stock = inventory.checkAvailability(item.partId(), item.quantity());
            if (!stock.available()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough stock for part " + item.partId()
                        + ": requested " + item.quantity() + ", available " + stock.availableQuantity());
            }
            appointment.addItem(new AppointmentItem(item.description(), item.partId(), item.quantity(), part.unitPrice()));
            total = total.add(part.unitPrice().multiply(BigDecimal.valueOf(item.quantity())));
        }

        appointment.setEstimatedTotal(total);
        return AppointmentResponse.from(appointments.save(appointment));
    }

    @Transactional(readOnly = true)
    public AppointmentResponse get(Long id) {
        return appointments.findById(id)
                .map(AppointmentResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found: " + id));
    }

    public List<ServiceAppointment> byCustomer(Long id) {
        return appointments.findByCustomerIdJpql(id);
    }

    public List<ServiceAppointment> byVehicle(Long id) {
        return appointments.findByVehicleOrdered(id);
    }

    public BigDecimal totalForCustomer(Long id) {
        return appointments.totalByCustomer(id);
    }
}
