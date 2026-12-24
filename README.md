# Từ điển Anh – Việt (Java, console)

## Thông tin đồ án

- **Tên đề tài:** Đề tài 2. Từ điển Anh – Việt có gợi ý từ (Java, console)
- **Tên nhóm:** Nhóm 5
- **Tên lớp:** Lớp 01 (DASA230179)

### Danh sách thành viên

| STT | MSSV | Họ và tên |
| :-: | :--- | :--- |
| 1 | 25162090 | Nguyễn Thị Yến Như |
| 2 | 25162121 | Trần Anh Thư |
| 3 | 25162120 | Đoàn Minh Thư |
| 4 | 25162131 | Trần Thị Cẩm Tú |

---

## Yêu cầu

JDK đã cài đặt, gõ được lệnh `javac` và `java` (đã chạy thử với JDK 21 và JDK 26).

## Cấu trúc thư mục

```text
PrjDictionary/
├── data/
│   └── DICTIONARY.txt
├── report/
│   ├── Bao_cao_do_an.docx
│   └── Thuyet_trinh_do_an.pptx
├── src/
│   ├── Main.java
│   ├── DictionaryService.java
│   ├── DictionaryLoader.java
│   ├── MyHashTable.java
│   ├── Trie.java
│   ├── HistoryQueue.java
│   └── DictionaryBenchmark.java
└── README.md
```

## Biên dịch

Mở terminal tại thư mục gốc `PrjDictionary/`:

```bash
javac -encoding UTF-8 -d out src/*.java
```

## Chạy

```bash
java -cp out Main                        # dùng data/DICTIONARY.txt
java -cp out Main duong/dan/file.txt     # dùng file dữ liệu khác
java -cp out DictionaryBenchmark         # đo tốc độ tra cứu (luôn dùng data/DICTIONARY.txt)
```

Nếu tiếng Việt hiển thị lỗi trên Windows:

```bat
chcp 65001
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out Main
```

## Dữ liệu

File văn bản mã hóa UTF-8, mỗi dòng một mục:

```text
<từ tiếng Anh> <nghĩa tiếng Việt>
```

Quy định khi nhập dữ liệu:

- Từ tiếng Anh là một từ liền, chỉ gồm chữ cái a–z (không số, không dấu `-` hay `'`).
- Từ và nghĩa cách nhau bằng dấu cách, không dùng tab.
- Mỗi dòng phải có đủ từ và nghĩa.
- Nếu một từ xuất hiện nhiều lần, nghĩa ở dòng sau cùng được dùng.

### Dữ liệu mẫu

```text
apple quả táo
apply áp dụng
app ứng dụng
book quyển sách
car xe hơi
card tấm thẻ
cat con mèo
```