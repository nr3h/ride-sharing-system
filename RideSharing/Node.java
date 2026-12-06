/**
 * A single node of the generic linked list: holds one element and a
 * reference to the next node.
 */
public class Node<T> {

	public T data;
	public Node<T> next;

	public Node() {
		data = null;
		next = null;
	}

	public Node(T val) {
		data = val;
		next = null;
	}
}
