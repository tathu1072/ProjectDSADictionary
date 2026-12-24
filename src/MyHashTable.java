import java.util.Locale;

/**
 * Bảng băm (Hash Table) tự cài đặt dùng cho từ điển (từ khóa -> nghĩa).
 * - Xử lý va chạm bằng phương pháp nối chuỗi (Separate Chaining): mỗi bucket là 1 danh sách liên kết đơn.
 * - Khi hệ số tải (size / capacity) vượt quá MAX_LOAD (0.75), bảng tự tăng gấp đôi kích thước và băm lại (rehash).
 *
 * Luồng thêm từ ở menu khi gặp từ trùng:
 *   if (!table.contains(word))  table.add(word, meaning);      // từ mới: thêm bình thường
 *   else {                                                     // từ đã tồn tại: báo cho người dùng
 *       hỏi "Từ này đã tồn tại, ghi đè nghĩa mới? (yes/no)"
 *       yes -> table.put(word, meaning);                       // ghi đè, nghĩa cũ bị bỏ
 *       no  -> không làm gì, giữ nghĩa cũ
 *   }
 */
public class MyHashTable {
    // Đại diện cho 1 nút (node) trong danh sách liên kết tại mỗi bucket
    private static class Node {
        String word;     // Từ khóa (đã được chuẩn hóa chữ thường, bỏ khoảng trắng 2 đầu)
        String meaning;  // Nghĩa của từ (đã bỏ khoảng trắng 2 đầu)
        Node next;       // Con trỏ trỏ tới nút tiếp theo trong cùng bucket nếu có va chạm

        // Khởi tạo nút mới với từ, nghĩa và tham chiếu tới nút kế tiếp
        Node(String word, String meaning, Node next) {
            this.word = word;
            this.meaning = meaning;
            this.next = next;
        }
    }

    private static final double MAX_LOAD = 0.75;      // Ngưỡng hệ số tải tối đa trước khi rehash
    private static final int DEFAULT_CAPACITY = 16;  // Số lượng bucket mặc định ban đầu

    private Node[] buckets;   // Mảng các bucket, mỗi phần tử là đầu (head) của 1 danh sách liên kết
    private int size;         // Tổng số cặp (word, meaning) hiện đang lưu trong bảng
    private int rehashCount;  // Đếm số lần bảng đã thực hiện rehash

    // Constructor mặc định: tạo bảng băm với sức chứa 16 bucket
    public MyHashTable() {
        this(DEFAULT_CAPACITY);
    }

    // Constructor có tham số: nếu initialCapacity <= 0 thì quay về mặc định 16
    public MyHashTable(int initialCapacity) {
        int cap = initialCapacity > 0 ? initialCapacity : DEFAULT_CAPACITY;
        this.buckets = new Node[cap];  // Khởi tạo mảng rỗng (mặc định các phần tử là null)
    }

    // Chuẩn hóa từ đầu vào: cắt khoảng trắng 2 đầu và đưa về chữ thường theo Locale.ROOT
    // Trả về null nếu đầu vào là null hoặc sau khi trim thành chuỗi rỗng
    private static String normalizeWord(String word) {
        if (word == null) return null;
        String cleaned = word.trim().toLowerCase(Locale.ROOT);
        return cleaned.isEmpty() ? null : cleaned;
    }
    // Chuẩn hóa nghĩa đầu vào: cắt khoảng trắng 2 đầu
    // Trả về null nếu đầu vào là null hoặc chuỗi rỗng/toàn khoảng trắng
    private static String normalizeMeaning(String meaning) {
        if (meaning == null) return null;
        String cleaned = meaning.trim();
        return cleaned.isEmpty() ? null : cleaned;
    }

    // Tính chỉ số bucket trong khoảng [0, capacity - 1] bằng hàm băm tự cài đặt (không dùng String.hashCode())
    // Phép toán "& 0x7fffffff" xóa bit dấu (bit thứ 31) để đảm bảo kết quả luôn >= 0
    private int bucketIndex(String word, int capacity) {
        int h = 0;
        for (int i = 0; i < word.length(); i++) {
            h = h * 31 + word.charAt(i);
        }
        return (h & 0x7fffffff) % capacity;
    }

    // Tìm và trả về Node có word trùng khớp tại bucket thứ index; không thấy thì trả về null
    private Node findNode(int index, String word) {
        for (Node cur = buckets[index]; cur != null; cur = cur.next) {
            if (cur.word.equals(word)) return cur;
        }
        return null;
    }

    /** Tra nghĩa; không có trả về null. */
    public String get(String word) {
        String key = normalizeWord(word);  // Chuẩn hóa từ trước khi tra cứu
        if (key == null) return null;      // Từ không hợp lệ -> trả về null
        // Tìm node theo chỉ số bucket hiện tại; nếu có thì trả về meaning, không có thì null
        Node found = findNode(bucketIndex(key, buckets.length), key);
        return found != null ? found.meaning : null;
    }

    // Kiểm tra xem từ có tồn tại trong bảng băm hay không
    public boolean contains(String word) {
        return get(word) != null;
    }

    /**
     * Thêm từ MỚI. Không ghi đè nếu từ đã tồn tại.
     * Trả về false khi từ đã tồn tại HOẶC dữ liệu không hợp lệ,
     * nên menu hãy gọi contains(word) trước để biết đó là trường hợp nào.
     */
    public boolean add(String word, String meaning) {
        String key = normalizeWord(word);          // Chuẩn hóa từ
        String value = normalizeMeaning(meaning);  // Chuẩn hóa nghĩa
        if (key == null || value == null) return false;  // Dữ liệu rỗng/null thì không thêm
        int idx = bucketIndex(key, buckets.length);
        if (findNode(idx, key) != null) return false;  // Từ đã tồn tại -> không ghi đè, trả về false
        insertAtHead(idx, key, value);  // Chèn từ mới vào đầu danh sách của bucket idx
        return true;
    }

    /**
     * Thêm mới HOẶC ghi đè nghĩa (dùng khi người dùng chọn yes ở menu): nghĩa cũ bị bỏ.
     * Trả về true nếu đã thêm/ghi đè, false nếu dữ liệu không hợp lệ (để menu báo lỗi đúng).
     */
    public boolean put(String word, String meaning) {
        String key = normalizeWord(word);          // Chuẩn hóa từ
        String value = normalizeMeaning(meaning);  // Chuẩn hóa nghĩa
        if (key == null || value == null) return false;  // Bỏ qua nếu dữ liệu không hợp lệ
        int idx = bucketIndex(key, buckets.length);
        Node found = findNode(idx, key);
        if (found != null) {
            found.meaning = value;  // Đã có từ -> cập nhật lại nghĩa mới và kết thúc
            return true;
        }
        insertAtHead(idx, key, value);  // Chưa có từ -> thêm mới vào đầu danh sách
        return true;
    }

    // Chèn node mới vào đầu danh sách liên kết tại bucket idx và kiểm tra ngưỡng rehash
    private void insertAtHead(int idx, String key, String value) {
        buckets[idx] = new Node(key, value, buckets[idx]);  // Node mới trỏ next tới head cũ, rồi thành head mới
        size++;  // Tăng tổng số phần tử đang lưu
        // Nếu hệ số tải vượt quá 0.75 thì mở rộng bảng và băm lại toàn bộ phần tử
        if ((double) size / buckets.length > MAX_LOAD) {
            rehash();
        }
    }

    // Xóa từ khỏi bảng băm; trả về true nếu xóa được, false nếu từ không tồn tại hoặc không hợp lệ
    public boolean remove(String word) {
        String key = normalizeWord(word);
        if (key == null) return false;
        int idx = bucketIndex(key, buckets.length);
        Node prev = null;         // Giữ node đứng ngay trước node hiện tại (cur)
        Node cur = buckets[idx];  // Bắt đầu duyệt từ đầu danh sách của bucket idx
        while (cur != null) {
            if (cur.word.equals(key)) {
                // Nếu cur là node đầu tiên thì cập nhật lại đầu bucket; ngược lại nối prev bỏ qua cur
                if (prev == null) buckets[idx] = cur.next;
                else prev.next = cur.next;

                size--;      // Giảm số lượng phần tử sau khi xóa thành công
                return true;
            }
            prev = cur;      // Tiến prev lên
            cur = cur.next;  // Tiến cur sang node tiếp theo
        }
        return false;  // Không tìm thấy từ cần xóa
    }

    // Tạo mảng mới gấp đôi số bucket và chuyển toàn bộ node sang vị trí mới theo sức chứa mới
    private void rehash() {
        Node[] oldBuckets = buckets;                // Lưu lại mảng cũ
        buckets = new Node[oldBuckets.length * 2];  // Tạo mảng mới có kích thước gấp đôi
        // Duyệt qua từng bucket ở mảng cũ
        for (Node head : oldBuckets) {
            Node cur = head;
            while (cur != null) {
                Node next = cur.next;  // Lưu lại node kế tiếp trước khi thay đổi con trỏ cur.next
// Tính lại chỉ số bucket mới vì sức chứa (capacity) đã thay đổi
                int newIdx = bucketIndex(cur.word, buckets.length);

                // Chèn node cur vào đầu danh sách liên kết tại bucket mới newIdx
                cur.next = buckets[newIdx];
                buckets[newIdx] = cur;

                cur = next;  // Chuyển sang xử lý node tiếp theo của danh sách cũ
            }
        }
        rehashCount++;  // Ghi nhận đã hoàn thành thêm 1 lần rehash
    }

    // Trả về mảng chứa tất cả các từ khóa hiện có trong bảng băm
    public String[] allWords() {
        String[] result = new String[size];
        int i = 0;
        for (Node head : buckets) {
            for (Node cur = head; cur != null; cur = cur.next) {
                result[i++] = cur.word;  // Ghi từng word vào mảng kết quả
            }
        }
        return result;
    }

    // Trả về số lượng cặp (word, meaning) hiện đang có
    public int size() {
        return size;
    }

    // Trả về tổng số bucket hiện tại của mảng buckets
    public int capacity() {
        return buckets.length;
    }

    // Trả về số lần bảng băm đã thực hiện rehash
    public int getRehashCount() {
        return rehashCount;
    }
}