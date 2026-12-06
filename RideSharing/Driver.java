/**
 * A single driver in the system. Extends Person and adds a vehicle plate
 * and a vehicle type. Drivers are compared and ordered by their unique ID.
 */
public class Driver extends Person implements IDriver {

	private String vehiclePlate;
	private VehicleType vehicleType;

	public Driver(int id, String name, String phoneNumber, String vehiclePlate, VehicleType vehicleType) {
		super(id, name, phoneNumber);
		setVehiclePlate(vehiclePlate);   // reuse the validation in the setter
		this.vehicleType = vehicleType;
	}

	public String getVehiclePlate() {
		return vehiclePlate;
	}

	/**
	 * Sets the plate after checking the format: exactly 3 uppercase letters
	 * followed by 4 digits (e.g., ABC1234). Throws IllegalArgumentException otherwise.
	 */
	public void setVehiclePlate(String vehiclePlate) {
		if (vehiclePlate == null || vehiclePlate.length() != 7) {
			throw new IllegalArgumentException("Vehicle plate must be 3 uppercase letters followed by 4 digits (e.g. ABC1234).");
		}
		for (int i = 0; i < 3; i++) {
			char c = vehiclePlate.charAt(i);
			if (c < 'A' || c > 'Z') {
				throw new IllegalArgumentException("Vehicle plate must start with 3 uppercase letters.");
			}
		}
		for (int i = 3; i < 7; i++) {
			char c = vehiclePlate.charAt(i);
			if (c < '0' || c > '9') {
				throw new IllegalArgumentException("Vehicle plate must end with 4 digits.");
			}
		}
		this.vehiclePlate = vehiclePlate;
	}

	public VehicleType getVehicleType() {
		return vehicleType;
	}

	public void setVehicleType(VehicleType vehicleType) {
		this.vehicleType = vehicleType;
	}

	// Orders drivers strictly by ID: negative, zero or positive.
	public int compareTo(IDriver other) {
		return Integer.compare(this.getId(), other.getId());
	}

	public String toString() {
		return "Driver[" + super.toString() + ", Plate: " + vehiclePlate + ", Vehicle Type: " + vehicleType + "]";
	}
}
