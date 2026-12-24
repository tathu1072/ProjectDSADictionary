import java.io.IOException;
import java.util.*;
//JVM là máy ảo Java dùng để chạy chương trình và quản lý bộ nhớ; nó có tự tối ưu code và tự dọn rác.
//so sánh thời gian trong 2 kịch bản: tra cứu thành công, tra cứu không thành công
public class DictionaryBenchmark {
    //chạy nháp 3 lần trước khi chạy thật để JVM kích hoạt trình biên dịch
    private static final int WARMUP =3;
    private static final int REAL_TURNS =5; //đo thật 5 lần sau đó lấy trung bình
    /*
    mỗi lần tra cứu chỉ mất vài chục nano giây, tức là rất nhanh, nhanh
    đến mức đồng hồ khó đo chính xác nếu chỉ đo 1 lần. Duyệt qua cả từ
    điển chục nghìn từ   vẫn ra số nhỏ nên rất dễ bị sai số
    => để giải quyết thì ta ép chương trình tra đi tra lại toàn bộ dsach
    từ trong 50 lần (50 là số tự chọn) để nhân tgian lên, độ chính xác
    cao hơn
     */
    private static final int ROUNDS=50;

    public static void main(String[] args) throws IOException {
        //đọc file để chuẩn bị data cho việc nạp
        DictionaryLoader data=new DictionaryLoader();
        int totalVocab =data.load("data/DICTIONARY.txt");
        if(totalVocab ==0){
            System.out.println("File không có dữ liệu để đọc");
            return;
        }

        //các biến lưu tổng thời gian đo thật cho 2 kịch bản: hit, miss
        long hitMineTotal=0, hitHashTotal=0, hitTreeTotal=0;
        long missMineTotal=0, missHashTotal=0, missTreeTotal=0;
        //biến đếm "đã tìm thấy" cho từng cấu trúc khi thực hiện tra cứu
        long foundMine=0, foundHash=0, foundTree=0;

        //chuẩn bị mảng word và meaning để nạp
        String[] insertWords=new String[totalVocab];
        String[] insertMeanings=new String[totalVocab];
        for(int i=0;i<totalVocab;i++){
            insertWords[i]= data.getWord(i);
            insertMeanings[i]=data.getMeaning(i);
        }

        //nạp cùng 1 dữ liệu vào cả 3 cấu trúc (làm 1 lần, không tính giờ)
        MyHashTable mine=new MyHashTable();
        HashMap<String,String> hash=new HashMap<>();
        TreeMap<String,String> tree=new TreeMap<>();
        for(int i=0;i<totalVocab;i++){
            mine.put(insertWords[i],insertMeanings[i]);
            hash.put(insertWords[i],insertMeanings[i]);
            tree.put(insertWords[i],insertMeanings[i]);
        }

        //tạo mảng xáo trộn ngẫu nhiên để tránh lợi thế trong trường hợp các từ vựng đã được sxep
        String[] hitKeys= Arrays.copyOf(insertWords,totalVocab);
        Collections.shuffle(Arrays.asList(hitKeys),new Random(30)); //30 là seed, thích chọn số nào thì chọn

        String[] missKeys=new String[totalVocab];
        for(int i=0;i<totalVocab;i++){
            //tạo mảng các từ khóa không tồn tại để đo kịch bản tra không thấy
            missKeys[i]=hitKeys[i]+"abcxyz"; //muốn thêm kí tự gì cũng được
        }

        /*
        bắt đầu quá trình đo để so sánh:
        - đầu tiên cho khởi động (nháp) 3 lần rồi mới lấy số liệu thật
        - cờ isMeasure để xác định lúc nào mới là lần đo thật
        - khi bắt đầu lượt đo thật đầu tiên thì reset lại các biến found
         */
        int totalTurns= WARMUP + REAL_TURNS;
        for(int turn=0;turn<totalTurns;turn++){
            boolean isMeasure=(turn>= WARMUP);
            if(turn== WARMUP){
                foundMine=0;
                foundHash=0;
                foundTree=0;
            }
            System.gc(); //Garbage Collector (bộ dọn rác bộ nhớ tự động của Java)-dọn rác trước mỗi lượt chạy(System.gc() chỉ là "đề nghị" chứ JVM có quyền quyết định có dọn hay không)

            //==========ĐO THỜI GIAN TRA CỨU TỪ CÓ TỒN TẠI
            //đo của MyHashTable
            long start=System.nanoTime();
            for(int i=0;i<ROUNDS;i++){
                for(int j=0;j<totalVocab;j++){
                    if(mine.get(hitKeys[j])!=null) foundMine++;
                }
            }
            long tHitMine=System.nanoTime()-start;
            //đo của HashMap
            start=System.nanoTime();
            for(int i=0;i<ROUNDS;i++){
                for(int j=0;j<totalVocab;j++){
                    if(hash.get(hitKeys[j])!=null) foundHash++;
                }
            }
            long tHitHash=System.nanoTime()-start;
            //đo của TreeMap
            start=System.nanoTime();
            for(int i=0;i<ROUNDS;i++){
                for(int j=0;j<totalVocab;j++){
                    if(tree.get(hitKeys[j])!=null) foundTree++;
                }
            }
            long tHitTree=System.nanoTime()-start;

            //nếu đây là đo thật thì cộng dồn tgian đo
            if(isMeasure){
                hitMineTotal+=tHitMine;
                hitHashTotal+=tHitHash;
                hitTreeTotal+=tHitTree;
            }

            //==========ĐO THỜI GIAN TRA CỨU TỪ KHÔNG TỒN TẠI
            //đo của MyHashTable
            start=System.nanoTime();
            for(int i=0;i<ROUNDS;i++){
                for(int j=0;j<totalVocab;j++){
                    if(mine.get(missKeys[j])!=null) foundMine++;
                }
            }
            long tMissMine =System.nanoTime()-start;
            //đo của HashMap
            start=System.nanoTime();
            for(int i=0;i<ROUNDS;i++){
                for(int j=0;j<totalVocab;j++){
                    if(hash.get(missKeys[j])!=null) foundHash++;
                }
            }
            long tMissHash =System.nanoTime()-start;
            //đo của TreeMap
            start=System.nanoTime();
            for(int i=0;i<ROUNDS;i++){
                for(int j=0;j<totalVocab;j++){
                    if(tree.get(missKeys[j])!=null) foundTree++;
                }
            }
            long tMissTree=System.nanoTime()-start;

            //nếu đây là đo thật thì cộng dồn tgian đo
            if(isMeasure){
                missMineTotal+= tMissMine;
                missHashTotal+= tMissHash;
                missTreeTotal+=tMissTree;
            }
        }
        /*
        sau 5 lần đo thật (mỗi lần đo đi đo lại 50 vòng) thì giờ
        ta tính tgian trung bình mỗi lần đo và đổi sang mili giây
         */
        double div=REAL_TURNS*1_000_000.0;
        //số truy vấn mỗi cấu trúc
        long totalQueriesPerStruct=(long)ROUNDS*totalVocab;
        System.out.println("=====================================================");
        System.out.println("THÔNG SỐ SO SÁNH");
        System.out.println("- Số lượng từ vựng: "+totalVocab);
        System.out.println("- Số lần tra mỗi kịch bản (2 kịch bản): "+totalQueriesPerStruct+" lần trên mỗi lượt đo thật");
        System.out.println("- Số lượt đo nháp: "+WARMUP);
        System.out.println("- Số lượt đo thật: "+REAL_TURNS);
        System.out.println("======================================================");
        System.out.println("TỐC ĐỘ TRA CỨU TRÚNG (GET HIT "+totalQueriesPerStruct+" LẦN)");
        System.out.printf("- MyHashTable: %8.3f ms%n",hitMineTotal/div);
        System.out.printf("- HashMap: %8.3f ms%n",hitHashTotal/div);
        System.out.printf("- TreeMap: %8.3f ms%n",hitTreeTotal/div);
        System.out.println("======================================================");
        System.out.println("TỐC ĐỘ TRA CỨU TRƯỢT (GET MISS "+totalQueriesPerStruct+" LẦN)");
        System.out.printf("- MyHashTable: %8.3f ms%n",missMineTotal/div);
        System.out.printf("- HashMap: %8.3f ms%n",missHashTotal/div);
        System.out.printf("- TreeMap: %8.3f ms%n",missTreeTotal/div);
        System.out.println("======================================================");
        //số lần tìm thấy, cộng dồn qua các lượt đo thật (tra trượt không làm tăng biến đếm)
        System.out.println("SỐ LẦN TÌM THẤY (mong đợi: "+(REAL_TURNS*totalQueriesPerStruct)+")");
        System.out.println("- MyHashTable: "+foundMine);
        System.out.println("- HashMap: "+foundHash);
        System.out.println("- TreeMap: "+foundTree);
        System.out.println("======================================================");
    }
}