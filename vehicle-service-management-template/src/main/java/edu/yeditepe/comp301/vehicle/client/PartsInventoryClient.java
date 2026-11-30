package edu.yeditepe.comp301.vehicle.client;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.math.*;
import java.util.function.Supplier;

@Component
public class PartsInventoryClient {
    private final RestClient client;

    public PartsInventoryClient(RestClient.Builder b, @Value("${parts.inventory.base-url}") String url) {
        client = b.baseUrl(url).build();
    }
    public PartResponse getPart(Long id) {
        return call(id, () -> client.get()
                .uri("/api/parts/{id}", id)
                .retrieve()
                .body(PartResponse.class));
    }

    public AvailabilityResponse checkAvailability(Long id, int quantity) {
        return call(id, () -> client.get()
                .uri("/api/parts/{id}/availability?quantity={q}", id, quantity)
                .retrieve()
                .body(AvailabilityResponse.class));
    }

    private <T> T call(Long partId, Supplier<T> request) {
        try {
            return request.get();
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Part not found: " + partId);
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Parts Inventory Service is unavailable");
        }
    }

    public record PartResponse(Long id, String partName, BigDecimal unitPrice, int availableQuantity) {
    }

    public record AvailabilityResponse(Long partId, int requestedQuantity, int availableQuantity, boolean available) {
    }
}
