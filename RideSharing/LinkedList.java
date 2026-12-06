/**
 * Generic singly linked list with a "current" cursor, as implemented in class.
 * All lists in the project (riders, drivers, rides, participants, results)
 * are built on top of this class instead of java.util collections.
 */
public class LinkedList<T> {

	private Node<T> head;
	private Node<T> current;

	public LinkedList() {
		head = null;
		current = null;
	}

	// Returns true if the list has no elements.
	public boolean empty() {
		return head == null;
	}

	// Returns true if current is the last element. Requires a non-empty list.
	public boolean last() {
		return current.next == null;
	}

	// A linked list is never full.
	public boolean full() {
		return false;
	}

	// Moves current to the first element.
	public void findFirst() {
		current = head;
	}

	// Moves current to the next element.
	public void findNext() {
		current = current.next;
	}

	// Returns the data stored at current.
	public T retrieve() {
		return current.data;
	}

	// Replaces the data stored at current.
	public void update(T val) {
		current.data = val;
	}

	// Inserts val after current, then makes the new node current.
	public void insert(T val) {
		Node<T> newNode = new Node<T>(val);
		if (head == null) {
			current = head = newNode;
		} else {
			newNode.next = current.next;
			current.next = newNode;
			current = newNode;
		}
	}

	/**
	 * Removes the element at current.
	 * After removal, current moves to the next element, or to head if the
	 * removed element was the last one. Does nothing on an empty list.
	 */
	public void remove() {
		if (head == null) {
			return;
		}

		// Removing the head node.
		if (current == head) {
			head = head.next;
			current = head;
			return;
		}

		// Find the node just before current.
		Node<T> prev = head;
		while (prev.next != current) {
			prev = prev.next;
		}
		prev.next = current.next;

		if (current.next == null) {
			current = head;
		} else {
			current = current.next;
		}
	}
}
