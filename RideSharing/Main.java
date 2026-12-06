import java.util.Scanner;

/**
 * Command-line menu of the Ride-Sharing System.
 * This is the only class that reads user input or prints output: it calls
 * RideSharingSystem methods and prints whatever they return.
 */
public class Main {

	public static void main(String[] args) {
		IRideSharingSystem system = new RideSharingSystem();

		// Load the three files before showing the menu (riders, then drivers, then rides,
		// because rides need their riders and drivers to exist).
		if (!system.loadRidersFromCSV("riders_100.csv")) {
			System.out.println("Failed to load riders file.");
		}
		if (!system.loadDriversFromCSV("drivers_30.csv")) {
			System.out.println("Failed to load drivers file.");
		}
		if (!system.loadRidesFromCSV("rides_40.csv")) {
			System.out.println("Failed to load rides file.");
		}

		Scanner input = new Scanner(System.in);
		int choice;

		// Keep showing the menu until the user chooses 0.
		do {
			printMenu();
			choice = readInt(input, "Enter your choice: ");

			switch (choice) {
				case 0:
					System.out.println("Goodbye!");
					break;
				case 1:
					printList(system.getAllRiders());
					break;
				case 2:
					printList(system.searchRidersByHomeCity(readLine(input, "Enter home city: ")));
					break;
				case 3:
					printList(system.searchRidersByName(readLine(input, "Enter rider full name: ")));
					break;
				case 4:
					addRider(system, input);
					break;
				case 5:
					printList(system.getAllDrivers());
					break;
				case 6:
					VehicleType type = readVehicleType(input);
					if (type == null) {
						System.out.println("Invalid vehicle type.");
					} else {
						printList(system.searchDriversByVehicleType(type));
					}
					break;
				case 7:
					addDriver(system, input);
					break;
				case 8:
					printList(system.getAllRidesAlphabetically());
					break;
				case 9:
					printList(system.searchRidesByPickupLocation(readLine(input, "Enter pickup location: ")));
					break;
				case 10:
					printList(system.searchRidesByRiderName(readLine(input, "Enter rider full name: ")));
					break;
				case 11:
					printList(system.getSharedRideParticipants(readLine(input, "Enter pickup location: ")));
					break;
				case 12:
					addRide(system, input);
					break;
				default:
					System.out.println("Invalid choice.");
					break;
			}
		} while (choice != 0);

		input.close();
	}

	// Prints the menu options in the exact order required by the project.
	private static void printMenu() {
		System.out.println();
		System.out.println("===== Ride-Sharing System =====");
		System.out.println("1. List all riders.");
		System.out.println("2. Search for riders by home city.");
		System.out.println("3. Search for riders by name.");
		System.out.println("4. Add a rider.");
		System.out.println("5. List all drivers.");
		System.out.println("6. Search for drivers by vehicle type.");
		System.out.println("7. Add a driver.");
		System.out.println("8. List all rides alphabetically by pickup location.");
		System.out.println("9. Search for rides by pickup location.");
		System.out.println("10. Search for rides by rider name.");
		System.out.println("11. List the participants of a shared ride by pickup location.");
		System.out.println("12. Add a ride.");
		System.out.println("0. Exit the program.");
	}

	// Option 4: reads the rider fields, builds a Rider and calls addRider.
	private static void addRider(IRideSharingSystem system, Scanner input) {
		int id = readInt(input, "Enter rider ID: ");
		String name = readLine(input, "Enter rider full name: ");
		String phone = readLine(input, "Enter phone number (10 digits): ");
		String email = readLine(input, "Enter email: ");
		String homeCity = readLine(input, "Enter home city: ");
		try {
			Rider rider = new Rider(id, name, phone, email, homeCity);
			if (system.addRider(rider)) {
				System.out.println("Rider added successfully.");
			} else {
				System.out.println("Failed to add rider (duplicate ID/email or missing data).");
			}
		} catch (IllegalArgumentException e) {
			System.out.println("Failed to add rider: " + e.getMessage());
		}
	}

	// Option 7: reads the driver fields, builds a Driver and calls addDriver.
	private static void addDriver(IRideSharingSystem system, Scanner input) {
		int id = readInt(input, "Enter driver ID: ");
		String name = readLine(input, "Enter driver full name: ");
		String phone = readLine(input, "Enter phone number (10 digits): ");
		String plate = readLine(input, "Enter vehicle plate (e.g., ABC1234): ");
		VehicleType type = readVehicleType(input);
		if (type == null) {
			System.out.println("Failed to add driver: invalid vehicle type.");
			return;
		}
		try {
			Driver driver = new Driver(id, name, phone, plate, type);
			if (system.addDriver(driver)) {
				System.out.println("Driver added successfully.");
			} else {
				System.out.println("Failed to add driver (duplicate ID/plate or missing data).");
			}
		} catch (IllegalArgumentException e) {
			System.out.println("Failed to add driver: " + e.getMessage());
		}
	}

	// Option 12: asks private or shared first, then the fields that ride type needs.
	private static void addRide(IRideSharingSystem system, Scanner input) {
		int rideType = readInt(input, "Ride type (1 = Private, 2 = Shared): ");
		if (rideType != 1 && rideType != 2) {
			System.out.println("Invalid ride type.");
			return;
		}

		String pickupLocation = readLine(input, "Enter pickup location: ");
		IDateTime pickupTime = readDateTime(input, "Enter pickup date/time (MM/DD/YYYY HH:MM): ");
		IDateTime dropoffTime = readDateTime(input, "Enter drop-off date/time (MM/DD/YYYY HH:MM): ");
		String dropoffLocation = readLine(input, "Enter drop-off location: ");
		int driverId = readInt(input, "Enter driver ID: ");

		boolean scheduled;
		if (rideType == 1) {
			// private ride: exactly one rider
			int riderId = readInt(input, "Enter rider ID: ");
			scheduled = system.schedulePrivateRide(pickupLocation, pickupTime, dropoffTime,
					dropoffLocation, riderId, driverId);
		} else {
			// shared ride: more than one rider
			int count = readInt(input, "How many riders (at least 2)? ");
			while (count < 2) {
				count = readInt(input, "A shared ride needs at least 2 riders. How many riders? ");
			}
			int[] riderIds = new int[count];
			for (int i = 0; i < count; i++) {
				riderIds[i] = readInt(input, "Enter rider ID " + (i + 1) + ": ");
			}
			scheduled = system.scheduleSharedRide(pickupLocation, pickupTime, dropoffTime,
					dropoffLocation, riderIds, driverId);
		}

		if (scheduled) {
			System.out.println("Ride scheduled successfully.");
		} else {
			System.out.println("Failed to schedule ride (rider/driver not found, invalid times, or time conflict).");
		}
	}

	// ------------------------------------------------------------------
	// Input helpers: read whole lines so a wrong entry never crashes the program.
	// ------------------------------------------------------------------

	// Reads one line of text.
	private static String readLine(Scanner input, String prompt) {
		System.out.print(prompt);
		return input.nextLine().trim();
	}

	// Keeps asking until the user enters a valid integer.
	private static int readInt(Scanner input, String prompt) {
		while (true) {
			String line = readLine(input, prompt);
			try {
				return Integer.parseInt(line);
			} catch (NumberFormatException e) {
				System.out.println("Please enter a valid number.");
			}
		}
	}

	// Keeps asking until the user enters a valid date/time in the format MM/DD/YYYY HH:MM.
	private static IDateTime readDateTime(Scanner input, String prompt) {
		while (true) {
			String line = readLine(input, prompt);
			try {
				return DateTime.parse(line);
			} catch (IllegalArgumentException e) {
				System.out.println("Invalid date/time. Example: 10/28/2026 08:45");
			}
		}
	}

	// Reads a vehicle type; returns null if the text is not one of the enum values.
	private static VehicleType readVehicleType(Scanner input) {
		String text = readLine(input, "Enter vehicle type (SEDAN, LUXURY_SEDAN, SUV, VAN): ");
		try {
			return VehicleType.valueOf(text.toUpperCase().replace(' ', '_'));
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	// Prints every element's toString(), one per line, or a message if the list is empty.
	private static <T> void printList(LinkedList<T> list) {
		if (list == null || list.empty()) {
			System.out.println("No results found.");
			return;
		}
		list.findFirst();
		while (true) {
			System.out.println(list.retrieve());
			if (list.last()) {
				break;
			}
			list.findNext();
		}
	}
}
