package com.example.AccomodationReservationManagementMvc.service;

import com.example.AccomodationReservationManagementMvc.exception.*;
import com.example.AccomodationReservationManagementMvc.model.*;
import com.example.AccomodationReservationManagementMvc.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationManagerService {

    private static final org.apache.log4j.Logger logger = org.apache.log4j.Logger.getLogger(ReservationManagerService.class);
    private final AccountRepository accountRepo;
    private final ReservationRepository reservationRepo;

    public ReservationManagerService(AccountRepository accountRepo, ReservationRepository reservationRepo) {
        this.accountRepo = accountRepo;
        this.reservationRepo = reservationRepo;
    }

    // --- ACCOUNT CRUD ---
    public List<Account> findAllAccount() {
        return accountRepo.findAll();
    }

    public Optional<Account> findAccountById(int id) {
        return Optional.of(accountRepo.findById(id)
                .orElseThrow(() -> {
                    IllegalArgumentException ex = new IllegalArgumentException(
                            "Invalid art ID: " + id
                    );
                    logger.error(ex.getMessage(), ex);
                    return ex;
                }));
    }

    public Boolean accountExists(Account account) {
        return account.getId() != null
                && accountRepo.existsById(account.getId());
    }

    public Account addAccount(Account account) {

        if (account.getId() != null && accountRepo.existsById(account.getId())) {
            DuplicateObjectException ex = new DuplicateObjectException(
                    "Account already exists on add action with the same id: " + account.getId()
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        if (accountRepo.existsByAccountNumberIgnoreCase(account.getAccountNumber())) {
            DuplicateObjectException ex = new DuplicateObjectException(
                    "Account number already exists: " + account.getAccountNumber()
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        try {
            return accountRepo.save(account);
        } catch (Exception e) {
            String error = "addAccount Error: " + e.getMessage();
            logger.error(error, e);
            throw e;
        }
    }

    @Transactional
    public Account updateAccount(Account account) {
        Account existingAccount = accountRepo.findById(account.getId())
                .orElseThrow(() -> {
                            IllegalArgumentException ex = new IllegalArgumentException(
                                    "Account not found for update."
                            );
                            logger.error(ex.getMessage(), ex);
                            throw ex;

                        }
                );

/*        if (account.getId() != null && !accountRepo.existsById(account.getId())) {
            IllegalArgumentException illegalArgumentException = new IllegalArgumentException(
                    "Account not found for update."
            );
            logger.error(illegalArgumentException.getMessage(), illegalArgumentException);
            throw illegalArgumentException;
        }

 */
        try {
            // Only update the fields allowed to change
            existingAccount.setMailingAddress(account.getMailingAddress());
            existingAccount.setEmailAddress(account.getEmailAddress());
            existingAccount.setPhoneNumber(account.getPhoneNumber());

            // existingAccount.getReservations() stays untouched!
            return accountRepo.save(existingAccount);
        } catch (Exception e) {
            String error = "updateAccount Error: " + e.getMessage();
            logger.error(error, e);
            throw e;
        }
    }

    @Transactional
    public void deleteAccount(int id) {

        try {
            Account account = accountRepo.findById(id)
                    .orElseThrow(() -> {
                        IllegalArgumentException ex = new IllegalArgumentException(
                                "Account not found with id: " + id
                        );
                        logger.error(ex.getMessage(), ex);
                        throw ex;

                    });

            if (!account.getReservations().isEmpty()) {

                IllegalArgumentException ex = new IllegalArgumentException(
                        "Cannot delete account " + account.getAccountNumber() + " because it has " + account.getReservations().size() + " reservation(s)."
                );
                logger.error(ex.getMessage(), ex);
                throw ex;
            }

            accountRepo.delete(account);
            //accountRepo.deleteById(id);

        } catch (Exception e) {
            String error = "deleteAccount Error: " + e.getMessage();
            logger.error(error, e);
            throw e;
        }

    }

    // --- RESERVATION CRUD ---
    public Optional<Reservation> findReservationById(int id) {
        return Optional.of(reservationRepo.findById(id)
                .orElseThrow(() -> {
                    IllegalArgumentException ex = new IllegalArgumentException(
                            "Invalid art ID: " + id
                    );
                    logger.error(ex.getMessage(), ex);
                    return ex;
                }));
    }

    public Reservation addDraftReservation(int id, Reservation reservation) {
        if (reservation.getId() != null && reservationRepo.existsById(reservation.getId())) {
            DuplicateObjectException ex = new DuplicateObjectException(
                    "Reservation object already exists with the same id: " + reservation.getId()
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        if (reservationRepo.existsByReservationNumberIgnoreCase(reservation.getReservationNumber())) {
            DuplicateObjectException ex = new DuplicateObjectException(
                    "Reservation number already exists: " + reservation.getReservationNumber()
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        try {
            Account account = accountRepo.findById(id)
                    .orElseThrow(() -> {
                        IllegalArgumentException ex = new IllegalArgumentException(
                                "Account not found"
                        );
                        logger.error(ex.getMessage(), ex);
                        throw ex;

                    });

            reservation.setAccount(account);
            reservation.setStatus("DRAFT");
            return reservationRepo.save(reservation);
        } catch (Exception e) {
            String error = "addDraftReservation Error: " + e.getMessage();
            logger.error(error, e);
            throw e;
        }
    }

    public Reservation updateReservation(Reservation reservation) {
        if (reservation.getId() != null && !reservationRepo.existsById(reservation.getId())) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "Reservation not found for update."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        try {

            String currentStatus = reservationRepo.findStatusByReservationId(reservation.getId());

            if ("COMPLETED".equals(currentStatus) || "CANCELLED".equals(currentStatus)) {
                IllegalArgumentException ex = new IllegalArgumentException(
                        "Cannot modify a reservation that is already " + currentStatus
                );
                logger.error(ex.getMessage(), ex);

                throw ex;
            }

            if ("COMPLETED".equals(reservation.getStatus())) {
                double perNight = calculatePricePerNight(reservation);
                reservation.setReservationPrice(perNight * reservation.getNumberOfNights());
                reservation.setStatus("COMPLETED");
            } else if ("CANCELLED".equals(reservation.getStatus())) {
                if (!reservation.getStartDate().isAfter(LocalDate.now())) {
                    IllegalArgumentException ex = new IllegalArgumentException(
                            "Can only be cancelled if the start date is in the future: " + reservation.getReservationNumber()
                    );
                    logger.error(ex.getMessage(), ex);

                    throw ex;
                }
                reservation.setStatus("CANCELLED");
            } else {
                reservation.setStatus(reservation.getStatus());
            }

            return reservationRepo.save(reservation);

        } catch (Exception e) {
            String error = "updateReservation Error: " + e.getMessage();
            logger.error(error, e);
            throw e;
        }
    }

    public void deleteReservation(int id) {
        try {
            reservationRepo.deleteById(id);
        } catch (Exception e) {
            String error = "deleteReservation Error: " + e.getMessage();
            logger.error(error, e);
            throw e;
        }

    }

    public double calculatePricePerNight(Reservation res) {
        try {

            double price = 120.0; // Basic price is $120[cite: 2]

            if (res.getLodgingSizeSqFt() > 900) {
                price += 15.0; // Additional fee of $15 if the lodging size is greater than 900 square feet[cite: 2]
            }

            if (res instanceof CabinReservation) {
                CabinReservation cabin = (CabinReservation) res;
                if (cabin.getFullKitchen())
                    price += 20.0; // Cabin has an additional fee of $20 for full kitchen[cite: 2]
                if (cabin.getNumberOfBathrooms() > 1) {
                    price += 5.0 * (cabin.getNumberOfBathrooms() - 1); // $5 for each additional bathroom[cite: 2]
                }
            } else if (res instanceof HotelReservation) {
                HotelReservation hotel = (HotelReservation) res;
                price += 50.0; // Hotel has an additional flat fee of $50[cite: 2]
                if (hotel.getKitchenette()) price += 10.0; // Plus $10 for kitchenette[cite: 2]
            }

            return price;

        } catch (Exception e) {
            String error = "calculatePricePerNight Error: " + e.getMessage();
            logger.error(error, e);
            throw e;
        }

    }

    //throwingAddressBooks: / by zero
    public void throwingReservationManagerService() {
        int x = 0;
        int y = 1;

        if (x == 0) {
            //  throw new IllegalArgumentException();
            IllegalArgumentException ex = new IllegalArgumentException(
                    "Error  / by zero"
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

    }

}