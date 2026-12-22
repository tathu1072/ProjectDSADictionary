import java.util.ArrayList;
import java.util.List;

// Cay tien to (Trie): chi luu cac tu (khong luu nghia), dung de goi y theo tien to.
// QUY UOC NHOM: nut con la mang 128 phan tu (ma ASCII) de chiu duoc dau nhay, dau gach noi.
// Tu co ky tu ngoai ASCII (ma >= 128) bi bo qua, khong dua vao Trie.
public class Trie {

    private static class TrieNode {
        TrieNode[] children = new TrieNode[128];   // chi so = ma ASCII cua ky tu
        boolean isEndOfWord;                       // true neu day la cuoi cua 1 tu
    }

    private TrieNode root = new TrieNode();        // goc rong, khong ung voi chu cai nao
    private int size = 0;                          // so tu dang luu

    public int size() { return size; }

    // Kiem tra moi ky tu cua s deu nam trong ASCII (ma < 128)
    private boolean isValid(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) >= 128) return false;
        }
        return true;
    }

    // Them 1 tu; tu da co thi khong lam gi them
    public void insert(String word) {
        if (word == null || word.isEmpty() || !isValid(word)) return;   // kiem tra truoc de khong tao nut do dang
        TrieNode cur = root;
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);
            if (cur.children[ch] == null) {
                cur.children[ch] = new TrieNode(); // thieu nut thi tao nut moi
            }
            cur = cur.children[ch];                // di xuong nut con
        }
        if (!cur.isEndOfWord) {                    // chi tang size khi la tu moi
            cur.isEndOfWord = true;                // danh dau het tu
            size++;
        }
    }
    // true neu tu ton tai day du trong Trie (khong chi la tien to)
    public boolean search(String word) {
        if (word == null || word.isEmpty()) return false;
        TrieNode node = findNode(word);
        return node != null && node.isEndOfWord;
    }

    // Di tu goc theo prefix; tra ve nut cuoi cua prefix, khong co duong di thi tra ve null
    private TrieNode findNode(String prefix) {
        TrieNode cur = root;
        for (int i = 0; i < prefix.length(); i++) {
            char ch = prefix.charAt(i);
            if (ch >= 128 || cur.children[ch] == null) return null;
            cur = cur.children[ch];
        }
        return cur;
    }
    // Tra ve toi da 'limit' tu bat dau bang prefix, theo thu tu a-z
    // Prefix khong co trong trie -> tra ve danh sach rong (khong tra null)
    public List<String> suggest(String prefix, int limit) {
        List<String> result = new ArrayList<>();
        if (prefix == null || limit <= 0) return result;
        TrieNode start = findNode(prefix);
        if (start == null) return result;          // khong co tu nao bat dau bang prefix
        collect(start, new StringBuilder(prefix), result, limit);
        return result;
    }
    // Duyet cay con cua node (DFS), gom cac tu vao result cho den khi du limit
    private void collect(TrieNode node, StringBuilder path, List<String> result, int limit) {
        if (result.size() >= limit) return;        // du roi thi dung
        if (node.isEndOfWord) {
            result.add(path.toString());           // path hien tai la 1 tu hoan chinh
        }
        for (char ch = 0; ch < 128; ch++) {        // duyet theo ma ASCII nen ket qua tu sap a-z
            TrieNode child = node.children[ch];
            if (child != null) {
                path.append(ch);                   // di xuong nhanh nay
                collect(child, path, result, limit);
                path.deleteCharAt(path.length() - 1);   // quay lui: bo chu vua them de thu nhanh ben canh
            }
        }
    }
    // Xoa 1 tu va cat cac nut thua; tra ve true neu xoa duoc, false neu tu khong ton tai
    public boolean delete(String word) {
        if (!search(word)) return false;
        deleteRec(root, word, 0);
        size--;
        return true;
    }
    // Tra ve true neu node nay co the bi go khoi cha (khong con ai can den no)
    private boolean deleteRec(TrieNode node, String word, int depth) {
        if (depth == word.length()) {
            node.isEndOfWord = false;              // bo co ket thuc tu
            return hasNoChildren(node);            // khong con con nao thi go duoc
        }
        char ch = word.charAt(depth);
        TrieNode child = node.children[ch];
        boolean canRemoveChild = deleteRec(child, word, depth + 1);
        if (canRemoveChild) {
            node.children[ch] = null;              // cat nhanh khong con dung
        }
        // node nay go duoc neu khong phai cuoi cua tu khac va khong con con nao
        return !node.isEndOfWord && hasNoChildren(node);
    }
    private boolean hasNoChildren(TrieNode node) {
        for (int i = 0; i < 128; i++) {
            if (node.children[i] != null) return false;
        }
        return true;
    }
}
