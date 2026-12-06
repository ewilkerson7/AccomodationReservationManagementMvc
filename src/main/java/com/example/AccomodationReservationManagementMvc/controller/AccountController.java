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
        boolean isExisting = account.getAccountNumber() != null
                && accountRepository.existsById(account.getAccountNumber());

        // 2. Return to the appropriate form immediately if validation fails
        if (bindingResult.hasErrors()) {
            return isExisting ? "accountEdit" : "accountAdd";
        }

        try {
            if (isExisting) {
                reservationManagerService.updateAccount(account);
            } else {
                // Safely ensure the account number starts with "A" without cutting off digits
                String rawNumber = account.getAccountNumber().trim();
                String formattedNumber = rawNumber.startsWith("A") ? rawNumber : "A" + rawNumber;
                account.setAccountNumber(formattedNumber);

                reservationManagerService.addAccount(account);
            }
        } catch (DuplicateObjectException e) {
            logger.error("Duplicate account error: ", e);
            bindingResult.rejectValue("accountNumber", "error.account", e.getMessage());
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

    @GetMapping("/accounts/edit/{accountNumber}")
    public String editAccountForm(@PathVariable String accountNumber, Model model) {
        Account account = accountRepository.findById(accountNumber).orElseThrow();
        model.addAttribute("account", account);
        return "accountEdit"; // Fixed: Points to accountEdit.html
    }

    @GetMapping("/accounts/delete/{accountNumber}")
    public String deleteAccount(@PathVariable String accountNumber, Model model) {
        try {
            reservationManagerService.deleteAccount(accountNumber);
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

    @GetMapping("/accounts/reservations/{accountNumber}")
    public String viewAccountDetails(@PathVariable String accountNumber, Model model) {
        Account account = accountRepository.findById(accountNumber).orElse(null);
        if (account != null) {
            model.addAttribute("reservations", account.getReservations());
            model.addAttribute("accountNumber", accountNumber);
        }
        return "reservations";
    }

    @GetMapping("/reservations/{reservationNumber}")
    public String viewReservationDetails(@PathVariable String reservationNumber, Model model) {
        Reservation reservation = reservationRepository.findById(reservationNumber).orElse(null);
        model.addAttribute("reservation", reservation);
        return "reservation"; // Resolves to reservation.html
    }

    // New Endpoint: Serve the Add Reservation form
    @GetMapping("/accounts/{accountNumber}/reservations/new")
    public String newReservationForm(@PathVariable String accountNumber, Model model) {
        model.addAttribute("reservation", new ReservationForm());
        model.addAttribute("accountNumber", accountNumber);
        return "reservationAdd";
    }

    // New Endpoint: Process the Add Reservation form
    @PostMapping("/reservations/save")
    public String saveReservation(@Valid @ModelAttribute("reservation") ReservationForm form,
                                  BindingResult bindingResult,
                                  @RequestParam String accountNumber,
                                  Model model) {

        if (bindingResult.hasErrors()) {
            // Re-add accountNumber so the header, hidden input, and cancel button still work
            model.addAttribute("accountNumber", accountNumber);
            return "reservationAdd";
        }

        try {

            Reservation reservation;
            String reservationNumber;

            String type = form.getReservationType() != null ? form.getReservationType() : "HOTEL";
            switch (type) {
                case "CABIN" -> {
                    CabinReservation cabin = new CabinReservation();
                    cabin.setFullKitchen(form.getFullKitchen());
                    cabin.setLoft(form.getLoft());
                    reservation = cabin;

                    String rawNumber = form.getReservationNumber().trim();
                    reservationNumber = rawNumber.startsWith("C") ? rawNumber : "C" + rawNumber;

                }
                case "HOUSE" -> {
                    HouseReservation house = new HouseReservation();
                    house.setNumberOfFloors(form.getNumberOfFloors());
                    reservation = house;

                    String rawNumber = form.getReservationNumber().trim();
                    reservationNumber = rawNumber.startsWith("O") ? rawNumber : "O" + rawNumber;

                }
                default -> {
                    HotelReservation hotel = new HotelReservation();
                    hotel.setKitchenette(form.getKitchenette());
                    reservation = hotel;

                    String rawNumber = form.getReservationNumber().trim();
                    reservationNumber = rawNumber.startsWith("H") ? rawNumber : "H" + rawNumber;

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

            reservationManagerService.addDraftReservation(accountNumber, reservation);

        } catch (Exception e) {
            String error = "saveReservation Error: ";
            System.out.println(error + e.getMessage());
            logger.error(error, e);
            model.addAttribute("errorMessage", "An unexpected error occurred while saving the reservation.");
            return "reservationAdd";
        }

        return "redirect:/accounts/reservations/" + accountNumber;
    }

    @GetMapping("/reservations/edit/{reservationNumber}")
    public String editReservationForm(@PathVariable String reservationNumber, Model model) {
        Reservation existing = reservationRepository.findById(reservationNumber).orElseThrow();

        ReservationForm form = new ReservationForm();
        form.setAccountNumber(existing.getAccount().getAccountNumber());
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
    public String updateReservation(@Valid @ModelAttribute ReservationForm form, BindingResult bindingResult, Model model) {

        if (bindingResult.hasErrors()) {
            return "reservationEdit";
        }

        Reservation existing;

        try {

            existing = reservationRepository.findById(form.getReservationNumber()).orElseThrow();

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

        } catch (Exception e) {
            String error = "saveReservation Error: ";
            System.out.println(error + e.getMessage());
            logger.error(error, e);
            model.addAttribute("errorMessage", "An unexpected error occurred while saving the reservation.");
            return "updateReservation";
        }

        return "redirect:/accounts/reservations/" + existing.getAccount().getAccountNumber();
    }

    @GetMapping("/reservations/delete/{reservationNumber}/{accountNumber}")
    public String deleteReservation(@PathVariable String reservationNumber, @PathVariable String accountNumber, Model model) {
        try {
            reservationManagerService.deleteReservation(reservationNumber);
        } catch (Exception e) {
            String error = "deleteReservation Error: ";
            System.out.println(error + e.getMessage());
            logger.error(error, e);
            model.addAttribute("errorMessage", "An unexpected error occurred while saving the reservation.");
            return "reservations";
        }

        return "redirect:/accounts/reservations/" + accountNumber;
    }
}