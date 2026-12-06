// Generic singly linked list with a current pointer (as done in class).
public class LinkedList<T> {

	private Node<T> head;
	private Node<T> current;

	public LinkedList() {
		head = null;
		current = null;
	}

	public boolean empty() {
		return head == null;
	}

	public boolean last() {
		return current.next == null;
	}

	public boolean full() {
		return false;
	}

	public void findFirst() {
		current = head;
	}

	public void findNext() {
		current = current.next;
	}

	public T retrieve() {
		return current.data;
	}

	public void update(T val) {
		current.data = val;
	}

	// inserts after current, then the new node becomes current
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

	// removes current; current moves to the next node (or to head if it was the last)
	public void remove() {
		if (head == null) {
			return;
		}
		if (current == head) {
			head = head.next;
			current = head;
			return;
		}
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
