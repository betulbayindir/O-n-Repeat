

public class SinglyLinkedList<T> {

    // Points to the first node
    private Node head;

    // Points to the last node
    private Node tail;

    // Keeps track of the number of nodes
    private int size;

    // Node class
    private class Node {

        T data;
        Node next;

        // Constructor
        public Node(T data) {
            this.data = data;
            this.next = null;
        }
    }

    // Checks if the list is empty
    public boolean isEmpty() {
        return head == null;
    }

    // Returns the number of elements
    public int size() {
        return size;
    }

    // Adds an element at the beginning
    public void addFirst(T data) {

        // Create a new node
        Node newNode = new Node(data);

        // Point new node to the current head
        newNode.next = head;

        // Make new node the head
        head = newNode;

        // If the list was empty, update tail too
        if (tail == null) {
            tail = newNode;
        }

        size++;
    }

    // Adds an element at the end
    public void addLast(T data) {

        // Create a new node
        Node newNode = new Node(data);

        // If the list is empty
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {

            // Connect the current tail to the new node
            tail.next = newNode;

            // Update tail
            tail = newNode;
        }

        size++;
    }

    // Removes the first occurrence of an element
    public void remove(T data) {

        // Check if the list is empty
        if (head == null) {
            return;
        }

        // If the element is at the beginning
        if (head.data.equals(data)) {
            head = head.next;
            size--;

            // If the list becomes empty, update tail
            if (head == null) {
                tail = null;
            }

            return;
        }

        // Search for the element
        Node current = head;

        while (current.next != null &&
               !current.next.data.equals(data)) {
            current = current.next;
        }

        // If the element was found
        if (current.next != null) {
            current.next = current.next.next;
            size--;

            // Update tail if the last node was removed
            if (current.next == null) {
                tail = current;
            }
        }
    }
    
    public T get(int index) {

        // Check if the index is valid
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Invalid index: " + index);
        }

        Node current = head;

        // Move through the list until reaching the index
        for (int i = 0; i < index; i++) {
            current = current.next;
        }

        return current.data;
    }
    
    public Object[] toArray() {

        Object[] array = new Object[size];

        Node current = head;

        for (int i = 0; i < size; i++) {
            array[i] = current.data;
            current = current.next;
        }

        return array;
    }

    // Displays all elements
    public void display() {

        Node current = head;

        while (current != null) {
            System.out.print(current.data + " -> ");
            current = current.next;
        }

        System.out.println("null");
    }
}
