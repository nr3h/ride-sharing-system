public class DateTime implements IDateTime {

	private final int year;
	private final int month;
	private final int day;
	private final int hour;
	private final int minute;

	public DateTime(int year, int month, int day, int hour, int minute) {
		if (month < 1 || month > 12 || day < 1 || day > daysInMonth(year, month)
				|| hour < 0 || hour > 23 || minute < 0 || minute > 59) {
			throw new IllegalArgumentException("Invalid date/time");
		}
		this.year = year;
		this.month = month;
		this.day = day;
		this.hour = hour;
		this.minute = minute;
	}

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

	// compares year, then month, day, hour, minute
	public int compareTo(IDateTime other) {
		int c = Integer.compare(year, other.getYear());
		if (c != 0) {
			return c;
		}
		c = Integer.compare(month, other.getMonth());
		if (c != 0) {
			return c;
		}
		c = Integer.compare(day, other.getDay());
		if (c != 0) {
			return c;
		}
		c = Integer.compare(hour, other.getHour());
		if (c != 0) {
			return c;
		}
		return Integer.compare(minute, other.getMinute());
	}

	public String format() {
		return String.format("%02d/%02d/%04d %02d:%02d", month, day, year, hour, minute);
	}

	public String toString() {
		return format();
	}
}
