package com.realestate.backend.mapper;

import com.realestate.backend.dto.PropertyRequestDTO;
import com.realestate.backend.dto.PropertyResponseDTO;
import com.realestate.backend.entity.Property;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class PropertyMapperTest {
    private PropertyMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new PropertyMapper();
    }

    // Dynamic test data for different properties
    static Stream<PropertyRequestDTO> propertyRequestProvider() {

        return Stream.of(
                createRequest(
                        "Family House", "Patna", "HOUSE",
                        "7500000", 3, 2, 1800.0, "SALE"
                ),
                createRequest(
                        "Modern Apartment", "Delhi", "APARTMENT",
                        "45000", 2, 2, 1200.0, "RENT"
                ),
                createRequest(
                        "Luxury Villa", "Mumbai", "VILLA",
                        "25000000", 5, 4, 3500.0, "SALE"
                ),
                createRequest(
                        "Commercial Land", "Bangalore", "LAND",
                        "12000000", 0, 0, 5000.0, "SALE"
                )
        );
    }

    private static PropertyRequestDTO createRequest(
            String title,
            String city,
            String propertyType,
            String price,
            Integer bedrooms,
            Integer bathrooms,
            Double area,
            String listingType) {

        PropertyRequestDTO request = new PropertyRequestDTO();

        request.setTitle(title);
        request.setDescription("Property description for " + title);
        request.setPrice(new BigDecimal(price));
        request.setLocation("Main Road");
        request.setCity(city);
        request.setPropertyType(propertyType);
        request.setBedrooms(bedrooms);
        request.setBathrooms(bathrooms);
        request.setAreaSqft(area);
        request.setStatus("AVAILABLE");
        request.setListingType(listingType);

        return request;
    }

    // 1. Dynamic test: DTO to Entity
    @ParameterizedTest
    @MethodSource("propertyRequestProvider")
    void toEntity_ShouldMapDifferentPropertyRequests(
            PropertyRequestDTO request) {

        Property result = mapper.toEntity(request);

        assertNotNull(result);
        assertEquals(request.getTitle(), result.getTitle());
        assertEquals(request.getDescription(), result.getDescription());
        assertEquals(0, request.getPrice().compareTo(result.getPrice()));
        assertEquals(request.getCity(), result.getCity());
        assertEquals(request.getPropertyType(), result.getPropertyType());
        assertEquals(request.getBedrooms(), result.getBedrooms());
        assertEquals(request.getBathrooms(), result.getBathrooms());
        assertEquals(request.getAreaSqft(), result.getAreaSqft());
        assertEquals(request.getStatus(), result.getStatus());
        assertEquals(request.getListingType(), result.getListingType());
        assertNull(result.getId());
    }

    // 2. Dynamic test: Update existing Entity
    @ParameterizedTest
    @MethodSource("propertyRequestProvider")
    void updateEntity_ShouldUpdateDifferentPropertyData(
            PropertyRequestDTO request) {

        Property existingProperty = new Property();
        existingProperty.setId(100L);

        mapper.updateEntity(request, existingProperty);

        assertEquals(100L, existingProperty.getId());
        assertEquals(request.getTitle(), existingProperty.getTitle());
        assertEquals(request.getDescription(), existingProperty.getDescription());
        assertEquals(0, request.getPrice().compareTo(existingProperty.getPrice()));
        assertEquals(request.getCity(), existingProperty.getCity());
        assertEquals(request.getPropertyType(), existingProperty.getPropertyType());
        assertEquals(request.getBedrooms(), existingProperty.getBedrooms());
        assertEquals(request.getBathrooms(), existingProperty.getBathrooms());
        assertEquals(request.getAreaSqft(), existingProperty.getAreaSqft());
        assertEquals(request.getListingType(), existingProperty.getListingType());
    }

    // 3. Dynamic test: Entity to Response DTO
    @ParameterizedTest
    @MethodSource("propertyRequestProvider")
    void toDTO_ShouldMapDifferentPropertyEntities(
            PropertyRequestDTO request) {

        Property property = mapper.toEntity(request);
        property.setId(1L);

        PropertyResponseDTO result = mapper.toDTO(property);

        assertNotNull(result);
        assertEquals(property.getId(), result.getId());
        assertEquals(property.getTitle(), result.getTitle());
        assertEquals(property.getDescription(), result.getDescription());
        assertEquals(0, property.getPrice().compareTo(result.getPrice()));
        assertEquals(property.getCity(), result.getCity());
        assertEquals(property.getPropertyType(), result.getPropertyType());
        assertEquals(property.getBedrooms(), result.getBedrooms());
        assertEquals(property.getBathrooms(), result.getBathrooms());
        assertEquals(property.getAreaSqft(), result.getAreaSqft());
        assertEquals(property.getStatus(), result.getStatus());
        assertEquals(property.getListingType(), result.getListingType());
    }

    // 4. Verify mapping does not modify the source DTO
    @ParameterizedTest
    @MethodSource("propertyRequestProvider")
    void toEntity_ShouldNotModifyOriginalRequest(
            PropertyRequestDTO request) {

        String originalTitle = request.getTitle();
        String originalCity = request.getCity();

        mapper.toEntity(request);

        assertEquals(originalTitle, request.getTitle());
        assertEquals(originalCity, request.getCity());
    }
}
