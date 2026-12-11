package com.example.AccomodationReservationManagementMvc;

import com.example.AccomodationReservationManagementMvc.exception.DuplicateObjectException;
import com.example.AccomodationReservationManagementMvc.exception.IllegalOperationException;
import com.example.AccomodationReservationManagementMvc.exception.IllegalOperationException2;
import com.example.AccomodationReservationManagementMvc.model.*;
import com.example.AccomodationReservationManagementMvc.repository.AccountRepository;
import com.example.AccomodationReservationManagementMvc.repository.ReservationRepository;
import com.example.AccomodationReservationManagementMvc.service.ReservationManagerService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@DisplayName("AccomodationReservationManagementMvcApplication Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AccomodationReservationManagementMvcApplicationTests {
	private static final String letterEqual8 = "=".repeat(8);
	private static final String letterEqual80 = "=".repeat(80);

    @Autowired
    private ReservationManagerService reservationManagerService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    private Account testAccount;


    @BeforeAll
    static void start() {
		System.out.println();
		System.out.println(letterEqual80);
		System.out.println(String.format("%s Starting AccomodationReservationManagementMvcApplication Tests %s", letterEqual8, letterEqual8));
        System.out.println();
    }

    @BeforeEach
    void setUp() {
        // Create and save a baseline account before each test
        testAccount = new Account();
        testAccount.setAccountNumber("A100000001");
        testAccount.setMailingAddress("123 Main St, Anytown, USA");
        testAccount.setEmailAddress("testuser@example.com");
        testAccount.setPhoneNumber("123-456-7890");
        testAccount = reservationManagerService.addAccount(testAccount);
    }

    @AfterEach
    void tearDown() {
    }

    @AfterAll
    static void end() {
		System.out.println();
		System.out.println(String.format("%s AccomodationReservationManagementMvcApplication Tests Ended %s", letterEqual8, letterEqual8));
		System.out.println(letterEqual80);
		System.out.println();
    }

    // =========================================================================
    // ACCOUNT TESTS
    // =========================================================================

    @Test
    @DisplayName("Account: Auto-prepend 'A' to account number and save successfully")
    @Order(1)
    void testAddAccountSuccess(TestInfo testInfo) {
		testPrintlnPass(testInfo);

        Account account = new Account();
        account.setAccountNumber("A987654320"); // Missing 'A' prefix
        account.setMailingAddress("456 Oak Ave");
        account.setEmailAddress("jane@example.com");
        account.setPhoneNumber("(555) 123-4567");

        Account saved = reservationManagerService.addAccount(account);

        assertNotNull(saved.getId());
        assertEquals("A987654320", saved.getAccountNumber());
        assertEquals("jane@example.com", saved.getEmailAddress());
    }

    @Test
    @DisplayName("Account: Throw DuplicateObjectException on duplicate account number")
	@Order(2)
    void testAddDuplicateAccountThrowsException(TestInfo testInfo) {
		testPrintlnPass(testInfo);

		Account duplicate = new Account();
        duplicate.setAccountNumber("A100000001"); // Matches setUp() account
        duplicate.setMailingAddress("789 Pine Rd");
        duplicate.setEmailAddress("dup@example.com");
        duplicate.setPhoneNumber("555-999-8888");

        assertThrows(DuplicateObjectException.class, () -> {
            reservationManagerService.addAccount(duplicate);
        });
    }

    @Test
    @DisplayName("Account: Update existing account details")
	@Order(3)
    void testUpdateAccount(TestInfo testInfo) {
		testPrintlnPass(testInfo);

		testAccount.setMailingAddress("999 Updated Blvd");
        testAccount.setPhoneNumber("111-222-3333");

        Account updated = reservationManagerService.updateAccount(testAccount);

        assertEquals("999 Updated Blvd", updated.getMailingAddress());
        assertEquals("111-222-3333", updated.getPhoneNumber());
    }

    @Test
    @DisplayName("Account: Model setter validation rejects blank fields")
	@Order(4)
    void testAccountValidation(TestInfo testInfo) {
		testPrintlnPass(testInfo);

		Account invalidAccount = new Account();
        assertThrows(IllegalArgumentException.class, () -> invalidAccount.setAccountNumber("   "));
        assertThrows(IllegalArgumentException.class, () -> invalidAccount.setEmailAddress(""));
        assertThrows(IllegalArgumentException.class, () -> invalidAccount.setPhoneNumber(null));
    }

    // =========================================================================
    // CABIN RESERVATION TESTS
    // =========================================================================

    @Test
    @DisplayName("CabinReservation: Create draft and calculate completed price (with kitchen & extra baths)")
	@Order(5)
    void testCabinReservationLifecycleAndPricing(TestInfo testInfo) {
		testPrintlnPass(testInfo);

		CabinReservation cabin = new CabinReservation();
        cabin.setReservationNumber("C00000001");
        cabin.setReservationType("CABIN");
        cabin.setPhysicalAddress("100 Forest Trail");
        cabin.setMailingAddress("123 Main St");
        cabin.setStartDate(LocalDate.now().plusDays(10));
        cabin.setNumberOfNights(3);
        cabin.setLodgingSizeSqFt(1200); // > 900 sq ft (+$15)
        cabin.setNumberOfBeds(4);
        cabin.setNumberOfBedrooms(2);
        cabin.setNumberOfBathrooms(3);  // 2 extra bathrooms (+$10)
        cabin.setFullKitchen(true);     // Full kitchen (+$20)
        cabin.setLoft(true);

        Reservation savedDraft = reservationManagerService.addDraftReservation(testAccount.getId(), cabin);
        assertEquals("DRAFT", savedDraft.getStatus());
        assertNull(savedDraft.getReservationPrice());

        // Complete reservation to trigger price calculation:
        // Base ($120) + Size > 900 ($15) + Full Kitchen ($20) + 2 Extra Baths ($10) = $165/night * 3 nights = $495.0
        savedDraft.setStatus("COMPLETED");
        Reservation completed = reservationManagerService.updateReservation(savedDraft);

        assertEquals("COMPLETED", completed.getStatus());
        assertEquals(495.0, completed.getReservationPrice(), 0.001);
        assertTrue(((CabinReservation) completed).getLoft());
    }

    // =========================================================================
    // HOTEL RESERVATION TESTS
    // =========================================================================

    @Test
    @DisplayName("HotelReservation: Verify default room constraints and completed price (with kitchenette)")
	@Order(6)
    void testHotelReservationDefaultsAndPricing(TestInfo testInfo) {
		testPrintlnPass(testInfo);

		HotelReservation hotel = new HotelReservation();

        // Verify constructor defaults
        assertEquals(1, hotel.getNumberOfBedrooms());
        assertEquals(1, hotel.getNumberOfBathrooms());
        assertEquals(2, hotel.getNumberOfBeds());

        hotel.setReservationNumber("H00000001");
        hotel.setReservationType("HOTEL");
        hotel.setPhysicalAddress("500 Downtown Plaza");
        hotel.setMailingAddress("123 Main St");
        hotel.setStartDate(LocalDate.now().plusDays(5));
        hotel.setNumberOfNights(2);
        hotel.setLodgingSizeSqFt(600); // <= 900 sq ft ($0 size fee)
        hotel.setKitchenette(true);    // Kitchenette (+$10)

        Reservation savedDraft = reservationManagerService.addDraftReservation(testAccount.getId(), hotel);

        // Complete reservation to trigger price calculation:
        // Base ($120) + Hotel Flat Fee ($50) + Kitchenette ($10) = $180/night * 2 nights = $360.0
        savedDraft.setStatus("COMPLETED");
        Reservation completed = reservationManagerService.updateReservation(savedDraft);

        assertEquals("COMPLETED", completed.getStatus());
        assertEquals(360.0, completed.getReservationPrice(), 0.001);
    }

    // =========================================================================
    // HOUSE RESERVATION TESTS
    // =========================================================================

    @Test
    @DisplayName("HouseReservation: Validate floors, create draft, and calculate completed price")
	@Order(7)
    void testHouseReservationLifecycleAndPricing(TestInfo testInfo) {
		testPrintlnPass(testInfo);

		HouseReservation house = new HouseReservation();

        // Validate numberOfFloors > 0 rule
        assertThrows(IllegalArgumentException.class, () -> house.setNumberOfFloors(0));

        house.setReservationNumber("O00000001");
        house.setReservationType("HOUSE");
        house.setPhysicalAddress("742 Evergreen Terrace");
        house.setMailingAddress("123 Main St");
        house.setStartDate(LocalDate.now().plusDays(14));
        house.setNumberOfNights(4);
        house.setLodgingSizeSqFt(2000); // > 900 sq ft (+$15)
        house.setNumberOfBeds(5);
        house.setNumberOfBedrooms(4);
        house.setNumberOfBathrooms(3);
        house.setNumberOfFloors(2);

        Reservation savedDraft = reservationManagerService.addDraftReservation(testAccount.getId(), house);

        // Complete reservation to trigger price calculation:
        // Base ($120) + Size > 900 ($15) = $135/night * 4 nights = $540.0
        savedDraft.setStatus("COMPLETED");
        Reservation completed = reservationManagerService.updateReservation(savedDraft);

        assertEquals("COMPLETED", completed.getStatus());
        assertEquals(540.0, completed.getReservationPrice(), 0.001);
        assertEquals(2, ((HouseReservation) completed).getNumberOfFloors());
    }

    // =========================================================================
    // RESERVATION BUSINESS RULES & EDGE CASES
    // =========================================================================

    @Test
    @DisplayName("Reservation: Reject past start dates and invalid statuses")
	@Order(8)
    void testReservationValidationRules(TestInfo testInfo) {
		testPrintlnPass(testInfo);

		CabinReservation cabin = new CabinReservation();

        assertThrows(IllegalArgumentException.class, () -> {
            cabin.setStartDate(LocalDate.now().minusDays(1));
        });

        assertThrows(IllegalOperationException2.class, () -> {
            cabin.setStatus("INVALID_STATUS");
        });
    }

    @Test
    @DisplayName("Reservation: Allow cancelling a future draft reservation")
	@Order(9)
    void testCancelFutureReservation(TestInfo testInfo) {
		testPrintlnPass(testInfo);

		HotelReservation hotel = new HotelReservation();
        hotel.setReservationNumber("H00000099");
        hotel.setReservationType("HOTEL");
        hotel.setPhysicalAddress("200 Ocean Dr");
        hotel.setMailingAddress("123 Main St");
        hotel.setStartDate(LocalDate.now().plusDays(7));
        hotel.setNumberOfNights(2);
        hotel.setLodgingSizeSqFt(500);

        Reservation draft = reservationManagerService.addDraftReservation(testAccount.getId(), hotel);
        draft.setStatus("CANCELLED");

        Reservation cancelled = reservationManagerService.updateReservation(draft);
        assertEquals("CANCELLED", cancelled.getStatus());
    }

    @Test
    @DisplayName("Reservation: Prevent cancelling a reservation starting today")
	@Order(10)
    void testCancelReservationStartingTodayThrowsException(TestInfo testInfo) {
		testPrintlnPass(testInfo);

		HotelReservation hotel = new HotelReservation();
        hotel.setReservationNumber("H00000088");
        hotel.setReservationType("HOTEL");
        hotel.setPhysicalAddress("200 Ocean Dr");
        hotel.setMailingAddress("123 Main St");
        hotel.setStartDate(LocalDate.now()); // Allowed by setter, but cannot be cancelled
        hotel.setNumberOfNights(2);
        hotel.setLodgingSizeSqFt(500);

        Reservation draft = reservationManagerService.addDraftReservation(testAccount.getId(), hotel);
        draft.setStatus("CANCELLED");

        assertThrows(IllegalOperationException.class, () -> {
            reservationManagerService.updateReservation(draft);
        });
    }

    @Test
    @DisplayName("Reservation: Prevent modifying an already COMPLETED reservation")
	@Order(11)
    void testCannotModifyCompletedReservation(TestInfo testInfo) {
		testPrintlnPass(testInfo);

		HouseReservation house = new HouseReservation();
        house.setReservationNumber("O00000077");
        house.setReservationType("HOUSE");
        house.setPhysicalAddress("88 Lakeview");
        house.setMailingAddress("123 Main St");
        house.setStartDate(LocalDate.now().plusDays(3));
        house.setNumberOfNights(1);
        house.setLodgingSizeSqFt(800);
        house.setNumberOfFloors(1);

        Reservation draft = reservationManagerService.addDraftReservation(testAccount.getId(), house);
        draft.setStatus("COMPLETED");
        Reservation completed = reservationManagerService.updateReservation(draft);

        // Attempt to modify after completion
        completed.setNumberOfNights(5);
        Reservation result = reservationManagerService.updateReservation(completed);

        assertNull(result);
    }


    void testPrintlnPass(TestInfo testInfo) {

		String letterEqual110 = "=".repeat(110);
		int orderNumber = testInfo.getTestMethod()
                .map(method -> method.getAnnotation(Order.class))
                .map(Order::value)
                .orElse(0);

		String displayName = testInfo.getDisplayName();

		System.out.println();
		System.out.println(letterEqual110);
		System.out.println();
		System.out.println("Test Case " + orderNumber);
		System.out.println();
		System.out.println(displayName);
		System.out.println();
		System.out.println(letterEqual110);
		System.out.println();
    }
}
