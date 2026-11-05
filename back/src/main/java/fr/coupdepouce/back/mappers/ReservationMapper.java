package fr.coupdepouce.back.mappers;

import fr.coupdepouce.back.dto.LocationDto;
import fr.coupdepouce.back.dto.ReservationSummaryDto;
import fr.coupdepouce.back.entities.Location;
import fr.coupdepouce.back.entities.Reservation;

public class ReservationMapper {

    public static ReservationSummaryDto mapToSummaryDto(Reservation reservation) {
        Location location = reservation.getAvailability().getLocation();
        LocationDto locationDto = new LocationDto(
            location.getName(),
            location.getAddress(),
            location.getPostalCode(),
            location.getCity(),
            location.getId()
        );
        return new ReservationSummaryDto(
            reservation.getLevel().getName(),
            reservation.getSubject().getName(),
            reservation.getAvailability().getStartAt(),
            locationDto
        );
    }
}
