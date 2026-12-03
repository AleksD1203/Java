public class RingBuffer<T> {
    private final Object[] items;
    private int head;
    private int tail;

    public RingBuffer(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive.");
        }
        this.items = new Object[capacity + 1];
        this.head = 0;
        this.tail = 0;
    }

    public synchronized void put(T item) throws InterruptedException {
        while (isFull()) {
            wait();
        }
        items[tail] = item;
        tail = (tail + 1) % items.length;
        notifyAll();
    }

    @SuppressWarnings("unchecked")
    public synchronized T take() throws InterruptedException {
        while (isEmpty()) {
            wait();
        }
        T item = (T) items[head];
        items[head] = null;
        head = (head + 1) % items.length;
        notifyAll();
        return item;
    }

    private boolean isEmpty() {
        return head == tail;
    }

    private boolean isFull() {
        return (tail + 1) % items.length == head;
    }
}