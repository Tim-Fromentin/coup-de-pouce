package fr.coupdepouce.back.dto;

import java.util.UUID;

public record LocationDto(String name, String address, String postalCode, String city, UUID id) {
}
