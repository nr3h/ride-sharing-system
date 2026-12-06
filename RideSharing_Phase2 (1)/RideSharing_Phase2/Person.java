public abstract class Person implements IPerson {

	private final int id;
	private String name;
	private String phoneNumber;
	private IBST<ITimeSlot, IRide> schedule;

	public Person(int id, String name, String phoneNumber) {
		this.id = id;
		this.name = name;
		setPhoneNumber(phoneNumber);
		this.schedule = new BST<ITimeSlot, IRide>();
	}

	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	// must be exactly 10 digits
	public void setPhoneNumber(String phoneNumber) {
		if (phoneNumber == null || phoneNumber.length() != 10) {
			throw new IllegalArgumentException("Phone number must be exactly 10 digits.");
		}
		for (int i = 0; i < phoneNumber.length(); i++) {
			char c = phoneNumber.charAt(i);
			if (c < '0' || c > '9') {
				throw new IllegalArgumentException("Phone number must contain digits only.");
			}
		}
		this.phoneNumber = phoneNumber;
	}

	public IBST<ITimeSlot, IRide> getSchedule() {
		return schedule;
	}

	public String toString() {
		return "ID: " + id + ", Name: " + name + ", Phone: " + phoneNumber;
	}
}
