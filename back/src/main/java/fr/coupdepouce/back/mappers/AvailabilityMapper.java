package fr.coupdepouce.back.mappers;

import fr.coupdepouce.back.dto.LocationDto;
import fr.coupdepouce.back.dto.SlotDto;
import fr.coupdepouce.back.entities.Availability;
import fr.coupdepouce.back.entities.Location;

public class AvailabilityMapper {
    public static SlotDto mapToDto(Availability availability) {
        Location location = availability.getLocation();
        LocationDto newLocation = new LocationDto(
            location.getName(),
            location.getAddress(),
            location.getPostalCode(),
            location.getCity(),
            location.getId()
        );
        return new SlotDto(
            newLocation,
            availability.getStartAt(),
            availability.getEndAt()
        );
    }
}
