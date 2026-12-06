public abstract class Ride implements IRide {

	private final int rideId;
	private final String pickupLocation;
	private final String dropoffLocation;
	private final ITimeSlot timeSlot;
	private final IDriver driver;

	public Ride(int rideId, String pickupLocation, String dropoffLocation,
			ITimeSlot timeSlot, IDriver driver) {
		this.rideId = rideId;
		this.pickupLocation = pickupLocation;
		this.dropoffLocation = dropoffLocation;
		this.timeSlot = timeSlot;
		this.driver = driver;
	}

	public int getRideId() {
		return rideId;
	}

	public String getPickupLocation() {
		return pickupLocation;
	}

	public String getDropoffLocation() {
		return dropoffLocation;
	}

	public ITimeSlot getTimeSlot() {
		return timeSlot;
	}

	public IDriver getDriver() {
		return driver;
	}

	public abstract boolean hasRider(int riderId);

	public int compareTo(IRide other) {
		return Integer.compare(this.rideId, other.getRideId());
	}

	public String toString() {
		return "Ride #" + rideId + ": " + pickupLocation + " (" + timeSlot.getStart().format()
				+ ") -> " + dropoffLocation + " (" + timeSlot.getEnd().format() + ")"
				+ ", Driver: " + driver.getName();
	}
}