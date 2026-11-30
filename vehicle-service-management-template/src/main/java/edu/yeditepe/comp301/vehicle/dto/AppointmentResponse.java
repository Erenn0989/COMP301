package edu.yeditepe.comp301.vehicle.dto;

import edu.yeditepe.comp301.vehicle.entity.*;

import java.math.*;
import java.time.*;
import java.util.*;

public record AppointmentResponse(Long id, LocalDate appointmentDate, String status, BigDecimal estimatedTotal,
                                  Long customerId, Long vehicleId, List<ItemResponse> items) {
    public record ItemResponse(Long id, String description, Long partId, Integer quantity, BigDecimal unitPrice,
                               BigDecimal subtotal) {
    }

    public static AppointmentResponse from(ServiceAppointment a) {
        List<ItemResponse> items = a.getItems().stream()
                .map(i -> new ItemResponse(i.getId(), i.getDescription(), i.getPartId(), i.getQuantity(),
                        i.getUnitPrice(), i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity()))))
                .toList();
        return new AppointmentResponse(a.getId(), a.getAppointmentDate(), a.getStatus(), a.getEstimatedTotal(),
                a.getCustomer().getId(), a.getVehicle().getId(), items);
    }
}
