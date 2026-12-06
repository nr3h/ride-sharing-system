/**
 * A shared ride (carpool): several riders with one driver.
 * Participants are stored in the project's custom LinkedList.
 */
public class SharedRide extends Ride implements ISharedRide {

	private LinkedList<IRider> participants;

	public SharedRide(String pickupLocation, IDateTime pickupTime, IDateTime dropoffTime,
			String dropoffLocation, IDriver driver) {
		super(pickupLocation, pickupTime, dropoffTime, dropoffLocation, driver);
		participants = new LinkedList<IRider>();
	}

	public LinkedList<IRider> getParticipants() {
		return participants;
	}

	// Adds a rider at the end of the list. Fails if null or already a participant.
	public boolean addParticipant(IRider rider) {
		if (rider == null || hasRider(rider.getId())) {
			return false;
		}
		if (!participants.empty()) {
			// move current to the last node so insert appends at the end
			participants.findFirst();
			while (!participants.last()) {
				participants.findNext();
			}
		}
		participants.insert(rider);
		return true;
	}

	// Removes the participant with the given ID. Returns false if not found.
	public boolean removeParticipantById(int riderId) {
		if (participants.empty()) {
			return false;
		}
		participants.findFirst();
		while (true) {
			if (participants.retrieve().getId() == riderId) {
				participants.remove();
				return true;
			}
			if (participants.last()) {
				return false;
			}
			participants.findNext();
		}
	}

	public boolean isEmpty() {
		return participants.empty();
	}

	// True if a participant with the given ID is registered on this ride.
	public boolean hasRider(int riderId) {
		if (participants.empty()) {
			return false;
		}
		participants.findFirst();
		while (true) {
			if (participants.retrieve().getId() == riderId) {
				return true;
			}
			if (participants.last()) {
				return false;
			}
			participants.findNext();
		}
	}

	public String toString() {
		String result = "[SHARED] " + super.toString() + ", Riders: ";
		if (participants.empty()) {
			return result + "none";
		}
		participants.findFirst();
		while (true) {
			IRider r = participants.retrieve();
			result += r.getName() + " (ID " + r.getId() + ")";
			if (participants.last()) {
				break;
			}
			result += ", ";
			participants.findNext();
		}
		return result;
	}
}
