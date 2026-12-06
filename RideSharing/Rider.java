/**
 * A single rider in the system. Extends Person and adds an email address
 * and a home city. Riders are compared and ordered by their unique ID.
 */
public class Rider extends Person implements IRider {

	private String email;
	private String homeCity;

	public Rider(int id, String name, String phoneNumber, String email, String homeCity) {
		super(id, name, phoneNumber);
		this.email = email;
		this.homeCity = homeCity;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getHomeCity() {
		return homeCity;
	}

	public void setHomeCity(String homeCity) {
		this.homeCity = homeCity;
	}

	// Orders riders strictly by ID: negative, zero or positive.
	public int compareTo(IRider other) {
		if (this.getId() < other.getId()) {
			return -1;
		} else if (this.getId() == other.getId()) {
			return 0;
		} else {
			return 1;
		}
	}

	public String toString() {
		return "Rider[" + super.toString() + ", Email: " + email + ", Home City: " + homeCity + "]";
	}
}
