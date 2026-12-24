
import java.io.IOException;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    // Đường dẫn mặc định theo quy ước của nhóm (có thể truyền qua args[0] khi chạy)
    private static final String DEFAULT_FILE_PATH = "data/DICTIONARY.txt";

    public static void main(String[] args) {
        String filePath;
        if (args != null && args.length > 0 && !args[0].trim().isEmpty()) {
            filePath = args[0].trim();      // Có truyền file khi chạy -> dùng file đó
        } else {
            filePath = DEFAULT_FILE_PATH;   // Không truyền -> dùng "data/DICTIONARY.txt"
        }

        DictionaryService dictionary = new DictionaryService();

        try {
            int count = dictionary.load(filePath);
            System.out.println("Đã tải thành công " + count + " từ từ: " + filePath);
        } catch (IOException e) {
            System.out.println("Không thể đọc file: " + filePath);
            System.out.println("Vui lòng kiểm tra lại đường dẫn file từ vựng!");
            return;
        }

        int choice;
        do {
            showMenu();
            choice = readInt();

            switch (choice) {
                case 1:
                    searchWord(dictionary);
                    break;
                case 2:
                    suggestWord(dictionary);
                    break;
                case 3:
                    addWord(dictionary);
                    break;
                case 4:
                    updateWord(dictionary);
                    break;
                case 5:
                    deleteWord(dictionary);
                    break;
                case 6:
                    showHistory(dictionary);
                    break;
                case 7:
                    showStatistics(dictionary);
                    break;
                case 0:
                    System.out.println("Cảm ơn bạn đã sử dụng từ điển!");
                    break;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        } while (choice != 0);

        sc.close();
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        return sc.hasNextLine() ? sc.nextLine().trim() : "";
    }

    private static void showMenu() {
        System.out.println("\n======================================");
        System.out.println("          TỪ ĐIỂN ANH - VIỆT");
        System.out.println("======================================");
        System.out.println("1. Tra cứu từ");
        System.out.println("2. Gợi ý từ");
        System.out.println("3. Thêm từ mới");
        System.out.println("4. Cập nhật nghĩa");
        System.out.println("5. Xóa từ");
        System.out.println("6. Lịch sử tìm kiếm");
        System.out.println("7. Trạng thái từ điển");
        System.out.println("0. Thoát");
        System.out.println("======================================");
        System.out.print("Nhập lựa chọn: ");
    }

    private static int readInt() {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Chức năng 1: Tra cứu nghĩa của một từ tiếng Anh
    private static void searchWord(DictionaryService dictionary) {
        String word = ask("Nhập từ tiếng Anh cần tra: ");
        if (!DictionaryService.isValidWord(word)) {
            System.out.println("Từ chỉ gồm các chữ cái a-z!");
            return;
        }

        String meaning = dictionary.lookup(word);
        if (meaning != null) {
            System.out.println("Nghĩa tiếng Việt: " + meaning);
        } else {
            System.out.println("Không tìm thấy từ trong từ điển!");
            printSuggestions(dictionary, word);
        }
    }

    // Chức năng 2: Gợi ý những từ có cùng tiền tố
    private static void suggestWord(DictionaryService dictionary) {
        String prefix = ask("Nhập tiền tố cần gợi ý: ");
        printSuggestions(dictionary, prefix);
    }

    private static void printSuggestions(DictionaryService dictionary, String prefix) {
        String[] suggestions = dictionary.suggest(prefix);
        if (suggestions.length == 0) {
            System.out.println("Không có từ nào phù hợp!");
        } else {
            System.out.println("Các từ được gợi ý:");
            for (String word : suggestions) {
                System.out.println("- " + word);
            }
        }
    }

    // Chức năng 3: Thêm từ mới (phân biệt rõ 3 lý do trả về false)
    private static void addWord(DictionaryService dictionary) {
        String word = ask("Nhập từ tiếng Anh: ");
        String meaning = ask("Nhập nghĩa tiếng Việt: ");

        if (!DictionaryService.isValidWord(word)) {
            System.out.println("Từ chỉ gồm các chữ cái a-z!");
            return;
        }
        if (meaning.isEmpty()) {
            System.out.println("Nghĩa không được để trống!");
            return;
        }
        if (dictionary.contains(word)) {
            System.out.println("Nghĩa hiện tại: " + dictionary.getMeaning(word));
            String choice = ask("Từ đã tồn tại, bạn có muốn ghi đè không? (y/n): ");
            if (choice.equalsIgnoreCase("y")) {
                if (dictionary.overwriteMeaning(word, meaning)) {
                    System.out.println("Ghi đè nghĩa thành công!");
                } else {
                    System.out.println("Ghi đè thất bại!");
                }
            } else {
                System.out.println("Đã hủy thao tác ghi đè!");
            }
            return;
        }

        if (dictionary.addWord(word, meaning)) {
            System.out.println("Thêm từ thành công!");
        } else {
            System.out.println("Thêm từ thất bại!");
        }
    }

    // Chức năng 4: Cập nhật nghĩa của một từ đã tồn tại
    private static void updateWord(DictionaryService dictionary) {
        String word = ask("Nhập từ tiếng Anh cần cập nhật: ");
        if (!dictionary.contains(word)) {
            System.out.println("Từ không tồn tại trong từ điển!");
            return;
        }

        System.out.println("Nghĩa hiện tại: " + dictionary.getMeaning(word));
        String meaning = ask("Nhập nghĩa mới: ");
        if (meaning.isEmpty()) {
            System.out.println("Nghĩa không được để trống!");
            return;
        }

        if (dictionary.overwriteMeaning(word, meaning)) {
            System.out.println("Cập nhật nghĩa thành công!");
        } else {
            System.out.println("Cập nhật nghĩa thất bại!");
        }
    }

    // Chức năng 5: Xóa một từ khỏi từ điển
    private static void deleteWord(DictionaryService dictionary) {
        String word = ask("Nhập từ tiếng Anh cần xóa: ");
        if (!dictionary.contains(word)) {
            System.out.println("Từ không tồn tại trong từ điển!");
            return;
        }

        if (dictionary.removeWord(word)) {
            System.out.println("Xóa từ thành công!");
        } else {
            System.out.println("Xóa từ thất bại!");
        }
    }

    // Chức năng 6: Hiển thị lịch sử tra cứu gần đây
    private static void showHistory(DictionaryService dictionary) {
        String[] history = dictionary.getHistory();
        if (history.length == 0) {
            System.out.println("Lịch sử tìm kiếm trống!");
            return;
        }

        System.out.println("Lịch sử tìm kiếm:");
        for (int i = 0; i < history.length; i++) {
            System.out.println((i + 1) + ". " + history[i]);
        }
    }

    // Chức năng 7: Hiển thị trạng thái của từ điển
    private static void showStatistics(DictionaryService dictionary) {
        System.out.println("Tổng số từ trong từ điển: " + dictionary.size());
        if (dictionary.isConsistent()) {
            System.out.println("HashTable và Trie đồng bộ!");
        } else {
            System.out.println("HashTable và Trie không đồng bộ!");
        }
    }
}
