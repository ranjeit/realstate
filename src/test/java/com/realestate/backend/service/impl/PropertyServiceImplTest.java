package com.realestate.backend.service.impl;
import com.realestate.backend.dto.PropertyRequestDTO;
import com.realestate.backend.dto.PropertyResponseDTO;
import com.realestate.backend.entity.Property;
import com.realestate.backend.exception.ResourceNotFoundException;
import com.realestate.backend.mapper.PropertyMapper;
import com.realestate.backend.repository.IPropertyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PropertyServiceImplTest {

    @Mock
    private IPropertyRepository repository;

    @Mock
    private PropertyMapper mapper;

    @InjectMocks
    private PropertyServiceImpl propertyService;

    private PropertyRequestDTO request;
    private Property property;
    private PropertyResponseDTO response;

    @BeforeEach
    void setUp() {
        request = new PropertyRequestDTO();
        request.setTitle("Beautiful Family House");
        request.setDescription("A spacious family house");
        request.setPrice(new java.math.BigDecimal("7500000"));
        request.setLocation("Boring Road");
        request.setCity("Patna");
        request.setPropertyType("HOUSE");
        request.setBedrooms(3);
        request.setBathrooms(2);
        request.setAreaSqft(1800.0);
        request.setStatus("AVAILABLE");
        request.setListingType("SALE");

        property = new Property();
        response = new PropertyResponseDTO();
        response.setId(1L);
        response.setTitle("Beautiful Family House");
    }

    @Test
    void createProperty_ShouldReturnSavedProperty() {

        when(mapper.toEntity(request)).thenReturn(property);
        when(repository.save(property)).thenReturn(property);
        when(mapper.toDTO(property)).thenReturn(response);

        PropertyResponseDTO result = propertyService.create(request);

        assertNotNull(result);
        assertSame(response, result);
        assertEquals(1L, result.getId());

        verify(mapper).toEntity(request);
        verify(repository).save(property);
        verify(mapper).toDTO(property);
    }

    @Test
    void getAllProperties_ShouldReturnPropertyList() {

        when(repository.findAll()).thenReturn(List.of(property));
        when(mapper.toDTO(property)).thenReturn(response);

        List<PropertyResponseDTO> result = propertyService.getAll();

        assertEquals(1, result.size());
        assertSame(response, result.get(0));

        verify(repository).findAll();
        verify(mapper).toDTO(property);
    }

    @Test
    void getAllProperties_ShouldReturnEmptyList_WhenNoPropertiesExist() {

        when(repository.findAll()).thenReturn(List.of());

        List<PropertyResponseDTO> result = propertyService.getAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(repository).findAll();
        verifyNoInteractions(mapper);
    }

    @Test
    void getPropertyById_ShouldReturnProperty() {

        Long id = 1L;

        when(repository.findById(id)).thenReturn(Optional.of(property));
        when(mapper.toDTO(property)).thenReturn(response);

        PropertyResponseDTO result = propertyService.getById(id);

        assertNotNull(result);
        assertSame(response, result);

        verify(repository).findById(id);
        verify(mapper).toDTO(property);
    }

    @Test
    void getPropertyById_ShouldThrowException_WhenPropertyNotFound() {

        Long id = 999L;

        when(repository.findById(id)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> propertyService.getById(id)
        );

        assertEquals("Property not found with id: 999", exception.getMessage());

        verify(repository).findById(id);
        verifyNoInteractions(mapper);
    }

    @Test
    void updateProperty_ShouldReturnUpdatedProperty() {

        Long id = 1L;

        when(repository.findById(id)).thenReturn(Optional.of(property));
        when(repository.save(property)).thenReturn(property);
        when(mapper.toDTO(property)).thenReturn(response);

        PropertyResponseDTO result =
                propertyService.updateProperty(id, request);

        assertNotNull(result);
        assertSame(response, result);

        verify(repository).findById(id);
        verify(mapper).updateEntity(request, property);
        verify(repository).save(property);
        verify(mapper).toDTO(property);
    }

    @Test
    void updateProperty_ShouldThrowException_WhenPropertyNotFound() {

        Long id = 999L;

        when(repository.findById(id)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> propertyService.updateProperty(id, request)
        );

        assertEquals("property not found with id: 999", exception.getMessage());

        verify(repository).findById(id);
        verify(repository, never()).save(any());
        verifyNoInteractions(mapper);
    }

    @Test
    void deleteProperty_ShouldDeleteExistingProperty() {

        Long id = 1L;

        when(repository.findById(id)).thenReturn(Optional.of(property));

        assertDoesNotThrow(() -> propertyService.delete(id));

        verify(repository).findById(id);
        verify(repository).delete(property);
    }

    @Test
    void deleteProperty_ShouldThrowException_WhenPropertyNotFound() {

        Long id = 999L;

        when(repository.findById(id)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> propertyService.delete(id)
        );

        assertEquals("Property not found with id: 999", exception.getMessage());

        verify(repository).findById(id);
        verify(repository, never()).delete(any());
    }

}
