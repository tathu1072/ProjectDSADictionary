
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Locale;

/**
 * Đọc dữ liệu từ điển từ file txt, KHÔNG giới hạn số từ
 * (mảng tự động tăng gấp đôi khi đầy).
 * Định dạng mỗi dòng: "<từ_tiếng_Anh> <nghĩa_tiếng_Việt>"
 */
public class DictionaryLoader {
    private static final int INITIAL_CAPACITY = 1024;       // Độ dài mảng lúc đầu
    private String[] words = new String[INITIAL_CAPACITY];  // Mảng lưu từ tiếng Anh
    private String[] meanings = new String[INITIAL_CAPACITY]; // Mảng lưu nghĩa tiếng Việt tương ứng
    private int size = 0;                                   // Số từ đã đọc (vị trí chèn tiếp theo)

    // Đọc file UTF-8 và nạp dữ liệu vào 2 mảng song song words[] và meanings[]
    public int load(String path) throws IOException {
        size = 0; // Đặt lại số lượng từ khi gọi load nhiều lần

        // try-with-resources giúp BufferedReader tự động đóng file khi đọc xong hoặc gặp lỗi
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(path), StandardCharsets.UTF_8)) {
            String line;

            while ((line = reader.readLine()) != null) { // Đọc đến hết file, không giới hạn số dòng
                // Xóa ký tự BOM (\uFEFF) nếu có, sau đó loại bỏ khoảng trắng ở hai đầu
                line = line.replace("\uFEFF", "").trim();

                // Tìm khoảng trắng đầu tiên để tách từ tiếng Anh và phần nghĩa phía sau
                int space = line.indexOf(' ');

                if (space > 0) {
                    if (size == words.length) grow();   // Mở rộng sức chứa: tăng gấp đôi 2 mảng words[] và meanings[], giữ nguyên dữ liệu cũ

                    words[size] = line.substring(0, space).toLowerCase(Locale.ROOT);
                    meanings[size] = line.substring(space + 1).trim();

                    size++;
                }
            }
        }

        return size;
    }

    // Đọc file rồi đưa từng cặp (từ, nghĩa) vào bảng băm và cây Trie
    // Trả về số lượng từ đã đọc
    public int load(String path, MyHashTable table, Trie trie) throws IOException {
        int count = load(path);

        for (int i = 0; i < count; i++) {
            if (table != null) table.put(words[i], meanings[i]);
            if (trie != null) trie.insert(words[i]);
        }

        return count;
    }

    // Tăng gấp đôi độ dài của cả 2 mảng và giữ nguyên dữ liệu cũ
    // Mở rộng sức chứa: tăng gấp đôi 2 mảng words[] và meanings[], giữ nguyên dữ liệu cũ
    private void grow() {
        int newLength = words.length * 2;

        words = Arrays.copyOf(words, newLength);
        meanings = Arrays.copyOf(meanings, newLength);
    }

    // Trả về số lượng từ hiện có
    public int size() {
        return size;
    }

    // Lấy từ tiếng Anh tại vị trí i
    public String getWord(int i) {
        return words[i];
    }

    // Lấy nghĩa tiếng Việt tương ứng tại vị trí i
    public String getMeaning(int i) {
        return meanings[i];
    }

    // Tra cứu tuyến tính trên mảng
    // Dùng để kiểm tra độc lập hoặc đối chiếu tốc độ tìm kiếm
    public String lookup(String word) {
        if (word == null) return null;

        word = word.trim().toLowerCase(Locale.ROOT);

        for (int i = 0; i < size; i++) {
            if (words[i].equals(word)) return meanings[i];
        }

        return null;
    }
}
