package com.example.AccomodationReservationManagementMvc.model;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("HOUSE")
public class HouseReservation extends Reservation {
    private static final org.apache.log4j.Logger logger = org.apache.log4j.Logger.getLogger(HouseReservation.class);
    private int numberOfFloors; // Number of floors[cite: 2]

    // Getters, Setters, and toString()

    public int getNumberOfFloors() {
        return numberOfFloors;
    }

    public void setNumberOfFloors(int numberOfFloors) {

        if (numberOfFloors > 0) {
            this.numberOfFloors = numberOfFloors;
        } else {
            IllegalArgumentException illegalArgumentException = new IllegalArgumentException(
                    "numberOfFloors capacity must be positive."
            );
            logger.error(illegalArgumentException.getMessage(), illegalArgumentException);
            throw illegalArgumentException;
        }

    }

    public HouseReservation(){}

    public HouseReservation(Integer id, String reservationNumber, Account account,
                            String reservationType, String physicalAddress, String mailingAddress,
                            LocalDate startDate, int numberOfNights, int numberOfBeds,
                            int numberOfBedrooms, int numberOfBathrooms, int lodgingSizeSqFt,
                            Double reservationPrice, String status, int numberOfFloors) {
        super(id, reservationNumber, account, reservationType, physicalAddress, mailingAddress,
                startDate, numberOfNights, numberOfBeds, numberOfBedrooms, numberOfBathrooms,
                lodgingSizeSqFt, reservationPrice, status);
        setNumberOfFloors(numberOfFloors);

    }

    @Override
    public HouseReservation clone() {
        return new HouseReservation(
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
                this.numberOfFloors
        );
    }
    @Override
    public String toString() {
        return String.format("%s, numberOfFloors=%d]",
                super.toString(),
                this.numberOfFloors
        );
    }
}
