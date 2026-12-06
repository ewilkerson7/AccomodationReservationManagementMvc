package com.example.AccomodationReservationManagementMvc;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class AccomodationReservationManagementMvcApplication {


	private static final org.apache.log4j.Logger logger = org.apache.log4j.Logger.getLogger(AccomodationReservationManagementMvcApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(AccomodationReservationManagementMvcApplication.class, args);


	}

	@GetMapping("/hello")
	public String hello(@RequestParam(defaultValue = "AccomodationReservationManagementMvcApplication World") String name) {
		return String.format("Hello %s!", name);
	}

	/*

    public static void main(String[] args)  {
    /*

* I should be able to run all methods at once or select a single method to run by commenting out calls to the other methods.

* test case to test writing and loading Account files
*  1. set() - create Account with multiple accomodationReservation.
*  2. testcase1() - get and print each AccomodationReservation and Account price
*  3. testcase2() - add and check another AccomodationReservation
*  4. testcase3() - save Account to file
*  5. testcase4() - save Account to file and then read it back into another Account object
*  6. testcase5() - load Account and then edit and check AccomodationReservation
*  7. testcase6() - load Account and then delete and check AccomodationReservation
*  8. testcase7() - try to add duplicate object AccomodationReservation
*  9. testcase8() - try to add illegal load AccomodationReservation
* 10. testcase9() - try to add illegal operation AccomodationReservation
*
* Other tests:
* 1. file does not exists on loading
* 2. file has data in incorrect format
* 3. file is empty
* 4. write() - test writing Account files
* 5. read() - test read Account files



	write();
	read();

	testcase1();
	testcase2();
	testcase3();
	testcase4();
	testcase5();
	testcase6();
	testcase7();
	testcase8();
	testcase9();


}

public static final String EW_FileName() throws IOException {

	final String _fileName = "ew-file-test.json";
	final String _folder = "\\src\\main\\java\\com\\company\\FileJSON\\";
	final Path currentDir = Paths.get(".",_folder);


	if (!Files.isDirectory(currentDir)) {
		Files.createDirectory(currentDir);
	}
	String currDir = currentDir.toString();

	Path fileName = Paths.get(currDir,_fileName);

	if(!Files.exists(fileName)) {
		Files.createFile(fileName);
	}

	return fileName.toString();

}

// create Account with multiple reservations
private static Account setup() {
	Account myAccount = null;
	try {

		// create reservation objects
		Address addr = new Address("1133 Jockey Ct.", "Henrico", "VA", "23231");
		Address addr2 = new Address("65 S Main St", "Rockville", "MD", "23123");
		Address addr3 = new Address("75 S Main St", "Rockville", "MD", "23123");

		CabinAccommodationReservation cabinAccommodationReservation = new CabinAccommodationReservation("C123456789", "draft", "804-999-9991", addr2,  null, LocalDate.of(2028, Month.OCTOBER, 4),  7,  3,  1,  2,  901, true,true);
		HotelAccommodationReservation hotelAccommodationReservation = new HotelAccommodationReservation("H123456789", "draft", "804-999-9992", addr3,  null, LocalDate.of(2028, Month.JANUARY, 10),  7,  2,  1,  1,  600, true);
		HouseAccommodationReservation houseAccommodationReservation = new HouseAccommodationReservation("O123456789", "draft", "804-999-9993", addr3,  null, LocalDate.of(2028, Month.JANUARY, 20),  7,  4,  1,  2,  1200, 4);

		// create Account with cabin and and then add other accomodation reservations
		myAccount = new Account(new User("Earl Wilkerson", addr, "804-222-4012","ewilkerson@gmail.com"), "PH Reunion", cabinAccommodationReservation);
		myAccount.addAccommodationReservation(hotelAccommodationReservation);
		myAccount.addAccommodationReservation(houseAccommodationReservation);

	} catch (Exception e) {
		String error = "Setup failed: ";
		System.out.println(error + e.getMessage());
		System.out.println();
	}

	return myAccount;
}

// get and print each AccomodationReservation and Account price
public static void testcase1()
{
	try
	{
		System.out.println("**************************************");
		System.out.println("Test Case 1: each reservation:");
		System.out.println("**************************************");

		Account myAccount = setup();

		List<AccommodationReservation> list = myAccount.getAccommodationReservations();
		for (AccommodationReservation ar : list) {
			System.out.println(ar);
		}

		System.out.println();
		System.out.println("Price: $" + myAccount.calculatePrice());
		System.out.println();

	} catch (Exception e)
	{

		String error = "Test Case 1 Error: ";
		System.out.println(error + e.getMessage());
		System.out.println();

	}
	System.out.println();
}

// add and check another AccomodationReservation
public static void testcase2()
{
	try
	{
		System.out.println("**************************************");
		System.out.println("Test Case 2: two cabin AccomodationReservations:");
		System.out.println("**************************************");

		Address addr2 = new Address("100 S Main St", "Rockville", "MD", "23123");

		Account myAccount = setup();

		// add second cabin
		CabinAccommodationReservation cabinAccommodationReservation2 = new CabinAccommodationReservation("C223456789", "draft", "804-999-8991", addr2,  null, LocalDate.of(2028, Month.OCTOBER, 4),  7,  3,  1,  2,  901, true,true);
		myAccount.addAccommodationReservation(cabinAccommodationReservation2);

		List<AccommodationReservation> list = myAccount.getAccommodationReservations();
		for (AccommodationReservation ar : list) {
			System.out.println(ar);
		}
		System.out.println();
		System.out.println("Price: $" + myAccount.calculatePrice());
		System.out.println();

	} catch (Exception e)
	{
		String error = "Test Case 2 Error: ";
		System.out.println(error + e.getMessage());
		System.out.println();
	}
	System.out.println();
}

// save Account to file
public static void testcase3()
{
	try
	{
		System.out.println("**************************************");
		System.out.println("Test Case 3: save to file:");
		System.out.println("**************************************");

		Account myAccount = setup();
		myAccount.saveToFile(EW_FileName());

		List<AccommodationReservation> list = myAccount.getAccommodationReservations();
		for (AccommodationReservation ar : list) {
			System.out.println(ar);
		}

		System.out.println();
		System.out.println("Price: $" + myAccount.calculatePrice());
		System.out.println();

	} catch (Exception e)
	{
		String error = "Test Case 3 Error: ";
		System.out.println(error + e.getMessage());
		System.out.println();
	}
	System.out.println();
}

// save Account to file and then read it back into another Account object
public static void testcase4()
{
	try
	{
		System.out.println("**************************************");
		System.out.println("Test Case 4: load from file:");
		System.out.println("**************************************");

		// create and save file
		Account setAccount = setup();
		setAccount.saveToFile(EW_FileName());

		// load
		Account myAccount = new Account(EW_FileName());

		List<AccommodationReservation> list = myAccount.getAccommodationReservations();
		for (AccommodationReservation ar : list) {
			System.out.println(ar);
		}

		System.out.println();
		System.out.println("Price: $" + myAccount.calculatePrice());
		System.out.println();

	} catch (Exception e)
	{
		String error = "Test Case 4 Error: ";
		System.out.println(error + e.getMessage());
		System.out.println();
	}
	System.out.println();
}

// load Account and then edit and check AccomodationReservation
public static void testcase5()
{
	try
	{
		System.out.println("**************************************");
		System.out.println("Test Case 5: edit AccomodationReservations:");
		System.out.println("**************************************");

		ArrayList<String> conflist = new ArrayList<>();
		Address addr2 = new Address("100 S Main St", "Rockville", "MD", "23123");

		// create and save file
		Account setAccount = setup();
		setAccount.saveToFile(EW_FileName());

		// load
		Account myAccount = new Account(EW_FileName());

		List<AccommodationReservation> list = myAccount.getAccommodationReservations();
		for (AccommodationReservation ar : list) {
			System.out.println(ar);
			conflist.add(ar.getConfirmationNumber());
		}

		System.out.println();
		System.out.println("Price: $" + myAccount.calculatePrice());
		System.out.println();

		System.out.println("Start Edit");
		System.out.println();

		CabinAccommodationReservation cabinAccommodationReservation = new CabinAccommodationReservation("C123456789", "draft", "804-999-8991", addr2,  null, LocalDate.of(2029, Month.OCTOBER, 4),  7,  3,  2,  2,  1500, true,true);
		myAccount.updateAccommodationReservation(cabinAccommodationReservation);

		conflist.clear();
		list = myAccount.getAccommodationReservations();
		for (AccommodationReservation ar : list) {
			System.out.println(ar);
			conflist.add(ar.getConfirmationNumber());
		}


		System.out.println();
		System.out.println("Price: $" + myAccount.calculatePrice());
		System.out.println();

	} catch (Exception e)
	{
		String error = "Test Case 5 Error: ";
		System.out.println(error + e.getMessage());
		System.out.println();
	}
	System.out.println();
}

// load Account and then delete and check AccomodationReservation
public static void testcase6()
{
	try
	{
		System.out.println("**************************************");
		System.out.println("Test Case 6: delete AccomodationReservations:");
		System.out.println("**************************************");

		ArrayList<String> conflist = new ArrayList<>();

		// create and save file
		Account setAccount = setup();
		setAccount.saveToFile(EW_FileName());

		// load
		Account myAccount = new Account(EW_FileName());

		List<AccommodationReservation> list = myAccount.getAccommodationReservations();
		for (AccommodationReservation ar : list) {
			System.out.println(ar);
			conflist.add(ar.getConfirmationNumber());
		}


		System.out.println();
		System.out.println("Price: $" + myAccount.calculatePrice());
		System.out.println();

		System.out.println("Start Deletes");
		System.out.println();

		while (!conflist.isEmpty()) {
			myAccount.deleteAccommodationReservation(conflist.get(0));
			conflist.remove(0);
		}

		if (myAccount.getAccommodationReservations().isEmpty())
			System.out.println("All reservations deleted");
		else
			System.out.println("Reservation left="+myAccount.getAccommodationReservations().size());

		System.out.println();

	} catch (Exception e)
	{
		String error = "Test Case 6 Error: ";
		System.out.println(error + e.getMessage());
		System.out.println();
	}
	System.out.println();
}

// try to add duplicate object AccomodationReservation
public static void testcase7()
{
	try
	{
		System.out.println("**************************************");
		System.out.println("Test Case 7: AccomodationReservation exists:");
		System.out.println("**************************************");

		Address addr = new Address("1133 Jockey Ct.", "Henrico", "VA", "23231");
		Address addr2 = new Address("65 S Main St", "Rockville", "MD", "23123");

		CabinAccommodationReservation cabinAccommodationReservation = new CabinAccommodationReservation("C123456789", "draft", "804-999-9991", addr2,  null, LocalDate.of(2028, Month.OCTOBER, 4),  7,  3,  1,  2,  901, true,true);

		Account myAccount = new Account(new User("Mike", addr, "804-222-4012","ewilkerson@gmail.com"), "PH Reunion", cabinAccommodationReservation);

		// add second cabin
		CabinAccommodationReservation cabinAccommodationReservation2 = new CabinAccommodationReservation("C123456789", "draft", "804-999-9991", addr2,  null, LocalDate.of(2028, Month.OCTOBER, 4),  7,  3,  1,  2,  901, true,true);
		myAccount.addAccommodationReservation(cabinAccommodationReservation2);


	} catch (Exception e)
	{
		String error = "Test Case 7 Error: ";
		System.out.println(error + e.getMessage());
		System.out.println();
	}
	System.out.println();
}

// try to add illegal load AccomodationReservation
public static void testcase8()
{
	try
	{
		System.out.println("**************************************");
		System.out.println("Test Case 8: AccomodationReservation is illegal load:");
		System.out.println("**************************************");

		String fileName = "";

		// create and save file
		Account setAccount = setup();
		setAccount.saveToFile(fileName);

	} catch (Exception e)
	{
		String error = "Test Case 8 Error: ";
		System.out.println(error + e.getMessage());
		System.out.println();
	}
	System.out.println();
}

// try to add illegal operation AccomodationReservation
public static void testcase9()
{
	try
	{
		System.out.println("**************************************");
		System.out.println("Test Case 9: AccomodationReservation is illegal operation:");
		System.out.println("**************************************");

		Address addr = new Address("1133 Jockey Ct.", "Henrico", "VA", "23231");
		Address addr2 = new Address("65 S Main St", "Rockville", "MD", "23123");

		CabinAccommodationReservation cabinAccommodationReservation = new CabinAccommodationReservation("C123456789", "ddraft", "804-999-9991", addr2,  null, LocalDate.of(2028, Month.OCTOBER, 4),  7,  3,  1,  2,  901, true,true);


	} catch (Exception e)
	{
		String error = "Test Case 9 Error: ";
		System.out.println(error + e.getMessage());
		System.out.println();
	}
	System.out.println();
}

public static void write() {
	System.out.println("**************************************");
	System.out.println("Write:");
	System.out.println("**************************************");
	System.out.println();

	try {

		Account myAccount = setup();

		// print Account data using toString()
		System.out.println();
		System.out.println(myAccount);

		// print Account data formatted
		System.out.println();
		System.out.println(myAccount.toStringFormatted());

		// write trip to file
		myAccount.saveToFile(EW_FileName());

	} catch (RuntimeException e)
	{
		String error = "Write setup failed: ";
		System.out.println(error + e.getMessage());
		System.out.println();
	} catch (FileNotFoundException e) {
		String error = "FileNotFoundException: ";
		System.out.println(error + e.getMessage());
		System.out.println();

	} catch (IOException e) {
		String error = "IOException: ";
		System.out.println(error + e.getMessage());
		System.out.println();

	}

	System.out.println();

}

public static void read() {
	System.out.println("**************************************");
	System.out.println("Read:");
	System.out.println("**************************************");
	System.out.println();

	try {

		ManageAccount org = new ManageAccount();
		org.openFromFile(EW_FileName());  // loads trip

		Account myAccount = org.getAccount();
		System.out.println(myAccount.toString());

		// print Trip data formatted
		System.out.println();
		System.out.println(myAccount.toStringFormatted());

	}catch (Exception e) {
		String error = "Read failed: ";
		System.out.println(error + e.getMessage());
		System.out.println();
	}

	System.out.println();

}



	 */
}
