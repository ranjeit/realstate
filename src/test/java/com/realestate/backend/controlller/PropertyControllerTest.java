package com.realestate.backend.controlller;

import com.realestate.backend.controller.PropertyController;
import com.realestate.backend.dto.PropertyRequestDTO;
import com.realestate.backend.dto.PropertyResponseDTO;
import com.realestate.backend.service.impl.PropertyServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.internal.verification.VerificationModeFactory.times;

public class PropertyControllerTest {
    private PropertyServiceImpl service;
    private PropertyController controller;

    private PropertyRequestDTO request;
    private PropertyResponseDTO response;

    @BeforeEach
    void setUp() {
        service = mock(PropertyServiceImpl.class);
        controller = new PropertyController(service);

        request = new PropertyRequestDTO();
        request.setTitle("Beautiful Family House");
        request.setDescription("A spacious family house");
        request.setPrice(new BigDecimal("7500000"));
        request.setLocation("Boring Road");
        request.setCity("Patna");
        request.setPropertyType("HOUSE");
        request.setBedrooms(3);
        request.setBathrooms(2);
        request.setAreaSqft(1800.0);
        request.setStatus("AVAILABLE");
        request.setListingType("SALE");

        response = new PropertyResponseDTO();
        response.setId(1L);
        response.setTitle("Beautiful Family House");
        response.setDescription("A spacious family house");
        response.setPrice(new BigDecimal("7500000"));
        response.setLocation("Boring Road");
        response.setCity("Patna");
        response.setPropertyType("HOUSE");
        response.setBedrooms(3);
        response.setBathrooms(2);
        response.setAreaSqft(1800.0);
        response.setStatus("AVAILABLE");
        response.setListingType("SALE");
    }

    @Test
    void shouldCreateProperty() {
        when(service.create(request)).thenReturn(response);

        PropertyResponseDTO result = controller.create(request);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Beautiful Family House", result.getTitle());

        verify(service, times(1)).create(request);
    }

    @Test
    void shouldGetAllProperties() {
        List<PropertyResponseDTO> properties = List.of(response);

        when(service.getAll()).thenReturn(properties);

        List<PropertyResponseDTO> result = controller.getAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Beautiful Family House", result.get(0).getTitle());

        verify(service, times(1)).getAll();
    }

    @Test
    void shouldGetPropertyById() {
        Long propertyId = 1L;

        when(service.getById(propertyId)).thenReturn(response);

        PropertyResponseDTO result = controller.getById(propertyId);

        assertNotNull(result);
        assertEquals(propertyId, result.getId());
        assertEquals("Patna", result.getCity());

        verify(service, times(1)).getById(propertyId);
    }

    @Test
    void shouldUpdateProperty() {
        Long propertyId = 1L;

        when(service.updateProperty(propertyId, request))
                .thenReturn(response);

        PropertyResponseDTO result =
                controller.update(propertyId, request);

        assertNotNull(result);
        assertEquals(propertyId, result.getId());
        assertEquals("Beautiful Family House", result.getTitle());

        verify(service, times(1))
                .updateProperty(propertyId, request);
    }

    @Test
    void shouldDeleteProperty() {
        Long propertyId = 1L;

        doNothing().when(service).delete(propertyId);

        assertDoesNotThrow(() -> controller.delete(propertyId));

        verify(service, times(1)).delete(propertyId);
    }
}
