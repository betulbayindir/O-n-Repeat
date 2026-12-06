
import java.util.Comparator;

public class AVLTree<T> {

    // Root of the tree
    private Node root;

    // Used to compare two elements
    private Comparator<T> comparator;

    // Node class
    private class Node {

        T data;
        Node left;
        Node right;
        int height;

        public Node(T data) {
            this.data = data;
            left = null;
            right = null;
            height = 1;
        }
    }

    // Constructor
    public AVLTree(Comparator<T> comparator) {
        this.comparator = comparator;
        root = null;
    }

    // Returns the height of a node
    private int getHeight(Node current) {
        if (current == null) {
            return 0;
        }

        return current.height;
    }

    // Updates the height of a node
    private void updateHeight(Node current) {
        current.height = 1 + Math.max(
            getHeight(current.left),
            getHeight(current.right)
        );
    }

    // Calculates the balance factor
    private int getBalance(Node current) {
        if (current == null) {
            return 0;
        }

        return getHeight(current.left) -
               getHeight(current.right);
    }

    // Performs a right rotation
    private Node rotateRight(Node y) {

        Node x = y.left;
        Node temp = x.right;

        x.right = y;
        y.left = temp;

        updateHeight(y);
        updateHeight(x);

        return x;
    }

    // Performs a left rotation
    private Node rotateLeft(Node x) {

        Node y = x.right;
        Node temp = y.left;

        y.left = x;
        x.right = temp;

        updateHeight(x);
        updateHeight(y);

        return y;
    }

    // Balances a node if necessary
    private Node balance(Node current) {

        if (current == null) {
            return null;
        }

        updateHeight(current);

        int balanceFactor = getBalance(current);

        // Left-Left case
        if (balanceFactor > 1 &&
            getBalance(current.left) >= 0) {

            return rotateRight(current);
        }

        // Right-Right case
        if (balanceFactor < -1 &&
            getBalance(current.right) <= 0) {

            return rotateLeft(current);
        }

        // Left-Right case
        if (balanceFactor > 1 &&
            getBalance(current.left) < 0) {

            current.left = rotateLeft(current.left);
            return rotateRight(current);
        }

        // Right-Left case
        if (balanceFactor < -1 &&
            getBalance(current.right) > 0) {

            current.right = rotateRight(current.right);
            return rotateLeft(current);
        }

        return current;
    }

    // Insert an element into the tree
    public void insert(T data) {
        root = insert(root, data);
    }

    // Recursive insert method
    private Node insert(Node current, T data) {

        // Create a new node if position is empty
        if (current == null) {
            return new Node(data);
        }

        int result = comparator.compare(data, current.data);

        if (result < 0) {
            current.left = insert(current.left, data);
        }
        else if (result > 0) {
            current.right = insert(current.right, data);
        }
        // Equal values are ignored

        // Balance the tree after insertion
        return balance(current);
    }

    // Search for an element
    public boolean search(T data) {
        return search(root, data);
    }

    // Recursive search method
    private boolean search(Node current, T data) {

        if (current == null) {
            return false;
        }

        int result = comparator.compare(data, current.data);

        if (result == 0) {
            return true;
        }
        else if (result < 0) {
            return search(current.left, data);
        }
        else {
            return search(current.right, data);
        }
    }

    public T find(T data, Comparator<T> searchComparator) {
    	Node current = root;

    	while (current != null) {

    		int result = searchComparator.compare(data, current.data);

    		if (result == 0) {
    			return current.data;
    		} else if (result < 0) {
    			current = current.left;
    		} else {
    			current = current.right;
    		}
    	}

    	return null;
    }

    // Remove an element
    public void remove(T data) {
        root = remove(root, data);
    }

    // Recursive remove method
    private Node remove(Node current, T data) {

        if (current == null) {
            return null;
        }

        int result = comparator.compare(data, current.data);

        if (result < 0) {
            current.left = remove(current.left, data);
        }
        else if (result > 0) {
            current.right = remove(current.right, data);
        }
        else {

            // Case 1: No left child
            if (current.left == null) {
                return current.right;
            }

            // Case 2: No right child
            if (current.right == null) {
                return current.left;
            }

            // Case 3: Two children
            Node successor = findMin(current.right);

            current.data = successor.data;

            current.right = remove(
                current.right, successor.data
            );
        }

        // Balance the tree after removal
        return balance(current);
    }

    // Find the smallest element
    private Node findMin(Node current) {

        while (current.left != null) {
            current = current.left;
        }

        return current;
    }

    // Display elements in sorted order
    public void inOrderTraversal() {
        inOrderTraversal(root);
        System.out.println();
    }

    // Recursive in-order traversal
    private void inOrderTraversal(Node current) {

        if (current != null) {

            inOrderTraversal(current.left);

            System.out.print(current.data + " ");

            inOrderTraversal(current.right);
        }
    }
}
