package com.example.AccomodationReservationManagementMvc.model;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("HOTEL")
public class HotelReservation extends Reservation {
    private boolean kitchenette; // Indication of kitchenette[cite: 2]

    // Getters, Setters, and toString()

    public boolean getKitchenette() {
        return kitchenette;
    }

    public void setKitchenette(boolean kitchenette) {
        this.kitchenette = kitchenette;
    }

    public HotelReservation() {
        super();
        this.setNumberOfBedrooms(1); // Hotel can only be reserved for single bedroom[cite: 2]
        this.setNumberOfBathrooms(1); // Hotel can only be reserved for single bathroom[cite: 2]
        this.setNumberOfBeds(2); // Hotel can only be reserved for two beds[cite: 2]
    }

    public HotelReservation(Integer id, String reservationNumber, Account account,
                            String reservationType, String physicalAddress, String mailingAddress,
                            LocalDate startDate, int numberOfNights, int lodgingSizeSqFt,
                            Double reservationPrice, String status, boolean kitchenette) {
        super(id, reservationNumber, account, reservationType, physicalAddress, mailingAddress,
                startDate, numberOfNights, 2, 1, 1, lodgingSizeSqFt, reservationPrice, status);
        this.kitchenette = kitchenette;
    }

    @Override
    public HotelReservation clone() {
        return new HotelReservation(
                this.getId(),
                this.getReservationNumber(),
                this.getAccount(),
                this.getReservationType(),
                this.getPhysicalAddress(),
                this.getMailingAddress(),
                this.getStartDate(),
                this.getNumberOfNights(),
                this.getLodgingSizeSqFt(),
                this.getReservationPrice(),
                this.getStatus(),
                this.kitchenette
        );
    }
    @Override
    public String toString() {
        return String.format("%s, kitchenette=%b]",
                super.toString(),
                this.kitchenette
        );
    }
}