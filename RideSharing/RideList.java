/**
 * Stores all rides (private and shared) in a custom linked list kept in
 * alphabetical order by pickup location (case-insensitive, using
 * Ride.compareTo). Because the list is always sorted, listing all rides
 * alphabetically is a single O(n) pass.
 */
public class RideList implements IRideList {

	private LinkedList<IRide> rides;
	private int size;   // number of rides, kept up to date so size() is O(1)

	public RideList() {
		rides = new LinkedList<IRide>();
		size = 0;
	}

	/**
	 * Inserts the ride in its alphabetical position by pickup location.
	 * Rides with the same pickup location keep their insertion order
	 * (the new ride goes after the existing equal ones).
	 * Returns false if the ride is null.
	 */
	public boolean addRide(IRide ride) {
		if (ride == null || ride.getPickupLocation() == null) {
			return false;
		}
		if (rides.empty()) {
			rides.insert(ride);
			size++;
			return true;
		}

		rides.findFirst();
		while (true) {
			IRide current = rides.retrieve();
			if (ride.compareTo(current) < 0) {
				// insert() adds AFTER current, so to place the new ride BEFORE
				// current we put the new ride in this node and re-insert current after it.
				rides.update(ride);
				rides.insert(current);
				size++;
				return true;
			}
			if (rides.last()) {
				break;
			}
			rides.findNext();
		}
		rides.insert(ride);                     // comes last alphabetically
		size++;
		return true;
	}

	// Removes the ride with the given unique ride ID. Returns false if not found.
	public boolean removeRideById(int rideId) {
		if (rides.empty()) {
			return false;
		}
		rides.findFirst();
		while (true) {
			if (rides.retrieve().getRideId() == rideId) {
				rides.remove();
				size--;
				return true;
			}
			if (rides.last()) {
				return false;
			}
			rides.findNext();
		}
	}

	// Returns a copy of all rides, already in alphabetical order, in one O(n) pass.
	public LinkedList<IRide> getAllAlphabetically() {
		LinkedList<IRide> result = new LinkedList<IRide>();
		if (rides.empty()) {
			return result;
		}
		rides.findFirst();
		while (true) {
			result.insert(rides.retrieve());
			if (rides.last()) {
				break;
			}
			rides.findNext();
		}
		return result;
	}

	/**
	 * Returns every ride whose pickup location matches (case-insensitive,
	 * consistent with the list ordering). Since the list is sorted, the
	 * search stops as soon as it passes the location alphabetically.
	 */
	public LinkedList<IRide> findByPickupLocation(String pickupLocation) {
		LinkedList<IRide> result = new LinkedList<IRide>();
		if (pickupLocation == null || rides.empty()) {
			return result;
		}
		rides.findFirst();
		while (true) {
			IRide current = rides.retrieve();
			int cmp = current.getPickupLocation().compareToIgnoreCase(pickupLocation);
			if (cmp == 0) {
				result.insert(current);
			} else if (cmp > 0) {
				break;                          // all later rides come after this location
			}
			if (rides.last()) {
				break;
			}
			rides.findNext();
		}
		return result;
	}

	/**
	 * Returns every ride that involves a rider whose full name exactly
	 * equals riderFullName (same exact-match rule as RiderList.findByName).
	 * Private rides check their single rider; shared rides check every participant.
	 */
	public LinkedList<IRide> findByRiderName(String riderFullName) {
		LinkedList<IRide> result = new LinkedList<IRide>();
		if (riderFullName == null || rides.empty()) {
			return result;
		}
		rides.findFirst();
		while (true) {
			IRide current = rides.retrieve();
			if (involvesRiderNamed(current, riderFullName)) {
				result.insert(current);
			}
			if (rides.last()) {
				break;
			}
			rides.findNext();
		}
		return result;
	}

	// Helper for findByRiderName: true if any rider on the ride has exactly this name.
	private boolean involvesRiderNamed(IRide ride, String fullName) {
		if (ride instanceof IPrivateRide) {
			IRider rider = ((IPrivateRide) ride).getRider();
			return rider != null && fullName.equals(rider.getName());
		}
		if (ride instanceof ISharedRide) {
			LinkedList<IRider> participants = ((ISharedRide) ride).getParticipants();
			if (participants.empty()) {
				return false;
			}
			participants.findFirst();
			while (true) {
				if (fullName.equals(participants.retrieve().getName())) {
					return true;
				}
				if (participants.last()) {
					return false;
				}
				participants.findNext();
			}
		}
		return false;
	}

	public int size() {
		return size;
	}
}
