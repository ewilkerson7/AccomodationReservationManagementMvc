package com.example.AccomodationReservationManagementMvc;

import com.example.AccomodationReservationManagementMvc.model.Account;
import com.example.AccomodationReservationManagementMvc.service.ReservationManagerService;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@DisplayName("AccomodationReservationManagementMvcApplication Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AccomodationReservationManagementMvcApplicationTests {

	private static final org.apache.log4j.Logger logger = org.apache.log4j.Logger.getLogger(AccomodationReservationManagementMvcApplicationTests.class);
	private Account account;

	@Test
	void contextLoads() {

	}

	@BeforeAll
	static void start() {
		System.out.println("======= Starting AccomodationReservationManagementMvcApplication Tests ========");
		System.out.println();
	}

	@BeforeEach
	void setUp() {
	}

	@AfterEach
	void tearDown() {
	}
	@AfterAll
	static void end() {
		System.out.println("======= AccomodationReservationManagementMvcApplication Tests Ended ========Tests ended");
		System.out.println();
	}

	@DisplayName("AccountTest")
	@Order(1)
	@Test
	void accountTest() {

		int testCaseNum = 1;
		String shirtPrice = "WN";

		int theNeck =  1; //Integer.parseInt(shirtOrder.getNeck());
		int theWaist = 1; //Integer.parseInt(shirtOrder.getWaist());

		float expected = 450.0F;
		float actual = theWaist * theNeck;
		float delta = 0.0000001F;
		testPrintlnPass(testCaseNum, shirtPrice, String.valueOf(expected), String.valueOf(actual));
		assertEquals(expected, actual,delta, "Account");

	}

	String[] msgTestLists(String shirtPrice, String expected, String actual) {

		String[] messageTestLists = new String[6];

		switch (shirtPrice) {
			case "WN":
				messageTestLists[0] = "Waist, Neck";
				messageTestLists[1] = "Take waist size * length from neck to waist.";
				messageTestLists[2] = "R1.1";
				messageTestLists[3] = "   1. float sqInches = theWaist * theNeck;";
				messageTestLists[4] = "The multiplies is " + expected;
				messageTestLists[5] = "The multiplies is " + actual;
				break;
			case "SI":
				messageTestLists[0] = "Square Inches";
				messageTestLists[1] = "We charge 0.09 for each square inch, so it takes the value from above and multiplies by 0.09.";
				messageTestLists[2] = "R1.2";
				messageTestLists[3] = "   1. double cost = sqInches * 0.09;";
				messageTestLists[4] = "The multiplies is " + expected;
				messageTestLists[5] = "The multiplies is " + actual;
				break;
			case "CO":
				messageTestLists[0] = "Collar";
				messageTestLists[1] = "If the user selects for a collar it adds 2 to the cost";
				messageTestLists[2] = "R1.3";
				messageTestLists[3] = "   1. if (shirtOrder.getCollar()) cost = cost + 2.0;";
				messageTestLists[4] = "The adds is " + expected;
				messageTestLists[5] = "The adds is " + actual;
				break;
			case "SL":
				messageTestLists[0] = "Sleeves";
				messageTestLists[1] = "If the user selects long sleeves it adds 5 to the cost";
				messageTestLists[2] = "R1.4";
				messageTestLists[3] = "   1. if (shirtOrder.getSleeve()) cost = cost + 5.0;";
				messageTestLists[4] = "The adds is " + expected;
				messageTestLists[5] = "The adds is " + actual;
				break;
			case "CU":
				messageTestLists[0] = "Currency";
				messageTestLists[1] = "By default it computes it in US Dollars, if the user selected Euros it multiples the value by 0.88.";
				messageTestLists[2] = "R1.5";
				messageTestLists[3] = "   1. if (shirtOrder.getCurrency().contains(\"Euro\")) cost = cost * 0.88;";
				messageTestLists[4] = "The multiplies is " + expected;
				messageTestLists[5] = "The multiplies is " + actual;
				break;
			case "SPC":
				messageTestLists[0] = "Shirt Price Calculator";
				messageTestLists[1] = "The price is shown to the user.";
				messageTestLists[2] = "R1.6";
				messageTestLists[3] = "   1. float sqInches = theWaist * theNeck;\n" +
						"   2. double cost = sqInches * 0.09;\n" +
						"   3. if (shirtOrder.getCollar()) cost = cost + 2.0;\n" +
						"   4. if (shirtOrder.getSleeve()) cost = cost + 5.0;\n" +
						"   5. if (shirtOrder.getCurrency().contains(\"Euro\")) cost = cost * 0.88;";
				messageTestLists[4] = expected;
				messageTestLists[5] = actual;
				break;
		}

		return messageTestLists;

	}

	void testPrintlnPass(int testCaseNum, String shirtPrice, String expected, String actual){

		String[] messageTestLists = msgTestLists(shirtPrice, expected, actual);

		System.out.println("4.2." + testCaseNum + " Test Case " + testCaseNum + ": " + messageTestLists[0]);
		System.out.println("Description: " + messageTestLists[1]);
		System.out.println("Requirements: " + messageTestLists[2]);
		System.out.println("Prerequisites: N/A");
		System.out.println("Steps:");
		System.out.println(messageTestLists[3]);
		System.out.println("Expected Results: " + messageTestLists[4]);
		System.out.println("Actual Results: " + messageTestLists[5]);
		boolean boolVal = actual.equals(expected);
		System.out.println("Pass/Fail: " + (boolVal ? "Pass" : "Fail"));
		System.out.println();

	}

	void testPrintlnFail(int testCaseNum, String shirtPrice, String expected, String actual, String messageFail){

		String[] messageTestLists = msgTestLists(shirtPrice, expected, actual);

		System.out.println("6." + testCaseNum + " Finding " + testCaseNum);
		System.out.println("Test Case: TC" + testCaseNum + " - " + messageTestLists[0]);
		System.out.println("Description: " + messageTestLists[1]);
		System.out.println("Failing Requirements: " + messageTestLists[2]);
		System.out.println("Prerequisites: N/A");
		System.out.println("Steps:");
		System.out.println(messageTestLists[3]);
		System.out.println("Expected Results: " + messageTestLists[4]);
		System.out.println("Actual Results: " + messageTestLists[5]);
		boolean boolVal = actual.equals(expected);
		System.out.println("Pass/Fail: " + (boolVal ? "Pass" : "Fail"));
		System.out.println("Defect: " + (boolVal ? "No defect." : "Yes defect."));
		System.out.println("Screenshot of failure: " + (boolVal ? "" : String.format("%1$s\n" +
				"                       Expected: %2$s\n" +
				"                       Actual: %3$s", messageFail, expected, actual)));
		System.out.println();

	}

}
