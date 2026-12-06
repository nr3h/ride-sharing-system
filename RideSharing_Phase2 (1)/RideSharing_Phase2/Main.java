import java.util.Scanner;

public class Main {

	public static void main(String[] args) {
		IRideSharingSystem system = new RideSharingSystem();

		System.out.println("Riders loaded: " + system.loadRidersFromCSV("riders_100.csv"));
		System.out.println("Drivers loaded: " + system.loadDriversFromCSV("drivers_30.csv"));
		System.out.println("Rides loaded: " + system.loadRidesFromCSV("rides_40.csv"));

		Scanner input = new Scanner(System.in);
		int choice;

		do {
			printMenu();
			choice = readInt(input, "Enter your choice: ");

			switch (choice) {
				case 0:
					System.out.println("Goodbye!");
					break;

				case 1: // list all riders
					printList(system.getAllRiders());
					break;

				case 2: { // search rider by ID + key comparisons
					int id = readInt(input, "Enter rider ID: ");
					IRider rider = system.searchRiderById(id);
					if (rider == null) {
						System.out.println("Rider not found.");
					} else {
						System.out.println(rider);
					}
					System.out.println("Key comparisons: " + system.nbKeyCompRiderById(id));
					break;
				}

				case 3: // riders by home city
					printList(system.searchRidersByHomeCity(readLine(input, "Enter home city: ")));
					break;

				case 4: // all rides alphabetically
					printList(system.getAllRidesAlphabetically());
					break;

				case 5: { // schedule of a rider or a driver
					int kind = readInt(input, "1 = Rider, 2 = Driver: ");
					int id = readInt(input, "Enter ID: ");
					IPerson person;
					if (kind == 1) {
						person = system.searchRiderById(id);
					} else {
						person = system.searchDriverById(id);
					}
					if (person == null) {
						System.out.println("Not found.");
					} else {
						printList(person.getSchedule().inOrder());
					}
					break;
				}

				case 6: { // size, height and smallest possible height of the nine indexes
					IndexName[] all = IndexName.values();
					for (int i = 0; i < all.length; i++) {
						int n = system.indexSize(all[i]);
						int h = system.indexHeight(all[i]);
						int minH = (int) Math.ceil(Math.log(n + 1) / Math.log(2));
						System.out.println(all[i] + ": size = " + n + ", height = " + h
								+ ", smallest possible height = " + minH);
					}
					break;
				}

				case 7: // add a rider
					addRider(system, input);
					break;

				case 8: { // rides in a pickup-time range
					IDateTime from = readDateTime(input, "From (MM/DD/YYYY HH:MM): ");
					IDateTime to = readDateTime(input, "To (MM/DD/YYYY HH:MM): ");
					printList(system.searchRidesByPickupTimeRange(from, to));
					break;
				}

				case 9: { // available drivers for a time slot
					VehicleType type = readVehicleType(input);
					if (type == null) {
						System.out.println("Invalid vehicle type.");
						break;
					}
					IDateTime start = readDateTime(input, "Start (MM/DD/YYYY HH:MM): ");
					IDateTime end = readDateTime(input, "End (MM/DD/YYYY HH:MM): ");
					try {
						printList(system.findAvailableDrivers(new TimeSlot(start, end), type));
					} catch (IllegalArgumentException e) {
						System.out.println("Invalid time slot.");
					}
					break;
				}

				case 10: // add a ride
					addRide(system, input);
					break;

				case 11: { // cancel a ride
					int rideId = readInt(input, "Enter ride ID: ");
					if (system.cancelRide(rideId)) {
						System.out.println("Ride cancelled.");
					} else {
						System.out.println("Ride not found.");
					}
					break;
				}

				case 12: { // remove a rider
					int riderId = readInt(input, "Enter rider ID: ");
					if (system.removeRider(riderId)) {
						System.out.println("Rider removed.");
					} else {
						System.out.println("Rider not found.");
					}
					break;
				}

				default:
					System.out.println("Invalid choice.");
					break;
			}
		} while (choice != 0);

		input.close();
	}

	private static void printMenu() {
		System.out.println();
		System.out.println("===== Ride-Sharing System =====");
		System.out.println("1. List all riders.");
		System.out.println("2. Search for a rider by ID.");
		System.out.println("3. Search for riders by home city.");
		System.out.println("4. List all rides alphabetically by pickup location.");
		System.out.println("5. Show the schedule of a rider or a driver.");
		System.out.println("6. Show the size and height of each index.");
		System.out.println("7. Add a rider.");
		System.out.println("8. List the rides whose pickup time falls in a range.");
		System.out.println("9. Find available drivers for a time slot.");
		System.out.println("10. Add a ride.");
		System.out.println("11. Cancel a ride.");
		System.out.println("12. Remove a rider.");
		System.out.println("0. Exit the program.");
	}

	private static void addRider(IRideSharingSystem system, Scanner input) {
		int id = readInt(input, "Enter rider ID: ");
		String name = readLine(input, "Enter rider full name: ");
		String email = readLine(input, "Enter email: ");
		String phone = readLine(input, "Enter phone number (10 digits): ");
		String homeCity = readLine(input, "Enter home city: ");
		try {
			Rider rider = new Rider(id, name, email, phone, homeCity);
			if (system.addRider(rider)) {
				System.out.println("Rider added successfully.");
			} else {
				System.out.println("Failed to add rider (duplicate ID).");
			}
		} catch (IllegalArgumentException e) {
			System.out.println("Failed to add rider: " + e.getMessage());
		}
	}

	private static void addRide(IRideSharingSystem system, Scanner input) {
		int rideType = readInt(input, "Ride type (1 = Private, 2 = Shared): ");
		if (rideType != 1 && rideType != 2) {
			System.out.println("Invalid ride type.");
			return;
		}
		String pickupLocation = readLine(input, "Enter pickup location: ");
		String dropoffLocation = readLine(input, "Enter drop-off location: ");
		IDateTime start = readDateTime(input, "Enter pickup date/time (MM/DD/YYYY HH:MM): ");
		IDateTime end = readDateTime(input, "Enter drop-off date/time (MM/DD/YYYY HH:MM): ");

		ITimeSlot slot;
		try {
			slot = new TimeSlot(start, end);
		} catch (IllegalArgumentException e) {
			System.out.println("Invalid time slot.");
			return;
		}

		int newId;
		if (rideType == 1) {
			int riderId = readInt(input, "Enter rider ID: ");
			int driverId = readInt(input, "Enter driver ID: ");
			newId = system.schedulePrivateRide(pickupLocation, dropoffLocation, slot, riderId, driverId);
		} else {
			int count = readInt(input, "How many riders (at least 2)? ");
			if (count < 2) {
				System.out.println("A shared ride needs at least 2 riders.");
				return;
			}
			int[] riderIds = new int[count];
			for (int i = 0; i < count; i++) {
				riderIds[i] = readInt(input, "Enter rider ID " + (i + 1) + ": ");
			}
			int driverId = readInt(input, "Enter driver ID: ");
			newId = system.scheduleSharedRide(pickupLocation, dropoffLocation, slot, riderIds, driverId);
		}

		if (newId != -1) {
			System.out.println("Ride scheduled. Ride ID: " + newId);
		} else {
			System.out.println("Failed to schedule ride.");
		}
	}

	private static String readLine(Scanner input, String prompt) {
		System.out.print(prompt);
		return input.nextLine().trim();
	}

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

	private static IDateTime readDateTime(Scanner input, String prompt) {
		while (true) {
			String line = readLine(input, prompt);
			try {
				return RideSharingSystem.parseDateTime(line);
			} catch (Exception e) {
				System.out.println("Invalid date/time. Example: 10/28/2026 08:45");
			}
		}
	}

	private static VehicleType readVehicleType(Scanner input) {
		String text = readLine(input, "Enter vehicle type (SEDAN, LUXURY_SEDAN, SUV, VAN): ");
		try {
			return VehicleType.valueOf(text.toUpperCase().replace(' ', '_'));
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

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