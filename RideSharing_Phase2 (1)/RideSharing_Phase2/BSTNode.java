public class BSTNode<K extends Comparable<K>, T> {

	public K key;
	public T data;
	public BSTNode<K, T> left;
	public BSTNode<K, T> right;

	public BSTNode(K key, T data) {
		this.key = key;
		this.data = data;
		this.left = null;
		this.right = null;
	}
}
