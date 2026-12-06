/**
 * Abstract base class for every person in the system (riders and drivers).
 * Holds the fields shared by Rider and Driver so they are written once.
 * Person is abstract and cannot be instantiated directly.
 */
public abstract class Person implements IPerson {

	private final int id;               // unique, set once in the constructor
	private String name;
	private String phoneNumber;
	private LinkedList<IRide> rideHistory;

	public Person(int id, String name, String phoneNumber) {
		this.id = id;
		this.name = name;
		setPhoneNumber(phoneNumber);    // reuse the validation in the setter
		this.rideHistory = new LinkedList<IRide>();
	}

	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	/**
	 * Sets the phone number after checking it is exactly 10 digits.
	 * Throws IllegalArgumentException if the format is invalid.
	 */
	public void setPhoneNumber(String phoneNumber) {
		if (phoneNumber == null || phoneNumber.length() != 10) {
			throw new IllegalArgumentException("Phone number must be exactly 10 digits.");
		}
		for (int i = 0; i < phoneNumber.length(); i++) {
			char c = phoneNumber.charAt(i);
			if (c < '0' || c > '9') {   // only ASCII digits 0-9 are accepted
				throw new IllegalArgumentException("Phone number must contain digits only.");
			}
		}
		this.phoneNumber = phoneNumber;
	}

	public LinkedList<IRide> getRideHistory() {
		return rideHistory;
	}

	public String toString() {
		return "ID: " + id + ", Name: " + name + ", Phone: " + phoneNumber;
	}
}
