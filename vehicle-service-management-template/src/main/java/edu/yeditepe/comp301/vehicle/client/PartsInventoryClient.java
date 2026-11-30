package edu.yeditepe.comp301.vehicle.client;

import edu.yeditepe.comp301.vehicle.dto.AvailabilityResponse;
import edu.yeditepe.comp301.vehicle.dto.PartResponse;
import edu.yeditepe.comp301.vehicle.exception.RemoteServiceUnavailableException;
import edu.yeditepe.comp301.vehicle.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class PartsInventoryClient {

    private final RestClient partsRestClient;

    public PartResponse getPartById(Long partId) {
        try {
            return partsRestClient.get()
                    .uri("/api/parts/{id}", partId)
                    .retrieve()
                    .body(PartResponse.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Part not found with ID: " + partId);
        } catch (ResourceAccessException ex) {
            throw new RemoteServiceUnavailableException("Parts Inventory Service is unavailable.");
        } catch (RestClientException ex) {
            throw new RemoteServiceUnavailableException("Failed to communicate with Parts Inventory Service.");
        }
    }

    public AvailabilityResponse checkAvailability(Long partId, int quantity) {
        try {
            return partsRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/parts/{id}/availability")
                            .queryParam("quantity", quantity)
                            .build(partId))
                    .retrieve()
                    .body(AvailabilityResponse.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Part not found with ID: " + partId);
        } catch (ResourceAccessException ex) {
            throw new RemoteServiceUnavailableException("Parts Inventory Service is unavailable.");
        } catch (RestClientException ex) {
            throw new RemoteServiceUnavailableException("Failed to communicate with Parts Inventory Service.");
        }
    }
}