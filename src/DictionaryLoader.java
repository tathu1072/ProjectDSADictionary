import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Locale;

//Lop dua du lieu vao Hashtable va trie
public class DictionaryLoader {
    public static void read(String path, MyHashTable table, Trie trie) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(path), StandardCharsets.UTF_8)) {//UTF-8 ho tro tieng Viet
            String line = reader.readLine();
            //\uFEFF la 1 ki tu an dau file, neu khong bo no thi tu dau tien se bi dinh ki tu nay
            if (line != null && line.startsWith("\uFEFF")) { //BOM chi xuat hien o dau file nen phai kiem tra
                line = line.substring(1);
            }
            while (line != null) {
                //chuan hoa
                line = line.trim();
                int space = line.indexOf(' ');//ngay tai vi tri khoang trang cach tu tieng anh, tach ra de chia tieng Viet, tieng Anh
                if (space > 0) {
                    String word = line.substring(0, space).toLowerCase(Locale.ROOT);
                    String meaning = line.substring(space + 1).trim();
                    //them vao hashtable lan trie
                    table.put(word, meaning);
                    trie.insert(word);
                }
                line = reader.readLine();//doc dong tiep theo cho den khi nao het (=null-dieu kien vong while )thi dung
            }
        }

    }
}
