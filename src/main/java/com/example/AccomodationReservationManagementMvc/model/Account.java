package com.example.AccomodationReservationManagementMvc.model;

import io.micrometer.common.util.StringUtils;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Account {
    private static final org.apache.log4j.Logger logger = org.apache.log4j.Logger.getLogger(Account.class);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // Using Integer (wrapper) instead of int is also safer so null represents "unsaved"

    @Column(length = 10, nullable = false, unique = true)
    @Pattern(
            regexp = "^[A]\\d{9}$",
            message = "accountNumber must be 10 chars, starts with 'A'."
    )
    private String accountNumber; // A followed by 9 characters

    @NotBlank(message = "mailingAddress is required")
    private String mailingAddress; // Can be changed at any time[cite: 2]

    @NotBlank(message = "Email is required")
    @Email(message = "Please enter a valid email address")
    private String emailAddress; // Can be changed at any time[cite: 2]

    @NotBlank(message = "phoneNumber is required")
    @Pattern(regexp = "^\\(?([0-9]{3})\\)?[-.\\s]?([0-9]{3})[-.\\s]?([0-9]{4})$", message = "Phone number must be 123-456-7890, (123) 456-7890, 123.456.7890, or 1234567890")
    private String phoneNumber; // Can be changed at any time[cite: 2]

    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reservation> reservations = new ArrayList<>();

    // Constructors, Getters, Setters, and toString() omitted for brevity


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

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        if (StringUtils.isBlank(accountNumber)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "accountNumber cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }
        String trimmed = accountNumber.trim().toUpperCase();
        // Strip any leading letters or prepend 'A' if missing
        this.accountNumber = trimmed.startsWith("A") ? trimmed : "A" + trimmed;

    }

    public String getMailingAddress() {
        return mailingAddress;
    }

    public void setMailingAddress(String mailingAddress) {

        if (StringUtils.isBlank(mailingAddress)) {
            IllegalArgumentException illegalArgumentException = new IllegalArgumentException(
                    "mailingAddress cannot be null, empty or only have white space."
            );
            logger.error(illegalArgumentException.getMessage(), illegalArgumentException);
            throw illegalArgumentException;

        }


        this.mailingAddress = mailingAddress;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {

        if (StringUtils.isBlank(emailAddress)) {
            IllegalArgumentException illegalArgumentException = new IllegalArgumentException(
                    "emailAddress cannot be null, empty or only have white space."
            );
            logger.error(illegalArgumentException.getMessage(), illegalArgumentException);
            throw illegalArgumentException;

        }

        this.emailAddress = emailAddress;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {

        if (StringUtils.isBlank(phoneNumber)) {
            IllegalArgumentException illegalArgumentException = new IllegalArgumentException(
                    "phoneNumber cannot be null, empty or only have white space."
            );
            logger.error(illegalArgumentException.getMessage(), illegalArgumentException);
            throw illegalArgumentException;

        }

        this.phoneNumber = phoneNumber;
    }

    public List<Reservation> getReservations() {


        return reservations;
    }

    public void setReservations(List<Reservation> reservations) {

        if (reservations == null) {
            IllegalArgumentException illegalArgumentException = new IllegalArgumentException(
                    "reservations cannot be null."
            );
            logger.error(illegalArgumentException.getMessage(), illegalArgumentException);
            throw illegalArgumentException;

        }

        this.reservations = reservations;
    }

    public Account() {
    }

    public Account(Integer id, String accountNumber, String mailingAddress, String emailAddress, String phoneNumber) {
        setId(id);
        setAccountNumber(accountNumber);
        setMailingAddress(mailingAddress);
        setEmailAddress(emailAddress);
        setPhoneNumber(phoneNumber);
    }

    public Account clone() {
        return new Account(
                this.id,
                this.accountNumber,
                this.mailingAddress,
                this.emailAddress,
                this.phoneNumber);
    }

    @Override
    public String toString() {
        return String.format(
                "Account[id=%d, accountNumber='%s', mailingAddress='%s', emailAddress='%s', phoneNumber='%s', reservationCount=%d]",
                this.id,
                this.accountNumber,
                this.mailingAddress,
                this.emailAddress,
                this.phoneNumber,
                this.reservations != null ? this.reservations.size() : 0
        );
    }

}
