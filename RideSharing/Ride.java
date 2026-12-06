/**
 * Abstract base class for a ride. Holds the data common to private and
 * shared rides. Pickup and drop-off times are final: they are set only in
 * the constructor and cannot be changed afterwards.
 */
public abstract class Ride implements IRide {

	private static int nextRideId = 1;  // shared counter that generates unique ride IDs

	private final int rideId;
	private String pickupLocation;
	private String dropoffLocation;
	private final IDateTime pickupTime;
	private final IDateTime dropoffTime;
	private IDriver driver;

	public Ride(String pickupLocation, IDateTime pickupTime,
			IDateTime dropoffTime, String dropoffLocation, IDriver driver) {
		this.rideId = nextRideId++;
		this.pickupLocation = pickupLocation;
		this.pickupTime = pickupTime;
		this.dropoffTime = dropoffTime;
		this.dropoffLocation = dropoffLocation;
		this.driver = driver;
	}

	public int getRideId() {
		return rideId;
	}

	public String getPickupLocation() {
		return pickupLocation;
	}

	public void setPickupLocation(String pickupLocation) {
		this.pickupLocation = pickupLocation;
	}

	public IDateTime getPickupTime() {
		return pickupTime;
	}

	public IDateTime getDropoffTime() {
		return dropoffTime;
	}

	public String getDropoffLocation() {
		return dropoffLocation;
	}

	public void setDropoffLocation(String dropoffLocation) {
		this.dropoffLocation = dropoffLocation;
	}

	public IDriver getDriver() {
		return driver;
	}

	public void setDriver(IDriver driver) {
		this.driver = driver;
	}

	// Implemented differently by PrivateRide (one rider) and SharedRide (many riders).
	public abstract boolean hasRider(int riderId);

	// Orders rides alphabetically by pickup location (case-insensitive).
	public int compareTo(IRide other) {
		return this.pickupLocation.compareToIgnoreCase(other.getPickupLocation());
	}

	public String toString() {
		return "Ride #" + rideId + ": " + pickupLocation + " (" + pickupTime.format()
				+ ") -> " + dropoffLocation + " (" + dropoffTime.format() + ")"
				+ ", Driver: " + (driver == null ? "none" : driver.getName());
	}
}
