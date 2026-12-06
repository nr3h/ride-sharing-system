// Generic BST, the key can be any Comparable type.
public class BST<K extends Comparable<K>, T> implements IBST<K, T> {

	private BSTNode<K, T> root;
	private BSTNode<K, T> current;
	private int count;

	public BST() {
		root = null;
		current = null;
		count = 0;
	}

	public boolean empty() {
		return root == null;
	}

	public int size() {
		return count;
	}

	public boolean findKey(K key) {
		BSTNode<K, T> p = root;
		while (p != null) {
			int c = key.compareTo(p.key);
			if (c == 0) {
				current = p;
				return true;
			}
			p = (c < 0) ? p.left : p.right;
		}
		return false;
	}

	public T retrieve() {
		return current.data;
	}

	// counts the nodes visited, current is not changed
	public int nbKeyComp(K key) {
		int comparisons = 0;
		BSTNode<K, T> p = root;
		while (p != null) {
			comparisons++;
			int c = key.compareTo(p.key);
			if (c == 0) {
				break;
			}
			p = (c < 0) ? p.left : p.right;
		}
		return comparisons;
	}

	public boolean insert(K key, T data) {
		if (root == null) {
			root = current = new BSTNode<K, T>(key, data);
			count++;
			return true;
		}
		BSTNode<K, T> p = root;
		BSTNode<K, T> parent = null;
		int c = 0;
		while (p != null) {
			parent = p;
			c = key.compareTo(p.key);
			if (c == 0) {
				return false;
			}
			p = (c < 0) ? p.left : p.right;
		}
		BSTNode<K, T> node = new BSTNode<K, T>(key, data);
		if (c < 0) {
			parent.left = node;
		} else {
			parent.right = node;
		}
		current = node;
		count++;
		return true;
	}

	public boolean removeKey(K key) {
		BSTNode<K, T> p = root;
		BSTNode<K, T> parent = null;
		while (p != null) {
			int c = key.compareTo(p.key);
			if (c == 0) {
				break;
			}
			parent = p;
			p = (c < 0) ? p.left : p.right;
		}
		if (p == null) {
			return false;
		}

		// two children: copy the smallest node of the right subtree then delete it
		if (p.left != null && p.right != null) {
			BSTNode<K, T> min = p.right;
			BSTNode<K, T> minParent = p;
			while (min.left != null) {
				minParent = min;
				min = min.left;
			}
			p.key = min.key;
			p.data = min.data;
			p = min;
			parent = minParent;
		}

		// p has at most one child now
		BSTNode<K, T> child = (p.left != null) ? p.left : p.right;
		if (parent == null) {
			root = child;
		} else if (parent.left == p) {
			parent.left = child;
		} else {
			parent.right = child;
		}
		count--;
		current = root;
		return true;
	}

	public LinkedList<T> inOrder() {
		LinkedList<T> result = new LinkedList<T>();
		inOrder(root, result);
		return result;
	}

	private void inOrder(BSTNode<K, T> p, LinkedList<T> result) {
		if (p == null) {
			return;
		}
		inOrder(p.left, result);
		result.insert(p.data);
		inOrder(p.right, result);
	}

	// only goes to the subtrees that can have keys between low and high
	public LinkedList<T> rangeSearch(K low, K high) {
		LinkedList<T> result = new LinkedList<T>();
		rangeSearch(root, low, high, result);
		return result;
	}

	private void rangeSearch(BSTNode<K, T> p, K low, K high, LinkedList<T> result) {
		if (p == null) {
			return;
		}
		if (low.compareTo(p.key) < 0) {
			rangeSearch(p.left, low, high, result);
		}
		if (low.compareTo(p.key) <= 0 && high.compareTo(p.key) >= 0) {
			result.insert(p.data);
		}
		if (high.compareTo(p.key) > 0) {
			rangeSearch(p.right, low, high, result);
		}
	}

	// height in nodes (empty = 0)
	public int height() {
		return height(root);
	}

	private int height(BSTNode<K, T> p) {
		if (p == null) {
			return 0;
		}
		return 1 + Math.max(height(p.left), height(p.right));
	}
}
