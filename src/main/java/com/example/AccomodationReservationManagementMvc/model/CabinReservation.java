package com.example.AccomodationReservationManagementMvc.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("CABIN")
public class CabinReservation extends Reservation {
    private boolean fullKitchen; // Indication if there is full kitchen[cite: 2]
    private boolean loft; // Indication if cabin includes a loft[cite: 2]

    // Getters, Setters, and toString()

    public boolean getFullKitchen() {
        return fullKitchen;
    }

    public void setFullKitchen(boolean fullKitchen) {
        this.fullKitchen = fullKitchen;
    }

    public boolean getLoft() {
        return loft;
    }

    public void setLoft(boolean loft) {
        this.loft = loft;
    }

    public CabinReservation() {
    }

    public CabinReservation(Integer id, String reservationNumber, Account account,
                            String reservationType, String physicalAddress, String mailingAddress,
                            LocalDate startDate, int numberOfNights, int numberOfBeds,
                            int numberOfBedrooms, int numberOfBathrooms, int lodgingSizeSqFt,
                            Double reservationPrice, String status, boolean fullKitchen, boolean loft) {
        super(id, reservationNumber, account, reservationType, physicalAddress, mailingAddress,
                startDate, numberOfNights, numberOfBeds, numberOfBedrooms, numberOfBathrooms,
                lodgingSizeSqFt, reservationPrice, status);
        this.fullKitchen = fullKitchen;
        this.loft = loft;
    }

    public CabinReservation clone() {
        return new CabinReservation(
                this.getId(),
                this.getReservationNumber(),
                this.getAccount(),
                this.getReservationType(),
                this.getPhysicalAddress(),
                this.getMailingAddress(),
                this.getStartDate(),
                this.getNumberOfNights(),
                this.getNumberOfBeds(),
                this.getNumberOfBedrooms(),
                this.getNumberOfBathrooms(),
                this.getLodgingSizeSqFt(),
                this.getReservationPrice(),
                this.getStatus(),
                this.fullKitchen,
                this.loft);
    }

    @Override
    public String toString() {
        return String.format("%s, fullKitchen=%b, loft=%b]",
                super.toString(),
                this.fullKitchen,
                this.loft
        );
    }

}
