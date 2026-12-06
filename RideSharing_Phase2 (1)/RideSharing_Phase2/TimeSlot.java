// Time interval [start, end). Two slots that overlap are equal in compareTo.
public class TimeSlot implements ITimeSlot {

	private final IDateTime start;
	private final IDateTime end;

	public TimeSlot(IDateTime start, IDateTime end) {
		if (start == null || end == null || start.compareTo(end) >= 0) {
			throw new IllegalArgumentException("Start must be before end");
		}
		this.start = start;
		this.end = end;
	}

	public IDateTime getStart() {
		return start;
	}

	public IDateTime getEnd() {
		return end;
	}

	// 0 means the two slots overlap
	public int compareTo(ITimeSlot other) {
		if (end.compareTo(other.getStart()) <= 0) {
			return -1;
		}
		if (start.compareTo(other.getEnd()) >= 0) {
			return 1;
		}
		return 0;
	}

	public String toString() {
		return "[" + start.format() + " - " + end.format() + ")";
	}
}
