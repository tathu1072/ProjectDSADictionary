import java.io.IOException;
import java.util.Arrays;

/**
 * Lớp trung gian giữa Main (menu) và các cấu trúc dữ liệu.
 * Ghép MyHashTable + Trie + HistoryQueue và GIỮ ĐỒNG BỘ giữa chúng.
 */
public class DictionaryService {
    private final MyHashTable table = new MyHashTable();      // từ -> nghĩa (tra nghĩa nhanh)
    private final Trie trie = new Trie();                     // gợi ý theo tiền tố
    private final HistoryQueue history = new HistoryQueue();  // 20 từ tra gần nhất
    // Nạp từ điển từ file vào bảng băm và trie. Trả về số từ đã nạp.
    public int load(String path) throws IOException {
        return new DictionaryLoader().load(path, table, trie);
    }
    // Từ hợp lệ khi chỉ gồm chữ cái a-z (không phân biệt hoa thường)
    public static boolean isValidWord(String word) {
        return word != null && word.trim().matches("[a-zA-Z]+");
    }
    // Từ đã có trong từ điển chưa
    public boolean contains(String word) {
        return table.contains(word);
    }
    // Tra nghĩa. Tra được thì lưu từ vào lịch sử; không có thì trả về null.
    public String lookup(String word) {
        String meaning = table.get(word);
        if (meaning != null) {
            history.offer(word); // Đã cập nhật khớp với HistoryQueue
        }
        return meaning;
    }
    // Xem nghĩa mà KHÔNG lưu vào lịch sử
    public String getMeaning(String word) {
        return table.get(word);
    }
    // Gợi ý tối đa 10 từ bắt đầu bằng prefix
    public String[] suggest(String prefix) {
        return trie.suggest(prefix);
    }
    // Thêm từ MỚI vào cả bảng băm và trie
    public boolean addWord(String word, String meaning) {
        if (!isValidWord(word)) return false;
        if (!table.add(word, meaning)) return false;
        trie.insert(word);
        return true;
    }
    // Ghi đè nghĩa của từ ĐÃ CÓ
    public boolean overwriteMeaning(String word, String meaning) {
        if (!table.contains(word)) return false;
        if (meaning == null || meaning.trim().isEmpty()) return false;
        table.put(word, meaning);
        return true;
    }
    // Xóa từ khỏi cả bảng băm và trie
    public boolean removeWord(String word) {
        if (!table.remove(word)) return false;
        trie.delete(word);
        return true;
    }
    // Lịch sử tra từ mới nhất đến cũ nhất (tự lọc bỏ từ đã bị xóa khỏi từ điển)
    public String[] getHistory() {
        String[] all = history.recentWordsArray(); // Đã cập nhật khớp với HistoryQueue
        String[] alive = new String[all.length];
        int count = 0;
        for (String w : all) {
            if (w != null && table.contains(w)) alive[count++] = w;
        }
        return Arrays.copyOf(alive, count);
    }
    // Lấy toàn bộ từ khóa hiện có trong từ điển
    public String[] allWords() {
        return table.allWords();
    }
    // Số từ trong từ điển
    public int size() {
        return table.size();
    }
    // Kiểm tra bảng băm và trie đang có cùng số từ
    public boolean isConsistent() {
        return table.size() == trie.size();
    }
}