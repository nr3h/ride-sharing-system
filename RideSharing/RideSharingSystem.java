import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * The Ride-Sharing System. Coordinates RiderList, DriverList and RideList
 * and enforces the system rules:
 *  - unique rider IDs, driver IDs and vehicle plates,
 *  - riders/driver must exist before a ride is scheduled,
 *  - no time conflict for any rider or for the driver,
 *  - cascade deletion of rides when a rider or driver is removed.
 * Search methods return their results (they never print).
 *
 * Every scheduled ride is also stored in the ride history of its driver and
 * of each of its riders; conflict checks are done against those histories.
 */
public class RideSharingSystem implements IRideSharingSystem {

	private RiderList riders;
	private DriverList drivers;
	private RideList rides;

	public RideSharingSystem() {
		riders = new RiderList();
		drivers = new DriverList();
		rides = new RideList();
	}

	// =====================================================================
	// CSV loading
	// =====================================================================

	/**
	 * Loads riders from a CSV file with lines: riderId,name,email,phoneNumber,homeCity
	 * Invalid lines (bad phone, missing fields, duplicate ID) are skipped.
	 * Returns false only if the file cannot be opened.
	 */
	public boolean loadRidersFromCSV(String ridersFilePath) {
		Scanner input;
		try {
			input = new Scanner(new File(ridersFilePath));
		} catch (FileNotFoundException e) {
			return false;
		}
		while (input.hasNextLine()) {
			String[] fields = cleanLine(input.nextLine()).split(",");
			if (fields.length != 5) {
				continue;                       // empty or malformed line
			}
			try {
				int id = Integer.parseInt(fields[0].trim());
				String name = fields[1].trim();
				String email = fields[2].trim();
				String phone = fields[3].trim();  // kept as String so the leading 0 is not lost
				String homeCity = fields[4].trim();
				addRider(new Rider(id, name, phone, email, homeCity));
			} catch (IllegalArgumentException e) {
				// bad number or invalid phone: skip this line
			}
		}
		input.close();
		return true;
	}

	/**
	 * Loads drivers from a CSV file with lines: driverId,name,phoneNumber,vehiclePlate,vehicleType
	 * Invalid lines (bad phone/plate/type, duplicate ID or plate) are skipped.
	 * Returns false only if the file cannot be opened.
	 */
	public boolean loadDriversFromCSV(String driversFilePath) {
		Scanner input;
		try {
			input = new Scanner(new File(driversFilePath));
		} catch (FileNotFoundException e) {
			return false;
		}
		while (input.hasNextLine()) {
			String[] fields = cleanLine(input.nextLine()).split(",");
			if (fields.length != 5) {
				continue;
			}
			try {
				int id = Integer.parseInt(fields[0].trim());
				String name = fields[1].trim();
				String phone = fields[2].trim();
				String plate = fields[3].trim();
				// accept "LUXURY_SEDAN" and also "LUXURY SEDAN"
				VehicleType type = VehicleType.valueOf(fields[4].trim().toUpperCase().replace(' ', '_'));
				addDriver(new Driver(id, name, phone, plate, type));
			} catch (IllegalArgumentException e) {
				// bad number, phone, plate or vehicle type: skip this line
			}
		}
		input.close();
		return true;
	}

	/**
	 * Loads rides from a CSV file with lines:
	 * rideType,pickupLocation,pickupDateTime,dropoffDateTime,dropoffLocation,driverId,riderIds
	 * Each ride goes through schedulePrivateRide / scheduleSharedRide, so the same
	 * existence and conflict rules apply; rides that break a rule are skipped.
	 * Must be called after riders and drivers are loaded.
	 * Returns false only if the file cannot be opened.
	 */
	public boolean loadRidesFromCSV(String ridesFilePath) {
		Scanner input;
		try {
			input = new Scanner(new File(ridesFilePath));
		} catch (FileNotFoundException e) {
			return false;
		}
		while (input.hasNextLine()) {
			String[] fields = cleanLine(input.nextLine()).split(",");
			if (fields.length != 7) {
				continue;
			}
			try {
				String rideType = fields[0].trim().toUpperCase();
				String pickupLocation = fields[1].trim();
				IDateTime pickupTime = DateTime.parse(fields[2]);
				IDateTime dropoffTime = DateTime.parse(fields[3]);
				String dropoffLocation = fields[4].trim();
				int driverId = Integer.parseInt(fields[5].trim());

				// rider IDs are separated by ';'
				String[] idTexts = fields[6].trim().split(";");
				int[] riderIds = new int[idTexts.length];
				for (int i = 0; i < idTexts.length; i++) {
					riderIds[i] = Integer.parseInt(idTexts[i].trim());
				}

				if (rideType.equals("PRIVATE") && riderIds.length == 1) {
					schedulePrivateRide(pickupLocation, pickupTime, dropoffTime, dropoffLocation,
							riderIds[0], driverId);
				} else if (rideType.equals("SHARED")) {
					scheduleSharedRide(pickupLocation, pickupTime, dropoffTime, dropoffLocation,
							riderIds, driverId);
				}
				// any other ride type is ignored
			} catch (IllegalArgumentException e) {
				// bad number or bad date/time: skip this line
			}
		}
		input.close();
		return true;
	}

	// Helper for the CSV loaders: removes a possible byte-order mark and surrounding spaces.
	private String cleanLine(String line) {
		return line.replace("﻿", "").trim();
	}

	// =====================================================================
	// Riders
	// =====================================================================

	/**
	 * Adds a rider after checking it is valid and its ID (and email) are unique.
	 * The phone number is already validated by Person.setPhoneNumber.
	 */
	public boolean addRider(IRider rider) {
		if (rider == null || isBlank(rider.getName()) || isBlank(rider.getEmail())
				|| isBlank(rider.getHomeCity())) {
			return false;
		}
		if (riders.findByEmail(rider.getEmail()) != null) {
			return false;                       // email must be unique
		}
		return riders.add(rider);               // fails on duplicate ID
	}

	public IRider searchRiderById(int riderId) {
		return riders.findById(riderId);
	}

	public IRider searchRiderByEmail(String email) {
		return riders.findByEmail(email);
	}

	public LinkedList<IRider> searchRidersByName(String fullName) {
		return riders.findByName(fullName);
	}

	public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
		return riders.findByHomeCity(homeCity);
	}

	public LinkedList<IRider> getAllRiders() {
		return riders.getAll();
	}

	/**
	 * Removes a rider with cascade deletion:
	 *  - every private ride of the rider is deleted,
	 *  - the rider is removed from every shared ride,
	 *  - a shared ride left with no participants is deleted.
	 */
	public boolean removeRider(int riderId) {
		if (riders.findById(riderId) == null) {
			return false;
		}

		// getAllAlphabetically returns a copy, so deleting rides below is safe.
		LinkedList<IRide> allRides = rides.getAllAlphabetically();
		if (!allRides.empty()) {
			allRides.findFirst();
			while (true) {
				IRide ride = allRides.retrieve();
				if (ride.hasRider(riderId)) {
					if (ride instanceof ISharedRide) {
						ISharedRide shared = (ISharedRide) ride;
						shared.removeParticipantById(riderId);
						if (shared.isEmpty()) {
							deleteRide(ride);
						}
					} else {
						deleteRide(ride);       // private ride of this rider
					}
				}
				if (allRides.last()) {
					break;
				}
				allRides.findNext();
			}
		}
		return riders.removeById(riderId);
	}

	// =====================================================================
	// Drivers
	// =====================================================================

	/**
	 * Adds a driver after checking it is valid and both its ID and its
	 * vehicle plate are unique (DriverList.add rejects duplicate ID or plate).
	 * Phone and plate format are already validated by the setters.
	 */
	public boolean addDriver(IDriver driver) {
		if (driver == null || isBlank(driver.getName()) || driver.getVehicleType() == null
				|| driver.getVehiclePlate() == null) {
			return false;
		}
		return drivers.add(driver);
	}

	public IDriver searchDriverById(int driverId) {
		return drivers.findById(driverId);
	}

	public IDriver searchDriverByVehiclePlate(String vehiclePlate) {
		return drivers.findByVehiclePlate(vehiclePlate);
	}

	public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
		return drivers.findByVehicleType(vehicleType);
	}

	public LinkedList<IDriver> getAllDrivers() {
		return drivers.getAll();
	}

	/**
	 * Removes a driver with cascade deletion: every ride (private or shared)
	 * assigned to the driver is deleted.
	 */
	public boolean removeDriver(int driverId) {
		if (drivers.findById(driverId) == null) {
			return false;
		}

		LinkedList<IRide> allRides = rides.getAllAlphabetically();   // a copy
		if (!allRides.empty()) {
			allRides.findFirst();
			while (true) {
				IRide ride = allRides.retrieve();
				if (ride.getDriver() != null && ride.getDriver().getId() == driverId) {
					deleteRide(ride);
				}
				if (allRides.last()) {
					break;
				}
				allRides.findNext();
			}
		}
		return drivers.removeById(driverId);
	}

	// =====================================================================
	// Scheduling
	// =====================================================================

	/**
	 * Schedules a private ride. Fails (returns false) if the input is invalid,
	 * the rider or driver does not exist, or the time range overlaps any ride
	 * already in the rider's or the driver's schedule.
	 */
	public boolean schedulePrivateRide(String pickupLocation, IDateTime pickupTime, IDateTime dropoffTime,
			String dropoffLocation, int riderId, int driverId) {
		if (!isValidRideInput(pickupLocation, pickupTime, dropoffTime, dropoffLocation)) {
			return false;
		}

		// 1) existence checks
		IRider rider = riders.findById(riderId);
		IDriver driver = drivers.findById(driverId);
		if (rider == null || driver == null) {
			return false;
		}

		// 2) conflict checks
		if (hasConflict(rider, pickupTime, dropoffTime) || hasConflict(driver, pickupTime, dropoffTime)) {
			return false;
		}

		// 3) create and store the ride
		PrivateRide ride = new PrivateRide(pickupLocation, pickupTime, dropoffTime, dropoffLocation, driver, rider);
		rides.addRide(ride);
		addToEnd(driver.getRideHistory(), ride);
		addToEnd(rider.getRideHistory(), ride);
		return true;
	}

	/**
	 * Schedules a shared ride. Fails (returns false) if the input is invalid,
	 * the rider ID list is empty or contains duplicates, any rider or the
	 * driver does not exist, or the time range overlaps a ride in the schedule
	 * of any listed rider or of the driver.
	 */
	public boolean scheduleSharedRide(String pickupLocation, IDateTime pickupTime, IDateTime dropoffTime,
			String dropoffLocation, int[] riderIds, int driverId) {
		if (!isValidRideInput(pickupLocation, pickupTime, dropoffTime, dropoffLocation)) {
			return false;
		}
		if (riderIds == null || riderIds.length == 0 || hasDuplicateIds(riderIds)) {
			return false;
		}

		// 1) existence checks (riders are collected so they are not searched twice)
		IDriver driver = drivers.findById(driverId);
		if (driver == null) {
			return false;
		}
		LinkedList<IRider> rideRiders = new LinkedList<IRider>();
		for (int i = 0; i < riderIds.length; i++) {
			IRider rider = riders.findById(riderIds[i]);
			if (rider == null) {
				return false;
			}
			rideRiders.insert(rider);
		}

		// 2) conflict checks: driver first, then every rider
		if (hasConflict(driver, pickupTime, dropoffTime)) {
			return false;
		}
		rideRiders.findFirst();
		while (true) {
			if (hasConflict(rideRiders.retrieve(), pickupTime, dropoffTime)) {
				return false;
			}
			if (rideRiders.last()) {
				break;
			}
			rideRiders.findNext();
		}

		// 3) create the ride, register the participants and update every history
		SharedRide ride = new SharedRide(pickupLocation, pickupTime, dropoffTime, dropoffLocation, driver);
		rideRiders.findFirst();
		while (true) {
			IRider rider = rideRiders.retrieve();
			ride.addParticipant(rider);
			addToEnd(rider.getRideHistory(), ride);
			if (rideRiders.last()) {
				break;
			}
			rideRiders.findNext();
		}
		rides.addRide(ride);
		addToEnd(driver.getRideHistory(), ride);
		return true;
	}

	// =====================================================================
	// Ride searches
	// =====================================================================

	public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
		return rides.findByPickupLocation(pickupLocation);
	}

	public LinkedList<IRide> searchRidesByRiderName(String riderName) {
		return rides.findByRiderName(riderName);
	}

	/**
	 * Returns the riders registered on the shared ride(s) at this pickup
	 * location. If several shared rides start at the same location, the
	 * participants of all of them are returned, each rider listed once.
	 * Private rides at that location are ignored.
	 */
	public LinkedList<IRider> getSharedRideParticipants(String pickupLocation) {
		LinkedList<IRider> result = new LinkedList<IRider>();
		LinkedList<IRide> ridesAtLocation = rides.findByPickupLocation(pickupLocation);
		if (ridesAtLocation.empty()) {
			return result;
		}
		ridesAtLocation.findFirst();
		while (true) {
			IRide ride = ridesAtLocation.retrieve();
			if (ride instanceof ISharedRide) {
				LinkedList<IRider> participants = ((ISharedRide) ride).getParticipants();
				if (!participants.empty()) {
					participants.findFirst();
					while (true) {
						IRider rider = participants.retrieve();
						if (!containsRider(result, rider.getId())) {
							addToEnd(result, rider);
						}
						if (participants.last()) {
							break;
						}
						participants.findNext();
					}
				}
			}
			if (ridesAtLocation.last()) {
				break;
			}
			ridesAtLocation.findNext();
		}
		return result;
	}

	public LinkedList<IRide> getAllRidesAlphabetically() {
		return rides.getAllAlphabetically();
	}

	// =====================================================================
	// Private helpers
	// =====================================================================

	/**
	 * True if [start, end) overlaps any ride in the person's history.
	 * Two ranges [p1, d1) and [p2, d2) overlap exactly when p1 < d2 and p2 < d1,
	 * evaluated with IDateTime.compareTo. A ride that starts exactly when
	 * another one ends is NOT a conflict.
	 */
	private boolean hasConflict(IPerson person, IDateTime start, IDateTime end) {
		LinkedList<IRide> history = person.getRideHistory();
		if (history.empty()) {
			return false;
		}
		history.findFirst();
		while (true) {
			IRide existing = history.retrieve();
			if (start.compareTo(existing.getDropoffTime()) < 0
					&& existing.getPickupTime().compareTo(end) < 0) {
				return true;
			}
			if (history.last()) {
				return false;
			}
			history.findNext();
		}
	}

	// Checks that locations are given and the pickup time is strictly before the drop-off time.
	private boolean isValidRideInput(String pickupLocation, IDateTime pickupTime,
			IDateTime dropoffTime, String dropoffLocation) {
		if (isBlank(pickupLocation) || isBlank(dropoffLocation)) {
			return false;
		}
		if (pickupTime == null || dropoffTime == null) {
			return false;
		}
		return pickupTime.compareTo(dropoffTime) < 0;
	}

	// True if the same rider ID appears more than once in the array.
	private boolean hasDuplicateIds(int[] ids) {
		for (int i = 0; i < ids.length; i++) {
			for (int j = i + 1; j < ids.length; j++) {
				if (ids[i] == ids[j]) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Deletes a ride completely: from the ride list, from the driver's
	 * history, and from the history of every rider on it.
	 */
	private void deleteRide(IRide ride) {
		int rideId = ride.getRideId();
		rides.removeRideById(rideId);

		if (ride.getDriver() != null) {
			removeFromHistory(ride.getDriver().getRideHistory(), rideId);
		}

		if (ride instanceof IPrivateRide) {
			IRider rider = ((IPrivateRide) ride).getRider();
			if (rider != null) {
				removeFromHistory(rider.getRideHistory(), rideId);
			}
		} else if (ride instanceof ISharedRide) {
			LinkedList<IRider> participants = ((ISharedRide) ride).getParticipants();
			if (!participants.empty()) {
				participants.findFirst();
				while (true) {
					removeFromHistory(participants.retrieve().getRideHistory(), rideId);
					if (participants.last()) {
						break;
					}
					participants.findNext();
				}
			}
		}
	}

	// Removes the ride with the given ID from a person's ride history (if present).
	private void removeFromHistory(LinkedList<IRide> history, int rideId) {
		if (history.empty()) {
			return;
		}
		history.findFirst();
		while (true) {
			if (history.retrieve().getRideId() == rideId) {
				history.remove();
				return;
			}
			if (history.last()) {
				return;
			}
			history.findNext();
		}
	}

	// Appends an element at the end of a list (insert() adds after current, so move to the last node first).
	private <T> void addToEnd(LinkedList<T> list, T element) {
		if (!list.empty()) {
			list.findFirst();
			while (!list.last()) {
				list.findNext();
			}
		}
		list.insert(element);
	}

	// True if a rider with this ID is already in the list.
	private boolean containsRider(LinkedList<IRider> list, int riderId) {
		if (list.empty()) {
			return false;
		}
		list.findFirst();
		while (true) {
			if (list.retrieve().getId() == riderId) {
				return true;
			}
			if (list.last()) {
				return false;
			}
			list.findNext();
		}
	}

	// True if the text is null or contains only spaces.
	private boolean isBlank(String text) {
		return text == null || text.trim().isEmpty();
	}
}
