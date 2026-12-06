/**
 * Represents a single point in time (year, month, day, hour, minute).
 * Used by Ride for the pickup and drop-off times.
 * All fields are final, so a DateTime cannot be modified after creation.
 */
public class DateTime implements IDateTime {

	private final int year;
	private final int month;
	private final int day;
	private final int hour;
	private final int minute;

	/**
	 * Creates a date/time after validating every field.
	 * Throws IllegalArgumentException if any value is out of range
	 * (e.g., month 13, February 30, hour 24).
	 */
	public DateTime(int year, int month, int day, int hour, int minute) {
		if (year < 1) {
			throw new IllegalArgumentException("Year must be positive.");
		}
		if (month < 1 || month > 12) {
			throw new IllegalArgumentException("Month must be between 1 and 12.");
		}
		if (day < 1 || day > daysInMonth(year, month)) {
			throw new IllegalArgumentException("Invalid day for the given month.");
		}
		if (hour < 0 || hour > 23) {
			throw new IllegalArgumentException("Hour must be between 0 and 23.");
		}
		if (minute < 0 || minute > 59) {
			throw new IllegalArgumentException("Minute must be between 0 and 59.");
		}
		this.year = year;
		this.month = month;
		this.day = day;
		this.hour = hour;
		this.minute = minute;
	}

	/**
	 * Builds a DateTime from text in the CSV format "MM/DD/YYYY HH:MM"
	 * (e.g., "10/28/2026 08:45"). Used by loadRidesFromCSV.
	 * Throws IllegalArgumentException if the text does not match the format.
	 */
	public static DateTime parse(String text) {
		if (text == null) {
			throw new IllegalArgumentException("Date/time text is null.");
		}
		String[] dateAndTime = text.trim().split(" ");
		if (dateAndTime.length != 2) {
			throw new IllegalArgumentException("Expected format MM/DD/YYYY HH:MM.");
		}
		String[] dateParts = dateAndTime[0].split("/");
		String[] timeParts = dateAndTime[1].split(":");
		if (dateParts.length != 3 || timeParts.length != 2) {
			throw new IllegalArgumentException("Expected format MM/DD/YYYY HH:MM.");
		}
		// Integer.parseInt throws NumberFormatException, a subclass of IllegalArgumentException
		int month = Integer.parseInt(dateParts[0]);
		int day = Integer.parseInt(dateParts[1]);
		int year = Integer.parseInt(dateParts[2]);
		int hour = Integer.parseInt(timeParts[0]);
		int minute = Integer.parseInt(timeParts[1]);
		return new DateTime(year, month, day, hour, minute);
	}

	// Returns how many days the given month has, taking leap years into account.
	private static int daysInMonth(int year, int month) {
		switch (month) {
			case 2:
				boolean leap = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
				return leap ? 29 : 28;
			case 4:
			case 6:
			case 9:
			case 11:
				return 30;
			default:
				return 31;
		}
	}

	public int getYear() {
		return year;
	}

	public int getMonth() {
		return month;
	}

	public int getDay() {
		return day;
	}

	public int getHour() {
		return hour;
	}

	public int getMinute() {
		return minute;
	}

	// Formats as "MM/DD/YYYY HH:MM", padding with leading zeros (e.g., "09/04/2026 07:05").
	public String format() {
		return twoDigits(month) + "/" + twoDigits(day) + "/" + year + " "
				+ twoDigits(hour) + ":" + twoDigits(minute);
	}

	// Adds a leading zero to numbers below 10.
	private static String twoDigits(int value) {
		return (value < 10 ? "0" : "") + value;
	}

	/**
	 * Compares chronologically: year first, then month, day, hour, minute.
	 * The first field that differs decides the result.
	 * Returns negative if this is earlier, 0 if equal, positive if later.
	 */
	public int compareTo(IDateTime other) {
		if (year != other.getYear()) {
			return year - other.getYear();
		}
		if (month != other.getMonth()) {
			return month - other.getMonth();
		}
		if (day != other.getDay()) {
			return day - other.getDay();
		}
		if (hour != other.getHour()) {
			return hour - other.getHour();
		}
		return minute - other.getMinute();
	}

	public String toString() {
		return format();
	}
}
