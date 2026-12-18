public class CustomStack<T> {

    private Object[] data;
    private int top_of_stack;

    public CustomStack(int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero."
            );
        }

        data = new Object[capacity];
        top_of_stack = -1;
    }

    public boolean isEmpty() {
        return top_of_stack == -1;
    }

    public boolean isFull() {
        return top_of_stack == data.length - 1;
    }

    private void increaseCapacity() {

        Object[] newData = new Object[data.length * 2];

        for (int i = 0; i < data.length; i++) {
            newData[i] = data[i];
        }

        data = newData;
    }

    public void push(T value) {

        if (isFull()) {
            increaseCapacity();
        }

        data[++top_of_stack] = value;
    }

    @SuppressWarnings("unchecked")
    public T pop() {

        if (isEmpty()) {
            System.out.println("Stack underflow");
            return null;
        }

        T value = (T) data[top_of_stack];

        data[top_of_stack] = null;
        top_of_stack--;

        return value;
    }

    @SuppressWarnings("unchecked")
    public T peek() {

        if (isEmpty()) {
            System.out.println("Stack underflow");
            return null;
        }

        return (T) data[top_of_stack];
    }

    public int size() {
        return top_of_stack + 1;
    }

    public void clear() {

        while (!isEmpty()) {
            data[top_of_stack] = null;
            top_of_stack--;
        }
    }

    public void display() {

        if (isEmpty()) {
            System.out.println("Stack is empty");
            return;
        }

        for (int i = top_of_stack; i >= 0; i--) {
            System.out.print(data[i] + ", ");
        }

        System.out.println();
    }
}