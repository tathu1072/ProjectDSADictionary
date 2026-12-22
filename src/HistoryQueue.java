// Hang doi luu lich su cac tu tra gan nhat
/*
// i-th item is at a[(head + i) % C]
void offer(long x) {          // size < C
  a[(head + size) % C] = x; size++;
}
long poll() {                 // size > 0
  long x = a[head];
  head = (head + 1) % C; size--;
  return x;
}
 */
//data.length=C
public class HistoryQueue {
    private String[] data;   // mang chua cac tu
    private int head;        // vi tri trong mang cua tu cu nhat
    private int size;        // so tu hien co
    public HistoryQueue(int capacity) {
        data = new String[capacity];
        head = 0;
        size = 0;
    }
    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
    public boolean isFull() { return size == data.length; }
    // Tim vi tri logic cua word (0 = cu nhat, size - 1 = moi nhat); khong co thi tra ve -1
    private int find(String word) {
        for (int i = 0; i < size; i++) {
            if (data[(head + i) % data.length].equals(word)) return i;
        }
        return -1;
    }
    // Go phan tu o vi tri logic i: don cac phan tu phia sau len 1 o
    private void removeAt(int i) {
        for (int j = i; j < size - 1; j++) {
            data[(head + j) % data.length] = data[(head + j + 1) % data.length];
        }
        data[(head + size - 1) % data.length] = null;   // xoa o cuoi vua bi du ra
        size--;
    }
    // Them 1 tu vao lich su
    public void enqueue(String word) {
        int pos = find(word);
        if (pos != -1) {
            removeAt(pos);          // tu da co: go ra, lat nua them lai o cuoi
        } else if (isFull()) {
            dequeue();              // tu moi ma day: bo tu cu nhat
        }
        data[(head + size) % data.length] = word;   // ghi vao cuoi hang doi
        size++;
    }
    // Lay va bo tu cu nhat; rong thi tra ve null
    public String dequeue() {
        if (isEmpty()) return null;
        String oldest = data[head];
        data[head] = null;
        head = (head + 1) % data.length;
        size--;
        return oldest;
    }

}
