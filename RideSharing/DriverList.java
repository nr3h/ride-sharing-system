/**
 * Stores all drivers in a custom linked list kept sorted by driver ID.
 * ID and vehicle plate are unique; name and vehicle type are not.
 */
public class DriverList implements IDriverList {

	private LinkedList<IDriver> drivers;
	private int size;   // number of drivers, kept up to date so size() is O(1)

	public DriverList() {
		drivers = new LinkedList<IDriver>();
		size = 0;
	}

	/**
	 * Inserts the driver in its sorted position by ID.
	 * Returns false if the driver is null, the ID already exists,
	 * or another driver already has the same vehicle plate.
	 */
	public boolean add(IDriver driver) {
		if (driver == null || driver.getVehiclePlate() == null) {
			return false;
		}
		if (findByVehiclePlate(driver.getVehiclePlate()) != null) {
			return false;                       // duplicate plate
		}
		if (drivers.empty()) {
			drivers.insert(driver);
			size++;
			return true;
		}

		int newId = driver.getId();
		drivers.findFirst();
		while (true) {
			IDriver current = drivers.retrieve();
			if (current.getId() == newId) {
				return false;                   // duplicate ID
			}
			if (current.getId() > newId) {
				// insert() adds AFTER current, so to place the new driver BEFORE
				// current we put the new driver in this node and re-insert current after it.
				drivers.update(driver);
				drivers.insert(current);
				size++;
				return true;
			}
			if (drivers.last()) {
				break;
			}
			drivers.findNext();
		}
		drivers.insert(driver);                 // largest ID: append at the end
		size++;
		return true;
	}

	// Returns the driver with this ID, or null. Stops early because the list is sorted by ID.
	public IDriver findById(int driverId) {
		if (drivers.empty()) {
			return null;
		}
		drivers.findFirst();
		while (true) {
			IDriver current = drivers.retrieve();
			if (current.getId() == driverId) {
				return current;
			}
			if (current.getId() > driverId || drivers.last()) {
				return null;
			}
			drivers.findNext();
		}
	}

	// Returns every driver whose full name exactly equals fullName.
	public LinkedList<IDriver> findByName(String fullName) {
		LinkedList<IDriver> result = new LinkedList<IDriver>();
		if (fullName == null || drivers.empty()) {
			return result;
		}
		drivers.findFirst();
		while (true) {
			IDriver current = drivers.retrieve();
			if (fullName.equals(current.getName())) {
				result.insert(current);
			}
			if (drivers.last()) {
				break;
			}
			drivers.findNext();
		}
		return result;
	}

	// Returns the driver with this plate, or null.
	public IDriver findByVehiclePlate(String vehiclePlate) {
		if (vehiclePlate == null || drivers.empty()) {
			return null;
		}
		drivers.findFirst();
		while (true) {
			IDriver current = drivers.retrieve();
			if (vehiclePlate.equalsIgnoreCase(current.getVehiclePlate())) {
				return current;
			}
			if (drivers.last()) {
				return null;
			}
			drivers.findNext();
		}
	}

	// Returns every driver with the given vehicle type.
	public LinkedList<IDriver> findByVehicleType(VehicleType vehicleType) {
		LinkedList<IDriver> result = new LinkedList<IDriver>();
		if (vehicleType == null || drivers.empty()) {
			return result;
		}
		drivers.findFirst();
		while (true) {
			IDriver current = drivers.retrieve();
			if (current.getVehicleType() == vehicleType) {
				result.insert(current);
			}
			if (drivers.last()) {
				break;
			}
			drivers.findNext();
		}
		return result;
	}

	// Returns a copy of all drivers in ID order, in one O(n) pass.
	// A copy is returned so callers cannot change the internal list.
	public LinkedList<IDriver> getAll() {
		LinkedList<IDriver> result = new LinkedList<IDriver>();
		if (drivers.empty()) {
			return result;
		}
		drivers.findFirst();
		while (true) {
			result.insert(drivers.retrieve());
			if (drivers.last()) {
				break;
			}
			drivers.findNext();
		}
		return result;
	}

	// Removes the driver with this ID (at most one). Stops early because the list is sorted.
	public boolean removeById(int driverId) {
		if (drivers.empty()) {
			return false;
		}
		drivers.findFirst();
		while (true) {
			IDriver current = drivers.retrieve();
			if (current.getId() == driverId) {
				drivers.remove();
				size--;
				return true;
			}
			if (current.getId() > driverId || drivers.last()) {
				return false;
			}
			drivers.findNext();
		}
	}

	// Removes the driver with this plate (at most one, since plates are unique).
	public boolean removeByVehiclePlate(String vehiclePlate) {
		if (vehiclePlate == null || drivers.empty()) {
			return false;
		}
		drivers.findFirst();
		while (true) {
			IDriver current = drivers.retrieve();
			if (vehiclePlate.equalsIgnoreCase(current.getVehiclePlate())) {
				drivers.remove();
				size--;
				return true;
			}
			if (drivers.last()) {
				return false;
			}
			drivers.findNext();
		}
	}

	/**
	 * Removes EVERY driver whose full name exactly matches fullName.
	 * Each loop iteration handles exactly one of the n original drivers:
	 * either it is removed (remove() moves current to the next node) or we
	 * step past it with findNext(). So the whole list is traversed once.
	 */
	public int removeByName(String fullName) {
		if (fullName == null || drivers.empty()) {
			return 0;
		}
		int removed = 0;
		int n = size;
		drivers.findFirst();
		for (int i = 0; i < n; i++) {
			IDriver current = drivers.retrieve();
			if (fullName.equals(current.getName())) {
				drivers.remove();
				size--;
				removed++;
				if (drivers.empty()) {
					break;
				}
			} else if (!drivers.last()) {
				drivers.findNext();
			}
		}
		return removed;
	}

	// Removes EVERY driver with the given vehicle type. Same traversal logic as removeByName.
	public int removeByVehicleType(VehicleType vehicleType) {
		if (vehicleType == null || drivers.empty()) {
			return 0;
		}
		int removed = 0;
		int n = size;
		drivers.findFirst();
		for (int i = 0; i < n; i++) {
			IDriver current = drivers.retrieve();
			if (current.getVehicleType() == vehicleType) {
				drivers.remove();
				size--;
				removed++;
				if (drivers.empty()) {
					break;
				}
			} else if (!drivers.last()) {
				drivers.findNext();
			}
		}
		return removed;
	}

	public int size() {
		return size;
	}
}
