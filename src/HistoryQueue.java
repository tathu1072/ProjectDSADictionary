import java.util.Locale;

/**
 * Lịch sử tra từ dùng mảng vòng sức chứa 20.
 * - Đầy mà thêm từ mới -> bỏ từ CŨ NHẤT (FIFO).
 * - Tra lại từ đã có -> đưa lên thành MỚI NHẤT, không trùng lặp.
 */
public class HistoryQueue {
    public static final int CAPACITY = 20; // Số lượng từ tối đa lưu trong lịch sử
    private final String[] data = new String[CAPACITY]; // Mảng vòng chứa các từ
    private int head = 0; // Vị trí của từ CŨ NHẤT trong mảng
    private int size = 0; // Số từ hiện có trong mảng

    // Số từ đang có trong lịch sử
    public int size() {
        return size;
    }

    // Rỗng khi chưa có từ nào
    public boolean isEmpty() {
        return size == 0;
    }

    // Đầy khi đã đủ 20 từ
    public boolean isFull() {
        return size == CAPACITY;
    }

    // Quy đổi "từ thứ i tính từ cũ nhất" (0..size-1) sang index thật trong mảng vòng
    private int pos(int i) {
        return (head + i) % CAPACITY;
    }

    // Thêm 1 từ vào lịch sử (trở thành từ mới nhất)
    public void offer(String word) {
        if (word == null) return; // Tránh lỗi NullPointerException
        // Chuẩn hóa về chữ thường và bỏ khoảng trắng thừa 2 đầu
        word = word.trim().toLowerCase(Locale.ROOT);
        if (word.isEmpty()) return;

        // Bước 1: Nếu từ đã tồn tại thì xóa vị trí cũ, lát nữa thêm lại ở cuối (mới nhất)
        for (int i = 0; i < size; i++) {
            if (data[pos(i)].equals(word)) {
                removeAt(i);
                break; // Mỗi từ chỉ xuất hiện tối đa 1 lần nên gặp là dừng
            }
        }

        // Bước 2: Nếu mảng đã đầy thì loại từ cũ nhất (ở head) và dời head sang ô kế tiếp
        if (isFull()) {
            data[head] = null;
            head = (head + 1) % CAPACITY;
            size--;
        }

        // Bước 3: Chèn từ mới vào vị trí trống sau cùng (mới nhất) và tăng size
        data[pos(size)] = word;
        size++;
    }

    // Xóa phần tử tại vị trí logic i và dồn các từ mới hơn lùi lại để không bị lỗ hổng
    private void removeAt(int i) {
        for (; i < size - 1; i++) {
            data[pos(i)] = data[pos(i + 1)];
        }
        data[pos(size - 1)] = null;
        size--;
    }

    // Trả về mảng các từ theo thứ tự MỚI NHẤT -> CŨ NHẤT (không tự in để dễ tái sử dụng)
    public String[] recentWordsArray() {
        String[] result = new String[size];
        for (int i = 0; i < size; i++) {
            result[i] = data[pos(size - 1 - i)];
        }
        return result;
    }
}