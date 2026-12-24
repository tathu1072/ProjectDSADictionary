import java.util.ArrayList;
import java.util.Locale;

/**
 * Cây tiền tố (Trie): lưu các từ tiếng Anh (a..z) để gợi ý khi gõ dở (theo tiền tố).
 * Mỗi nút có 26 con, ứng với 26 chữ cái a..z. Đi từ gốc theo từng chữ cái của từ.
 * Ví dụ lưu "car" và "cat":  gốc -> c -> a -> r (đánh dấu hết từ)
 *                                          \-> t (đánh dấu hết từ)
 */
public class Trie {
    private static class Node {
        Node[] child = new Node[26];  // child[0] = 'a', child[1] = 'b', ...
        boolean isWord = false;       // true nếu đường đi từ gốc đến nút này tạo thành 1 từ
    }

    private static final int MAX_SUGGEST = 10;  // gợi ý tối đa bao nhiêu từ
    private Node root = new Node();             // bỏ final để clear() có thể tạo gốc mới
    private int size = 0;                       // số từ đang lưu

    /**
     * Chuẩn hóa: bỏ khoảng trắng, đổi chữ thường theo Locale.ROOT.
     * Trả về null nếu rỗng hoặc có ký tự không phải a..z (Trie này chỉ lưu chữ cái).
     */
    private static String clean(String s) {
        if (s == null) return null;
        s = s.trim().toLowerCase(Locale.ROOT);
        if (s.isEmpty()) return null;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 'a' || c > 'z') return null;
        }
        return s;
    }

    /**
     * Đi theo chuỗi s từ gốc, trả về nút ở cuối đường đi (null nếu không có đường).
     */
    private Node find(String s) {
        Node node = root;
        for (int i = 0; i < s.length(); i++) {
            node = node.child[s.charAt(i) - 'a'];
            if (node == null) return null;
        }
        return node;
    }

    /**
     * Thêm 1 từ vào Trie.
     */
    public void insert(String word) {
        String w = clean(word);
        if (w == null) return;

        Node node = root;
        for (int i = 0; i < w.length(); i++) {
            int c = w.charAt(i) - 'a';
            if (node.child[c] == null) {
                node.child[c] = new Node();  // chưa có đường thì tạo nút mới
            }
            node = node.child[c];
        }
        if (!node.isWord) {  // từ mới thì mới tăng size
            node.isWord = true;
            size++;
        }
    }

    /**
     * Kiểm tra từ có trong Trie không (phải đúng cả từ, không phải chỉ tiền tố).
     */
    public boolean search(String word) {
        String w = clean(word);
        if (w == null) return false;
        Node node = find(w);
        return node != null && node.isWord;
    }

    /**
     * Kiểm tra có ít nhất 1 từ bắt đầu bằng prefix hay không.
     */
    public boolean startsWith(String prefix) {
        String p = clean(prefix);
        if (p == null) return false;
        return find(p) != null;
    }

    // Kết quả đệ quy xóa: deleted = có xóa được từ không, canRemove = có thể cắt nút này khỏi cha không
    private static class DeleteResult {
        final boolean deleted;
        final boolean canRemove;

        DeleteResult(boolean deleted, boolean canRemove) {
            this.deleted = deleted;
            this.canRemove = canRemove;
        }
    }

    /**
     * Xóa 1 từ chỉ trong 1 lượt duyệt. Trả về true nếu có từ và đã xóa.
     */
    public boolean delete(String word) {
        String w = clean(word);
        if (w == null) return false;
        DeleteResult res = delete(root, w, 0);
        if (!res.deleted) return false;
        size--;
        return true;
    }

    /**
     * Xóa đệ quy 1 lượt: trả về DeleteResult (deleted cho biết có xóa được từ không;
     * canRemove = true nếu nút node có thể bỏ đi vì không còn là từ và không còn con),
     * để nút cha cắt nó ra. Nhờ vậy xóa "card" không làm mất "car", và không để nút thừa.
     */
    private DeleteResult delete(Node node, String w, int i) {
        if (node == null) {
            return new DeleteResult(false, false);  // không có đường đi -> từ không tồn tại
        }
        if (i == w.length()) {
            if (!node.isWord) {
                return new DeleteResult(false, !hasChild(node));  // chỉ là tiền tố, không phải từ
            }
            node.isWord = false;  // đến cuối từ: bỏ dấu "hết từ"
            return new DeleteResult(true, !hasChild(node));
        } else {
            int c = w.charAt(i) - 'a';
            DeleteResult childRes = delete(node.child[c], w, i + 1);
            if (childRes.canRemove) {
                node.child[c] = null;  // con không còn dùng nữa thì cắt đi
            }
            return new DeleteResult(childRes.deleted, !node.isWord && !hasChild(node));
        }
    }

    private boolean hasChild(Node node) {
        for (Node c : node.child) {
            if (c != null) return true;
        }
        return false;
    }

    /**
     * Xóa toàn bộ từ trong Trie.
     */
    public void clear() {
        root = new Node();  // đặt lại gốc rỗng
        size = 0;           // đặt lại số từ về 0
    }

    /**
     * Gợi ý tối đa 10 từ bắt đầu bằng prefix, theo thứ tự bảng chữ cái.
     */
    public String[] suggest(String prefix) {
        ArrayList<String> result = new ArrayList<>();
        String p = clean(prefix);
        if (p != null) {
            Node node = find(p);  // đi đến nút cuối của tiền tố
            if (node != null) {
                collect(node, new StringBuilder(p), result);
            }
        }
        return result.toArray(new String[0]);
    }

    /**
     * Duyệt các nút bên dưới (DFS, thăm a -> z) và thu các từ tìm được.
     */
    private void collect(Node node, StringBuilder sb, ArrayList<String> result) {
        if (result.size() >= MAX_SUGGEST) return;
        if (node.isWord) result.add(sb.toString());

        for (int c = 0; c < 26; c++) {
            if (node.child[c] != null) {
                sb.append((char) ('a' + c));        // đi xuống con c
                collect(node.child[c], sb, result);
                sb.setLength(sb.length() - 1);      // quay lại, bỏ chữ vừa thêm
            }
        }
    }

    /**
     * Số từ đang lưu.
     */
    public int size() {
        return size;
    }
}
