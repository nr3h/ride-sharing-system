import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class RideSharingSystem implements IRideSharingSystem {

	// rider indexes
	private IBST<Integer, IRider> ridersById = new BST<Integer, IRider>();
	private IBST<String, IBST<Integer, IRider>> ridersByName = new BST<String, IBST<Integer, IRider>>();
	private IBST<String, IBST<Integer, IRider>> ridersByHomeCity = new BST<String, IBST<Integer, IRider>>();

	// driver indexes
	private IBST<Integer, IDriver> driversById = new BST<Integer, IDriver>();
	private IBST<String, IDriver> driversByPlate = new BST<String, IDriver>();
	private IBST<VehicleType, IBST<Integer, IDriver>> driversByVehicleType = new BST<VehicleType, IBST<Integer, IDriver>>();

	// ride indexes
	private IBST<Integer, IRide> ridesById = new BST<Integer, IRide>();
	private IBST<String, IBST<Integer, IRide>> ridesByPickup = new BST<String, IBST<Integer, IRide>>();
	private IBST<IDateTime, IBST<Integer, IRide>> ridesByTime = new BST<IDateTime, IBST<Integer, IRide>>();

	public RideSharingSystem() {
	}

	// ---------------- helpers for BST inside BST

	private static <K extends Comparable<K>, E> boolean addToNested(
			IBST<K, IBST<Integer, E>> outer, K key, int id, E value) {
		IBST<Integer, E> inner;
		if (outer.findKey(key)) {
			inner = outer.retrieve();
		} else {
			inner = new BST<Integer, E>();
			outer.insert(key, inner);
		}
		return inner.insert(id, value);
	}

	// if the inner BST becomes empty its key is removed from the outer BST
	private static <K extends Comparable<K>, E> boolean removeFromNested(
			IBST<K, IBST<Integer, E>> outer, K key, int id) {
		if (!outer.findKey(key)) {
			return false;
		}
		IBST<Integer, E> inner = outer.retrieve();
		boolean removed = inner.removeKey(id);
		if (inner.empty()) {
			outer.removeKey(key);
		}
		return removed;
	}

	// ---------------- riders

	public int loadRidersFromCSV(String ridersFilePath) {
		int count = 0;
		try {
			Scanner input = new Scanner(new File(ridersFilePath));

			while (input.hasNextLine()) {
				String line = input.nextLine();
				IRider rider = parseRider(line);
				if (rider != null && addRider(rider))
					count++;
			}

			input.close();
			return count;
		} catch (FileNotFoundException e) {
			return -1;
		}
	}

	private IRider parseRider(String line) {
		Scanner parts = new Scanner(line);
		parts.useDelimiter(",");

		try {
			int id = parts.nextInt();
			String name = parts.next();
			String email = parts.next();
			String phone = parts.next();
			String homeCity = parts.next();
			parts.close();

			return new Rider(id, name, email, phone, homeCity);

		} catch (Exception e) {
			parts.close();
			return null;
		}
	}

	// check the ID first so nothing is added if it fails
	public boolean addRider(IRider rider) {
		if (rider == null)
			return false;
		if (ridersById.findKey(rider.getId()))
			return false;
		ridersById.insert(rider.getId(), rider);
		addToNested(ridersByName, rider.getName(), rider.getId(), rider);
		addToNested(ridersByHomeCity, rider.getHomeCity(), rider.getId(), rider);
		return true;
	}

	public IRider searchRiderById(int riderId) {
		if (ridersById.findKey(riderId))
			return ridersById.retrieve();
		return null;
	}

	public LinkedList<IRider> searchRidersByName(String fullName) {
		if (fullName == null || !ridersByName.findKey(fullName))
			return new LinkedList<IRider>();
		return ridersByName.retrieve().inOrder();
	}

	public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
		if (homeCity == null || !ridersByHomeCity.findKey(homeCity))
			return new LinkedList<IRider>();
		return ridersByHomeCity.retrieve().inOrder();
	}

	public LinkedList<IRider> getAllRiders() {
		return ridersById.inOrder();
	}

	public boolean removeRider(int riderId) {
		if (!ridersById.findKey(riderId))
			return false;
		IRider rider = ridersById.retrieve();

		// inOrder gives a copy so we can delete while looping
		LinkedList<IRide> affected = rider.getSchedule().inOrder();
		if (!affected.empty()) {
			affected.findFirst();
			while (true) {
				IRide ride = affected.retrieve();

				if (ride instanceof ISharedRide) {
					ISharedRide shared = (ISharedRide) ride;
					shared.removeParticipantById(riderId);
					rider.getSchedule().removeKey(ride.getTimeSlot());
					if (shared.isEmpty())
						deleteRide(ride);
				} else {
					deleteRide(ride);
				}
				if (affected.last())
					break;
				affected.findNext();
			}
		}

		ridersById.removeKey(riderId);
		removeFromNested(ridersByName, rider.getName(), riderId);
		removeFromNested(ridersByHomeCity, rider.getHomeCity(), riderId);
		return true;
	}

	public int nbKeyCompRiderById(int riderId) {
		return ridersById.nbKeyComp(riderId);
	}

	// temp BST by ride ID removes repeated rides and sorts them
	public LinkedList<IRide> searchRidesByRiderName(String riderName) {
		IBST<Integer, IRide> found = new BST<Integer, IRide>();
		LinkedList<IRider> riders = searchRidersByName(riderName);
		if (!riders.empty()) {
			riders.findFirst();
			while (true) {
				LinkedList<IRide> rides = riders.retrieve().getSchedule().inOrder();
				if (!rides.empty()) {
					rides.findFirst();
					while (true) {
						IRide ride = rides.retrieve();
						found.insert(ride.getRideId(), ride);
						if (rides.last())
							break;
						rides.findNext();
					}
				}
				if (riders.last())
					break;
				riders.findNext();
			}
		}
		return found.inOrder();
	}

	// ---------------- drivers and scheduling

	private int nextRideId = 1;

	public int loadDriversFromCSV(String driversFilePath) {
		Scanner in;
		try {
			in = new Scanner(new File(driversFilePath));
		} catch (FileNotFoundException e) {
			return -1;
		}
		int count = 0;
		while (in.hasNextLine()) {
			String line = in.nextLine().trim();
			if (line.isEmpty()) {
				continue;
			}
			try {
				String[] f = line.split(",");
				int id = Integer.parseInt(f[0].trim());
				VehicleType type = VehicleType.valueOf(f[4].trim().toUpperCase().replace(' ', '_'));
				Driver driver = new Driver(id, f[1].trim(), f[2].trim(), f[3].trim(), type);
				if (addDriver(driver)) {
					count++;
				}
			} catch (Exception e) {
				// bad line, skip it
			}
		}
		in.close();
		return count;
	}

	public boolean addDriver(IDriver driver) {
		if (driver == null) {
			return false;
		}
		if (driversById.findKey(driver.getId()) || driversByPlate.findKey(driver.getVehiclePlate())) {
			return false;
		}
		driversById.insert(driver.getId(), driver);
		driversByPlate.insert(driver.getVehiclePlate(), driver);
		addToNested(driversByVehicleType, driver.getVehicleType(), driver.getId(), driver);
		return true;
	}

	public IDriver searchDriverById(int driverId) {
		if (!driversById.findKey(driverId)) {
			return null;
		}
		return driversById.retrieve();
	}

	public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
		if (vehicleType == null || !driversByVehicleType.findKey(vehicleType)) {
			return new LinkedList<IDriver>();
		}
		return driversByVehicleType.retrieve().inOrder();
	}

	public LinkedList<IDriver> getAllDrivers() {
		return driversById.inOrder();
	}

	public boolean removeDriver(int driverId) {
		if (!driversById.findKey(driverId)) {
			return false;
		}
		IDriver driver = driversById.retrieve();   // take it now: later searches move current

		LinkedList<IRide> rides = driver.getSchedule().inOrder();
		if (!rides.empty()) {
			rides.findFirst();
			while (true) {
				deleteRide(rides.retrieve());
				if (rides.last()) {
					break;
				}
				rides.findNext();
			}
		}

		driversById.removeKey(driverId);
		driversByPlate.removeKey(driver.getVehiclePlate());
		removeFromNested(driversByVehicleType, driver.getVehicleType(), driverId);
		return true;
	}

	// overlapping slots are equal, so one findKey is enough
	private boolean isFree(IPerson person, ITimeSlot slot) {
		return !person.getSchedule().findKey(slot);
	}

	public LinkedList<IDriver> findAvailableDrivers(ITimeSlot slot, VehicleType vehicleType) {
		LinkedList<IDriver> result = new LinkedList<IDriver>();
		LinkedList<IDriver> drivers = searchDriversByVehicleType(vehicleType);
		if (slot == null || drivers.empty()) {
			return result;
		}
		drivers.findFirst();
		while (true) {
			IDriver driver = drivers.retrieve();
			if (isFree(driver, slot)) {
				result.insert(driver);
			}
			if (drivers.last()) {
				break;
			}
			drivers.findNext();
		}
		return result;
	}

	public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot slot,
			int riderId, int driverId) {
		if (pickupLocation == null || dropoffLocation == null || slot == null) {
			return -1;
		}
		IRider rider = searchRiderById(riderId);
		IDriver driver = searchDriverById(driverId);
		if (rider == null || driver == null) {
			return -1;
		}
		if (!isFree(rider, slot) || !isFree(driver, slot)) {
			return -1;
		}
		IRide ride = new PrivateRide(nextRideId, pickupLocation, dropoffLocation, slot, rider, driver);
		addRideToIndexes(ride);
		return nextRideId++;
	}

	// nothing is added to the indexes until all checks pass
	public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot slot,
			int[] riderIds, int driverId) {
		if (pickupLocation == null || dropoffLocation == null || slot == null
				|| riderIds == null || riderIds.length < 2) {
			return -1;
		}
		IDriver driver = searchDriverById(driverId);
		if (driver == null || !isFree(driver, slot)) {
			return -1;
		}
		SharedRide ride = new SharedRide(nextRideId, pickupLocation, dropoffLocation, slot, driver);
		for (int i = 0; i < riderIds.length; i++) {
			IRider rider = searchRiderById(riderIds[i]);
			// unknown rider, busy rider, or the same rider twice
			if (rider == null || !isFree(rider, slot) || !ride.addParticipant(rider)) {
				return -1;
			}
		}
		addRideToIndexes(ride);
		return nextRideId++;
	}

	// ---------------- rides

	private static <E> void appendAll(LinkedList<E> dst, LinkedList<E> src) {
		if (src.empty()) {
			return;
		}
		if (!dst.empty()) {
			while (!dst.last()) {
				dst.findNext();
			}
		}
		src.findFirst();
		while (true) {
			dst.insert(src.retrieve());
			if (src.last()) {
				break;
			}
			src.findNext();
		}
	}

	// joins the inOrder lists of the inner BSTs
	private static <E> LinkedList<E> flatten(LinkedList<IBST<Integer, E>> groups) {
		LinkedList<E> result = new LinkedList<E>();
		if (groups.empty()) {
			return result;
		}
		groups.findFirst();
		while (true) {
			appendAll(result, groups.retrieve().inOrder());
			if (groups.last()) {
				break;
			}
			groups.findNext();
		}
		return result;
	}

	// adds the ride to the ride indexes and to the schedules of its driver and riders
	private void addRideToIndexes(IRide ride) {
		int id = ride.getRideId();
		ITimeSlot slot = ride.getTimeSlot();

		ridesById.insert(id, ride);
		addToNested(ridesByPickup, ride.getPickupLocation(), id, ride);
		addToNested(ridesByTime, slot.getStart(), id, ride);

		ride.getDriver().getSchedule().insert(slot, ride);
		if (ride instanceof IPrivateRide) {
			((IPrivateRide) ride).getRider().getSchedule().insert(slot, ride);
		} else {
			LinkedList<IRider> riders = ((ISharedRide) ride).getParticipants();
			if (!riders.empty()) {
				riders.findFirst();
				while (true) {
					riders.retrieve().getSchedule().insert(slot, ride);
					if (riders.last()) {
						break;
					}
					riders.findNext();
				}
			}
		}
	}

	// removes the ride from the ride indexes and from all the schedules
	private void deleteRide(IRide ride) {
		int id = ride.getRideId();
		ITimeSlot slot = ride.getTimeSlot();

		ridesById.removeKey(id);
		removeFromNested(ridesByPickup, ride.getPickupLocation(), id);
		removeFromNested(ridesByTime, slot.getStart(), id);

		ride.getDriver().getSchedule().removeKey(slot);
		if (ride instanceof IPrivateRide) {
			((IPrivateRide) ride).getRider().getSchedule().removeKey(slot);
		} else {
			LinkedList<IRider> riders = ((ISharedRide) ride).getParticipants();
			if (!riders.empty()) {
				riders.findFirst();
				while (true) {
					riders.retrieve().getSchedule().removeKey(slot);
					if (riders.last()) {
						break;
					}
					riders.findNext();
				}
			}
		}
	}

	public boolean cancelRide(int rideId) {
		if (!ridesById.findKey(rideId)) {
			return false;
		}
		IRide ride = ridesById.retrieve();
		deleteRide(ride);
		return true;
	}

	public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
		if (!ridesByPickup.findKey(pickupLocation)) {
			return new LinkedList<IRide>();
		}
		return ridesByPickup.retrieve().inOrder();
	}

	public LinkedList<IRide> getAllRidesAlphabetically() {
		return flatten(ridesByPickup.inOrder());
	}

	public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {
		return flatten(ridesByTime.rangeSearch(from, to));
	}

	public LinkedList<IRider> getSharedRideParticipants(int rideId) {
		if (!ridesById.findKey(rideId)) {
			return new LinkedList<IRider>();
		}
		IRide ride = ridesById.retrieve();
		if (!(ride instanceof ISharedRide)) {
			return new LinkedList<IRider>();
		}
		return ((ISharedRide) ride).getParticipants();
	}

	// ---------------- tree statistics

	public int indexSize(IndexName index) {
		return getIndex(index).size();
	}

	public int indexHeight(IndexName index) {
		return getIndex(index).height();
	}

	private IBST<?, ?> getIndex(IndexName index) {
		switch (index) {
			case RIDERS_BY_ID:             return ridersById;
			case RIDERS_BY_NAME:           return ridersByName;
			case RIDERS_BY_HOME_CITY:      return ridersByHomeCity;
			case DRIVERS_BY_ID:            return driversById;
			case DRIVERS_BY_PLATE:         return driversByPlate;
			case DRIVERS_BY_VEHICLE_TYPE:  return driversByVehicleType;
			case RIDES_BY_ID:              return ridesById;
			case RIDES_BY_PICKUP_LOCATION: return ridesByPickup;
			default:                       return ridesByTime;
		}
	}

	// in the file driverId comes before the rider IDs
	public int loadRidesFromCSV(String ridesFilePath) {
		Scanner in;
		try {
			in = new Scanner(new File(ridesFilePath));
		} catch (FileNotFoundException e) {
			return -1;
		}
		int count = 0;
		while (in.hasNextLine()) {
			String line = in.nextLine().trim();
			if (line.isEmpty()) {
				continue;
			}
			try {
				String[] f = line.split(",");
				ITimeSlot slot = new TimeSlot(parseDateTime(f[2]), parseDateTime(f[3]));
				int driverId = Integer.parseInt(f[5].trim());
				String[] ids = f[6].split(";");
				int newId;
				if (f[0].trim().equalsIgnoreCase("PRIVATE")) {
					newId = schedulePrivateRide(f[1].trim(), f[4].trim(), slot,
							Integer.parseInt(ids[0].trim()), driverId);
				} else {
					int[] riderIds = new int[ids.length];
					for (int i = 0; i < ids.length; i++) {
						riderIds[i] = Integer.parseInt(ids[i].trim());
					}
					newId = scheduleSharedRide(f[1].trim(), f[4].trim(), slot, riderIds, driverId);
				}
				if (newId != -1) {
					count++;
				}
			} catch (Exception e) {
				// bad line, skip it
			}
		}
		in.close();
		return count;
	}

	// MM/DD/YYYY HH:MM (also used by Main)
	public static IDateTime parseDateTime(String s) {
		String[] parts = s.trim().split(" ");
		String[] d = parts[0].split("/");
		String[] t = parts[1].split(":");
		return new DateTime(Integer.parseInt(d[2]), Integer.parseInt(d[0]),
				Integer.parseInt(d[1]), Integer.parseInt(t[0]), Integer.parseInt(t[1]));
	}
}
