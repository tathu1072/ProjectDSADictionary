import java.util.ArrayList;
import java.util.List;
// Bang bam tu cai dat: xu ly dung do bang noi ket (danh sach lien ket), co rehash.
// Luu cap (tu, nghia). Khong dung HashMap ben trong.
public class MyHashTable {
    // Nut cua chuoi lien ket tai moi ngan
    private static class Node {
        String word;
        String meaning;
        Node next;

        Node(String word, String meaning, Node next) {
            this.word = word;
            this.meaning = meaning;
            this.next = next;
        }
    }
    private Node[] table;                          // mang cac ngan
    private int size;                              // so cap (tu, nghia) hien dang co
    private static final double MAX_LOAD = 0.75;   // vuot nguong nay thi rehash
    // He so tai = size / capacity: so phan tu trung binh trong moi ngan
    public MyHashTable() { this(16); }             // constructor mac dinh, goi constructor kia voi 16 ngan
    public MyHashTable(int capacity) {
        if (capacity < 1) capacity = 16;           // chan truong hop capacity khong hop le
        table = new Node[capacity];                // tao mang gom capacity ngan, moi ngan la null
        size = 0;                                  // luc dau chua co tu nao
    }
    public int size() { return size; }             // so cap (tu, nghia) dang luu
    public int capacity() { return table.length; } // so ngan cua mang
    public double loadFactor() { return (double) size / table.length; }
    // Bien chuoi thanh chi so ngan trong [0, table.length)
    private int hash(String word) {
        int h = 0;
        for (int i = 0; i < word.length(); i++) {
            h = h * 31 + word.charAt(i);           // 31 la so le nguyen to, tron cac chu cai deu
        }
        return (h & 0x7fffffff) % table.length;    // & 0x7fffffff de chi so khong bi am khi h tran so
    }
    // Cat cap (tu, nghia) vao bang; tu da co thi ghi de nghia, khong them trung
    public void put(String word, String meaning) {
        int idx = hash(word);                      // xem tu thuoc ngan so may
        for (Node n = table[idx]; n != null; n = n.next) {
            if (n.word.equals(word)) {             // da co thi ghi de nghia
                n.meaning = meaning;
                return;                            // khong them node moi, size khong doi
            }
        }
        table[idx] = new Node(word, meaning, table[idx]);   // them len DAU chuoi
        size++;                                    // chi chay khi them tu moi
        if ((double) size / table.length > MAX_LOAD) rehash();  // bang day qua thi mo rong
    }
    // Tra nghia; khong co thi tra ve null
    public String get(String word) {
        int idx = hash(word);                      // tinh ngan chua tu nay
        for (Node n = table[idx]; n != null; n = n.next) {
            if (n.word.equals(word)) {             // nhieu tu co the nam cung ngan nen phai so tung node
                return n.meaning;
            }
        }
        return null;                               // duyet het chuoi ma khong thay
    }

    public boolean containsKey(String word) {
        return get(word) != null;
    }
    // Xoa 1 tu; tra ve true neu xoa duoc, false neu tu khong ton tai
    public boolean remove(String word) {
        int idx = hash(word);
        Node prev = null;                          // node dung truoc cur (ban dau la null)
        Node cur = table[idx];                     // node dang xet, bat dau tu dau chuoi
        while (cur != null) {
            if (cur.word.equals(word)) {
                if (prev == null) {
                    table[idx] = cur.next;         // xoa dau chuoi: ngan tro vao node ke tiep
                } else {
                    prev.next = cur.next;          // xoa giua/cuoi: node truoc noi qua node sau
                }
                size--;                            // xoa xong thi giam bo dem
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;                              // duyet het chuoi ma khong thay tu
    }
    // Mo rong bang gap doi va bam lai tung phan tu
    private void rehash() {
        Node[] old = table;
        table = new Node[old.length * 2];
        for (int i = 0; i < old.length; i++) {
            Node n = old[i];
            while (n != null) {
                Node next = n.next;                // luu truoc khi doi n.next
                int idx = hash(n.word);            // luc nay hash dung table.length moi
                n.next = table[idx];               // chen n len dau chuoi moi
                table[idx] = n;
                n = next;                          // di tiep trong chuoi cu
            }
        }
    }
    // Tat ca cac tu trong bang (cho SpellSuggester, Benchmark)
    public List<String> keys() {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < table.length; i++) {
            for (Node n = table[i]; n != null; n = n.next) {
                result.add(n.word);
            }
        }
        return result;
    }
    // Do dai chuoi dai nhat trong bang (so lieu cho bao cao)
    public int maxChainLength() {
        int max = 0;
        for (int i = 0; i < table.length; i++) {
            int len = 0;
            for (Node n = table[i]; n != null; n = n.next) len++;
            if (len > max) max = len;
        }
        return max;
    }
}
