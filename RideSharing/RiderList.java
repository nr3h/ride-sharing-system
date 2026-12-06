/**
 * Stores all riders in a custom linked list kept sorted by rider ID.
 * ID and email are unique; name and home city are not.
 */
public class RiderList implements IRiderList {

	private LinkedList<IRider> riders;
	private int size;   // number of riders, kept up to date so size() is O(1)

	public RiderList() {
		riders = new LinkedList<IRider>();
		size = 0;
	}

	/**
	 * Inserts the rider in its sorted position by ID.
	 * Returns false if the rider is null or the ID already exists.
	 */
	public boolean add(IRider rider) {
		if (rider == null) {
			return false;
		}
		if (riders.empty()) {
			riders.insert(rider);
			size++;
			return true;
		}

		int newId = rider.getId();
		riders.findFirst();
		while (true) {
			IRider current = riders.retrieve();
			if (current.getId() == newId) {
				return false;                   // duplicate ID
			}
			if (current.getId() > newId) {
				// insert() adds AFTER current, so to place the new rider BEFORE
				// current we put the new rider in this node and re-insert current after it.
				riders.update(rider);
				riders.insert(current);
				size++;
				return true;
			}
			if (riders.last()) {
				break;
			}
			riders.findNext();
		}
		riders.insert(rider);                   // largest ID: append at the end
		size++;
		return true;
	}

	// Returns the rider with this ID, or null. Stops early because the list is sorted by ID.
	public IRider findById(int riderId) {
		if (riders.empty()) {
			return null;
		}
		riders.findFirst();
		while (true) {
			IRider current = riders.retrieve();
			if (current.getId() == riderId) {
				return current;
			}
			if (current.getId() > riderId || riders.last()) {
				return null;
			}
			riders.findNext();
		}
	}

	// Returns every rider whose full name exactly equals fullName.
	public LinkedList<IRider> findByName(String fullName) {
		LinkedList<IRider> result = new LinkedList<IRider>();
		if (fullName == null || riders.empty()) {
			return result;
		}
		riders.findFirst();
		while (true) {
			IRider current = riders.retrieve();
			if (fullName.equals(current.getName())) {
				result.insert(current);
			}
			if (riders.last()) {
				break;
			}
			riders.findNext();
		}
		return result;
	}

	// Returns the rider with this email (case-insensitive), or null.
	public IRider findByEmail(String email) {
		if (email == null || riders.empty()) {
			return null;
		}
		riders.findFirst();
		while (true) {
			IRider current = riders.retrieve();
			if (email.equalsIgnoreCase(current.getEmail())) {
				return current;
			}
			if (riders.last()) {
				return null;
			}
			riders.findNext();
		}
	}

	// Returns every rider whose home city equals homeCity.
	public LinkedList<IRider> findByHomeCity(String homeCity) {
		LinkedList<IRider> result = new LinkedList<IRider>();
		if (homeCity == null || riders.empty()) {
			return result;
		}
		riders.findFirst();
		while (true) {
			IRider current = riders.retrieve();
			if (homeCity.equals(current.getHomeCity())) {
				result.insert(current);
			}
			if (riders.last()) {
				break;
			}
			riders.findNext();
		}
		return result;
	}

	// Returns a copy of all riders in ID order, in one O(n) pass.
	public LinkedList<IRider> getAll() {
		LinkedList<IRider> result = new LinkedList<IRider>();
		if (riders.empty()) {
			return result;
		}
		riders.findFirst();
		while (true) {
			result.insert(riders.retrieve());
			if (riders.last()) {
				break;
			}
			riders.findNext();
		}
		return result;
	}

	// Removes the rider with this ID (at most one). Stops early because the list is sorted.
	public boolean removeById(int riderId) {
		if (riders.empty()) {
			return false;
		}
		riders.findFirst();
		while (true) {
			IRider current = riders.retrieve();
			if (current.getId() == riderId) {
				riders.remove();
				size--;
				return true;
			}
			if (current.getId() > riderId || riders.last()) {
				return false;
			}
			riders.findNext();
		}
	}

	// Removes the rider with this email (at most one, since email is unique).
	public boolean removeByEmail(String email) {
		if (email == null || riders.empty()) {
			return false;
		}
		riders.findFirst();
		while (true) {
			IRider current = riders.retrieve();
			if (email.equalsIgnoreCase(current.getEmail())) {
				riders.remove();
				size--;
				return true;
			}
			if (riders.last()) {
				return false;
			}
			riders.findNext();
		}
	}

	/**
	 * Removes EVERY rider whose full name exactly matches fullName.
	 * Each loop iteration handles exactly one of the n original riders:
	 * either it is removed (remove() moves current to the next node) or we
	 * step past it with findNext(). So the whole list is traversed once.
	 */
	public int removeByName(String fullName) {
		if (fullName == null || riders.empty()) {
			return 0;
		}
		int removed = 0;
		int n = size;
		riders.findFirst();
		for (int i = 0; i < n; i++) {
			IRider current = riders.retrieve();
			if (fullName.equals(current.getName())) {
				riders.remove();
				size--;
				removed++;
				if (riders.empty()) {
					break;
				}
			} else if (!riders.last()) {
				riders.findNext();
			}
		}
		return removed;
	}

	// Removes EVERY rider from homeCity. Same traversal logic as removeByName.
	public int removeByHomeCity(String homeCity) {
		if (homeCity == null || riders.empty()) {
			return 0;
		}
		int removed = 0;
		int n = size;
		riders.findFirst();
		for (int i = 0; i < n; i++) {
			IRider current = riders.retrieve();
			if (homeCity.equals(current.getHomeCity())) {
				riders.remove();
				size--;
				removed++;
				if (riders.empty()) {
					break;
				}
			} else if (!riders.last()) {
				riders.findNext();
			}
		}
		return removed;
	}

	public int size() {
		return size;
	}
}
