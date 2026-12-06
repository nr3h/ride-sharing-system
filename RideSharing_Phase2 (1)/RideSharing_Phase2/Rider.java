public class Rider extends Person implements IRider {

	private String email;
	private String homeCity;

	public Rider(int id, String name, String email, String phoneNumber, String homeCity) {
		super(id, name, phoneNumber);
		this.email = email;
		this.homeCity = homeCity;
	}

	public String getEmail() {
		return email;
	}

	public String getHomeCity() {
		return homeCity;
	}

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
