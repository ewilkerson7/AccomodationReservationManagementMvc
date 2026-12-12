package com.example.AccomodationReservationManagementMvc.controller;

import com.example.AccomodationReservationManagementMvc.dto.ReservationForm;
import com.example.AccomodationReservationManagementMvc.exception.DuplicateObjectException;
import com.example.AccomodationReservationManagementMvc.model.*;
import com.example.AccomodationReservationManagementMvc.repository.AccountRepository;
import com.example.AccomodationReservationManagementMvc.repository.ReservationRepository;
import com.example.AccomodationReservationManagementMvc.service.ReservationManagerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AccountController {

    private static final org.apache.log4j.Logger logger = org.apache.log4j.Logger.getLogger(AccountController.class);
    private final AccountRepository accountRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationManagerService reservationManagerService;

    public AccountController(AccountRepository accountRepository, ReservationRepository reservationRepository, ReservationManagerService reservationManagerService) {
        this.accountRepository = accountRepository;
        this.reservationRepository = reservationRepository;
        this.reservationManagerService = reservationManagerService;
    }

    // --- ACCOUNT ENDPOINTS ---

    @GetMapping("/accounts")
    public String viewAccounts(Model model) {
        model.addAttribute("accounts", accountRepository.findAll());
        return "accounts";
    }

    @GetMapping("/accounts/new")
    public String newAccountForm(Model model) {
        model.addAttribute("account", new Account());
        return "accountAdd"; // Fixed: Points to accountAdd.html
    }

    @PostMapping("/accounts/save")
    public String saveAccount(@Valid @ModelAttribute Account account, BindingResult bindingResult, Model model) {

        // 1. Check if this is an existing account or a new one
        boolean isExisting = account.getId() != null
                && accountRepository.existsById(account.getId());

        // 2. Return to the appropriate form immediately if validation fails
        if (bindingResult.hasErrors()) {
            return isExisting ? "accountEdit" : "accountAdd";
        }

        try {
            if (isExisting) {
                reservationManagerService.updateAccount(account);
            } else {
                // Safely ensure the account number starts with "A" without cutting off digits
                String rawNumber = account.getAccountNumber().trim().toUpperCase();
                String formattedNumber = rawNumber.startsWith("A") ? rawNumber : "A" + rawNumber;
                account.setAccountNumber(formattedNumber);

                reservationManagerService.addAccount(account);
            }
        } catch (IllegalArgumentException e) {
            logger.error("Account error: ", e);
            model.addAttribute("errorMessage", "Account error: " + e);
            return "accountEdit";
        } catch (DuplicateObjectException e) {
            logger.error("Duplicate account error: ", e);
            bindingResult.rejectValue("accountNumber", "error.account", e.getMessage());
            model.addAttribute("errorMessage", "Duplicate account error: " + e);
            return "accountAdd";
        } catch (Exception e) {
            String error = "saveAccount Error: ";
            System.out.println(error + e.getMessage());
            logger.error(error, e);
            model.addAttribute("errorMessage", "An unexpected error occurred while saving the account.");
            return isExisting ? "accountEdit" : "accountAdd";
        }

        return "redirect:/accounts";
    }

    @GetMapping("/accounts/edit/{id}")
    public String editAccountForm(@PathVariable int id, Model model) {
        Account account = accountRepository.findById(id).orElseThrow();
        model.addAttribute("account", account);
        return "accountEdit"; // Fixed: Points to accountEdit.html
    }

    @GetMapping("/accounts/delete/{id}")
    public String deleteAccount(@PathVariable int id, Model model) {
        try {
            reservationManagerService.deleteAccount(id);
        } catch (IllegalArgumentException e) {
            model.addAttribute("accounts", accountRepository.findAll());
            model.addAttribute("errorMessage", "Could not delete account: " + e);
            return "accounts";
        } catch (Exception e) {
            String error = "deleteAccount Error: ";
            System.out.println(error + e.getMessage());
            logger.error(error, e);
            model.addAttribute("errorMessage", "An unexpected error occurred while saving the account.");
            return "accounts";
        }

        return "redirect:/accounts";
    }

    // --- RESERVATION ENDPOINTS ---

    @GetMapping("/accounts/reservations/{id}")
    public String viewAccountDetails(@PathVariable int id, Model model) {
        Account account = accountRepository.findById(id).orElse(null);
        if (account != null) {
            model.addAttribute("reservations", account.getReservations());
            model.addAttribute("id", id);
            model.addAttribute("accountNumber", account.getAccountNumber());
        }
        return "reservations";
    }

    @GetMapping("/reservations/{id}")
    public String viewReservationDetails(@PathVariable int id, Model model) {
        Reservation reservation = reservationRepository.findById(id).orElse(null);
        model.addAttribute("reservation", reservation);
        return "reservation"; // Resolves to reservation.html
    }

    @GetMapping("/accounts/{id}/reservations/new")
    public String newReservationForm(@PathVariable("id") int account_id, Model model) {
        model.addAttribute("reservation", new ReservationForm());
        model.addAttribute("account_id", account_id);

        Account account = accountRepository.findById(account_id).orElse(null);
        if (account != null) {
            model.addAttribute("accountNumber", account.getAccountNumber());
        }
        return "reservationAdd";
    }

    // New Endpoint: Process the Add Reservation form
    @PostMapping("/reservations/save")
    public String saveReservation(@Valid @ModelAttribute("reservation") ReservationForm form,
                                  BindingResult bindingResult,
                                  @RequestParam int account_id,
                                  Model model) {

        if (bindingResult.hasErrors()) {
            // Re-add accountNumber so the header, hidden input, and cancel button still work
            model.addAttribute("account_id", account_id);
            return "reservationAdd";
        }

        try {

            Account account = accountRepository.findById(account_id).orElse(null);
            if (account != null) {
                model.addAttribute("accountNumber", account.getAccountNumber());
            }

            Reservation reservation;
            String type = form.getReservationType() != null ? form.getReservationType() : "HOTEL";
            String rawNumber = form.getReservationNumber().trim().toUpperCase();
            String expectedPrefix = switch (type) {
                case "CABIN" -> "C";
                case "HOUSE" -> "O";
                default -> "H";
            };

// If the user typed a different valid prefix (e.g., 'C' when 'HOTEL' is selected), reject it
            if (rawNumber.matches("^[CHO].*") && !rawNumber.startsWith(expectedPrefix)) {
                bindingResult.rejectValue("reservationNumber", "error.reservation",
                        type + " reservations must start with '" + expectedPrefix + "'.");
                model.addAttribute("account_id", account_id);
                return "reservationAdd";
            }

            String reservationNumber = rawNumber.startsWith(expectedPrefix)
                    ? rawNumber
                    : expectedPrefix + rawNumber;

            switch (type) {
                case "CABIN" -> {
                    CabinReservation cabin = new CabinReservation();
                    cabin.setFullKitchen(form.getFullKitchen());
                    cabin.setLoft(form.getLoft());
                    reservation = cabin;
                }
                case "HOUSE" -> {
                    HouseReservation house = new HouseReservation();
                    house.setNumberOfFloors(form.getNumberOfFloors());
                    reservation = house;
                }
                default -> {
                    HotelReservation hotel = new HotelReservation();
                    hotel.setKitchenette(form.getKitchenette());
                    reservation = hotel;
                }
            }

            // Copy common fields

            reservation.setReservationNumber(reservationNumber);
            reservation.setReservationType(type);
            reservation.setStartDate(form.getStartDate());
            reservation.setNumberOfNights(form.getNumberOfNights());
            reservation.setLodgingSizeSqFt(form.getLodgingSizeSqFt());
            reservation.setNumberOfBeds(form.getNumberOfBeds());
            reservation.setNumberOfBedrooms(form.getNumberOfBedrooms());
            reservation.setNumberOfBathrooms(form.getNumberOfBathrooms());
            reservation.setPhysicalAddress(form.getPhysicalAddress());
            reservation.setMailingAddress(form.getMailingAddress());

            reservationManagerService.addDraftReservation(account_id, reservation);

        } catch (DuplicateObjectException e) {
            logger.error("Duplicate reservation error: ", e);
            bindingResult.rejectValue("reservationNumber", "error.reservation", e.getMessage());
            model.addAttribute("account_id", account_id);
            model.addAttribute("errorMessage", "Duplicate reservation error: " + e);
            return "reservationAdd";
        } catch (Exception e) {
            String error = "saveReservation Error: ";
            System.out.println(error + e.getMessage());
            logger.error(error, e);
            model.addAttribute("errorMessage", "An unexpected error occurred while saving the reservation.");
            return "reservationAdd";
        }

        return "redirect:/accounts/reservations/" + account_id;
    }

    @GetMapping("/reservations/edit/{id}")
    public String editReservationForm(@PathVariable int id, Model model) {
        Reservation existing = reservationRepository.findById(id).orElseThrow();

        ReservationForm form = new ReservationForm();
        form.setId(existing.getId()); // <-- Add this
        form.setAccountId(existing.getAccount().getId());
        form.setReservationNumber(existing.getReservationNumber());
        form.setReservationType(existing.getReservationType());
        form.setStatus(existing.getStatus());
        form.setStartDate(existing.getStartDate());
        form.setNumberOfNights(existing.getNumberOfNights());
        form.setLodgingSizeSqFt(existing.getLodgingSizeSqFt());
        form.setNumberOfBeds(existing.getNumberOfBeds());
        form.setNumberOfBedrooms(existing.getNumberOfBedrooms());
        form.setNumberOfBathrooms(existing.getNumberOfBathrooms());
        form.setPhysicalAddress(existing.getPhysicalAddress());
        form.setMailingAddress(existing.getMailingAddress());

        if (existing instanceof CabinReservation cabin) {
            form.setFullKitchen(cabin.getFullKitchen());
            form.setLoft(cabin.getLoft());
        } else if (existing instanceof HouseReservation house) {
            form.setNumberOfFloors(house.getNumberOfFloors());
        } else if (existing instanceof HotelReservation hotel) {
            form.setKitchenette(hotel.getKitchenette());
        }

        model.addAttribute("reservation", form);
        return "reservationEdit";
    }

    @PostMapping("/reservations/update")
    public String updateReservation(@Valid @ModelAttribute("reservation") ReservationForm form, BindingResult bindingResult, Model model) {

        if (bindingResult.hasErrors()) {
            return "reservationEdit";
        }

        Reservation existing;

        try {

            existing = reservationRepository.findById(form.getId()).orElseThrow();

            // Update fields directly on the existing managed entity (or recreate if type changed)
            if (existing instanceof CabinReservation cabin) {
                cabin.setFullKitchen(form.getFullKitchen());
                cabin.setLoft(form.getLoft());
            } else if (existing instanceof HouseReservation house) {
                house.setNumberOfFloors(form.getNumberOfFloors());
            } else if (existing instanceof HotelReservation hotel) {
                hotel.setKitchenette(form.getKitchenette());
            }

            existing.setStatus(form.getStatus());
            existing.setStartDate(form.getStartDate());
            existing.setNumberOfNights(form.getNumberOfNights());
            existing.setLodgingSizeSqFt(form.getLodgingSizeSqFt());
            existing.setNumberOfBeds(form.getNumberOfBeds());
            existing.setNumberOfBedrooms(form.getNumberOfBedrooms());
            existing.setNumberOfBathrooms(form.getNumberOfBathrooms());
            existing.setPhysicalAddress(form.getPhysicalAddress());
            existing.setMailingAddress(form.getMailingAddress());

            reservationManagerService.updateReservation(existing);

        } catch (IllegalArgumentException e) {
            logger.error("Reservation error: ", e);
            model.addAttribute("errorMessage", "Reservation error: " + e);
            return "reservationEdit";
        } catch (Exception e) {
            String error = "saveReservation Error: ";
            System.out.println(error + e.getMessage());
            logger.error(error, e);
            model.addAttribute("errorMessage", "An unexpected error occurred while saving the reservation.");
            return "reservationEdit";
        }

        return "redirect:/accounts/reservations/" + existing.getAccount().getId();
    }

    @GetMapping("/reservations/delete/{id}/{account_id}")
    public String deleteReservation(@PathVariable int id, @PathVariable int account_id, Model model) {
        try {
            reservationManagerService.deleteReservation(id);
        } catch (Exception e) {
            String error = "deleteReservation Error: ";
            System.out.println(error + e.getMessage());
            logger.error(error, e);
            model.addAttribute("errorMessage", "An unexpected error occurred while saving the reservation.");
            return "redirect:/accounts/reservations/" + account_id;
        }

        return "redirect:/accounts/reservations/" + account_id;
    }
}