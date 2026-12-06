public class Driver extends Person implements IDriver {

	private final String vehiclePlate;
	private final VehicleType vehicleType;

	public Driver(int id, String name, String phoneNumber, String vehiclePlate, VehicleType vehicleType) {
		super(id, name, phoneNumber);
		if (!isValidPlate(vehiclePlate)) {
			throw new IllegalArgumentException("Vehicle plate must be 3 uppercase letters followed by 4 digits (e.g. ABC1234)");
		}
		if (vehicleType == null) {
			throw new IllegalArgumentException("Vehicle type is required");
		}
		this.vehiclePlate = vehiclePlate;
		this.vehicleType = vehicleType;
	}

	// 3 uppercase letters then 4 digits, e.g. ABC1234
	private static boolean isValidPlate(String plate) {
		if (plate == null || plate.length() != 7) {
			return false;
		}
		for (int i = 0; i < 3; i++) {
			char c = plate.charAt(i);
			if (c < 'A' || c > 'Z') {
				return false;
			}
		}
		for (int i = 3; i < 7; i++) {
			char c = plate.charAt(i);
			if (c < '0' || c > '9') {
				return false;
			}
		}
		return true;
	}

	public String getVehiclePlate() {
		return vehiclePlate;
	}

	public VehicleType getVehicleType() {
		return vehicleType;
	}

	public int compareTo(IDriver other) {
		return Integer.compare(getId(), other.getId());
	}

	public String toString() {
		return "Driver[" + super.toString() + ", Plate: " + vehiclePlate + ", VehicleType: " + vehicleType + "]";
	}
}
