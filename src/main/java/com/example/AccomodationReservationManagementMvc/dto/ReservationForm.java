package com.example.AccomodationReservationManagementMvc.dto;
import com.example.AccomodationReservationManagementMvc.exception.IllegalOperationException2;
import com.example.AccomodationReservationManagementMvc.model.Account;
import com.example.AccomodationReservationManagementMvc.model.Reservation;
import io.micrometer.common.util.StringUtils;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class ReservationForm {

    private static final org.apache.log4j.Logger logger = org.apache.log4j.Logger.getLogger(ReservationForm.class);
    private int account_id;
    private String reservationType = "HOTEL"; // Default selection

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 10, nullable = false, unique = true)
    @NotBlank(message = "reservationNumber is required")
    @Pattern(
            regexp = "^[CHO]\\d{9}$",
            message = "reservationNumber must be 10 chars, starts with 'C', 'H, or 'O'."
    )
    private String reservationNumber;

    private String physicalAddress;

    private String mailingAddress;

    @Future(message = "startDate time must be in the future")
    @DateTimeFormat(pattern = "yyyy-MM-dd") // Specify the date format
    private LocalDate startDate;

    @Min(value = 1, message = "numberOfNights cannot be zero.")
    private int numberOfNights;

    @Min(value = 1, message = "numberOfBeds cannot be zero.")
    private int numberOfBeds = 2;

    @Min(value = 1, message = "numberOfBedrooms cannot be zero.")
    private int numberOfBedrooms = 1;

    @Min(value = 1, message = "numberOfBathrooms cannot be zero.")
    private int numberOfBathrooms = 1;

    @Min(value = 1, message = "lodgingSizeSqFt cannot be zero.")
    private int lodgingSizeSqFt;

    private Double reservationPrice; // Not set until completed[cite: 2]

    private String status = "DRAFT"; // draft, completed, or cancelled[cite: 2]

    // Subclass-specific fields
    private boolean kitchenette;
    private boolean fullKitchen;
    private boolean loft;
    private int numberOfFloors;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {

        if (id != null && id > 0) {
            this.id = id;
        } else {
            IllegalArgumentException ex = new IllegalArgumentException("id must be positive and non-null.");
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

    }

    public int getAccountId() {
        return account_id;
    }

    public void setAccountId(int account_id) {

        if (account_id > 0) {
            this.account_id = account_id;
        } else {
            IllegalArgumentException ex = new IllegalArgumentException("account_id must be positive.");
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

    }

    public String getReservationNumber() {
        return reservationNumber;
    }

    public void setReservationNumber(String reservationNumber) {

        if (StringUtils.isBlank(reservationNumber)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "reservationNumber cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.reservationNumber = reservationNumber;
    }

    public String getReservationType() {
        return reservationType;
    }

    public void setReservationType(String reservationType) {

        if (StringUtils.isBlank(reservationType)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "reservationType cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.reservationType = reservationType;
    }

    public String getPhysicalAddress() {
        return physicalAddress;
    }

    public void setPhysicalAddress(String physicalAddress) {
        if (StringUtils.isBlank(physicalAddress)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "physicalAddress cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.physicalAddress = physicalAddress;
    }

    public String getMailingAddress() {
        return mailingAddress;
    }

    public void setMailingAddress(String mailingAddress) {
        if (StringUtils.isBlank(mailingAddress)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "mailingAddress cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.mailingAddress = mailingAddress;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {

        if (startDate == null){
            IllegalArgumentException ex = new IllegalArgumentException("startDate cannot be null LocalDate");
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        //TODO: do not allow past dates
        if (startDate.isBefore(LocalDate.now())){
            IllegalArgumentException ex = new IllegalArgumentException("startDate do not allow past dates");
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.startDate = startDate;
    }

    public int getNumberOfNights() {
        return numberOfNights;
    }

    public void setNumberOfNights(int numberOfNights) {

        if (numberOfNights > 0) {
            this.numberOfNights = numberOfNights;
        } else {
            IllegalArgumentException ex = new IllegalArgumentException("numberOfNights must be positive.");
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

    }

    public int getNumberOfBeds() {
        return numberOfBeds;
    }

    public void setNumberOfBeds(int numberOfBeds) {
        if (numberOfBeds > 0) {
            this.numberOfBeds = numberOfBeds;
        } else {
            IllegalArgumentException ex = new IllegalArgumentException("numberOfBeds must be positive.");
            logger.error(ex.getMessage(), ex);
            throw ex;
        }
    }

    public int getNumberOfBedrooms() {
        return numberOfBedrooms;
    }

    public void setNumberOfBedrooms(int numberOfBedrooms) {

        if (numberOfBedrooms > 0) {
            this.numberOfBedrooms = numberOfBedrooms;
        } else {
            IllegalArgumentException ex = new IllegalArgumentException("numberOfBedrooms must be positive.");
            logger.error(ex.getMessage(), ex);
            throw ex;
        }
    }

    public int getNumberOfBathrooms() {
        return numberOfBathrooms;
    }

    public void setNumberOfBathrooms(int numberOfBathrooms) {

        if (numberOfBathrooms > 0) {
            this.numberOfBathrooms = numberOfBathrooms;
        } else {
            IllegalArgumentException ex = new IllegalArgumentException("numberOfBathrooms must be positive.");
            logger.error(ex.getMessage(), ex);
            throw ex;
        }
    }

    public int getLodgingSizeSqFt() {
        return lodgingSizeSqFt;
    }

    public void setLodgingSizeSqFt(int lodgingSizeSqFt) {

        if (lodgingSizeSqFt > 0) {
            this.lodgingSizeSqFt = lodgingSizeSqFt;
        } else {
            IllegalArgumentException ex = new IllegalArgumentException("lodgingSizeSqFt must be positive.");
            logger.error(ex.getMessage(), ex);
            throw ex;
        }
    }

    public Double getReservationPrice() {
        return reservationPrice;
    }

    public void setReservationPrice(Double reservationPrice) {

        if (reservationPrice > 0) {
            this.reservationPrice = reservationPrice;
        } else {
            IllegalArgumentException ex = new IllegalArgumentException("reservationPrice must be positive.");
            logger.error(ex.getMessage(), ex);
            throw ex;
        }
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {

        if (status == null || !status.matches("(?i)^(DRAFT|CANCELLED|COMPLETED)$")) {
            IllegalOperationException2 ex = new IllegalOperationException2(reservationNumber, status);
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.status = status.toUpperCase();
    }

    public boolean getKitchenette() {
        return kitchenette;
    }

    public void setKitchenette(boolean kitchenette) {
        this.kitchenette = kitchenette;
    }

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

}