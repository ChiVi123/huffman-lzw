# Hướng dẫn bàn giao viết báo cáo chuyên đề Huffman và LZW

> **Mục đích:** Tài liệu này bàn giao phần nghiên cứu, mã nguồn và kết quả thực nghiệm cho thành viên phụ trách viết báo cáo khoa học. Báo cáo phải phản ánh đúng trạng thái mã nguồn và dữ liệu trong repository; không mô tả chức năng chưa hoàn thành như đã triển khai.

## 1. Thông tin đề tài

**Tên chuyên đề:** Nghiên cứu, cài đặt và đánh giá thực nghiệm các thuật toán nén dữ liệu Huffman và LZW trên các loại dữ liệu khác nhau.

**Hướng:** CĐ1 – Cài đặt, demo trực quan giải thuật.

**Mục tiêu:** Trình bày cơ sở lý thuyết, cài đặt hai thuật toán nén không mất mát bằng Java, kiểm chứng khả năng khôi phục dữ liệu, xây dựng demo và so sánh kết quả trên nhiều nhóm dữ liệu.

Đối chiếu phiếu chấm chuyên đề:
- Nội dung khoa học: 3,5 điểm (đặt vấn đề/mục tiêu; lý thuyết, phương pháp, mã giả; độ phức tạp và tính đúng đắn).
- Cài đặt/kiểm chứng: 3,5 điểm (chương trình chạy đúng; demo trực quan; đối chiếu lý thuyết hoặc phương pháp khác).
- Ứng dụng và kết luận: 1,5 điểm.
- Hình thức báo cáo: 1,5 điểm (định dạng, cấu trúc, trích dẫn IEEE và chính tả).

## 2. Mốc mã nguồn và cách lấy dự án

Repository: https://github.com/ChiVi123/huffman-lzw

Branch chính: `main`

Commit nền bàn giao hiện tại: `22f1011` – `Add Swing GUI and benchmark datasets`.

Các commit trước đó có liên quan:
- `6e91034` – bổ sung mô hình truy vết Huffman và LZW.
- `7086772` – cập nhật README về triển khai và benchmark.

Lấy mã nguồn:
```bash
git clone https://github.com/ChiVi123/huffman-lzw.git
cd huffman-lzw
git checkout main
git pull origin main
```

Môi trường dự án đã sử dụng: JDK 21, cấu hình biên dịch Java 17, Maven 3.9.x, JUnit 5. Kiểm tra lại phiên bản thực tế khi chạy báo cáo:
```bash
java -version
mvn -version
mvn clean test
```

Lần kiểm tra gần nhất trước mốc bàn giao đã đạt `BUILD SUCCESS`. Thành viên viết báo cáo cần tự chạy lại trên môi trường của mình và ghi rõ cấu hình máy/JDK/Maven thực tế; không tự suy diễn cấu hình phần cứng.

## 3. Phạm vi kỹ thuật đã có

### 3.1. Huffman

- Mã hóa dựa trên tần suất xuất hiện của các giá trị byte.
- Xây dựng cây bằng hàng đợi ưu tiên `PriorityQueue`.
- Thứ tự ưu tiên có tính xác định: tần suất, sau đó `minSymbol` để phá hòa.
- Bảng chữ cái xử lý theo miền byte (256 giá trị).
- Trường hợp dữ liệu chỉ có một giá trị byte dùng mã `0`.
- Mô hình truy vết: `src/main/java/vn/edu/project/visualization/huffman/HuffmanTrace.java`.

### 3.2. LZW

- Triển khai LZW trên dữ liệu byte.
- Mã có độ rộng cố định 12 bit.
- Mã kết thúc EOI là 256; từ điển bắt đầu cấp mã mới từ 257; mã tối đa 4095.
- Khi từ điển đầy, bộ mã hóa đóng băng từ điển, không reset.
- Mô hình truy vết: `src/main/java/vn/edu/project/visualization/lzw/LzwTrace.java`.

**Yêu cầu khi viết lý thuyết:** mô tả đúng biến thể LZW đang cài đặt, đặc biệt độ rộng 12 bit và chính sách từ điển đầy. Không trình bày một biến thể LZW khác như thể đó là cấu hình của chương trình.

### 3.3. Định dạng tệp và dịch vụ

- Các lớp `BitReader`, `BitWriter`, `HlcFileCodec` xử lý bit và đóng gói dữ liệu.
- Định dạng HLC có header 32 byte, gồm magic/version, thuật toán, cờ, kích thước dữ liệu gốc, độ dài metadata, số bit payload và CRC32.
- `CompressionService` điều phối nén/giải nén tệp; giải nén nhận diện thuật toán từ header HLC.
- Cần phân biệt kích thước payload thuật toán với kích thước toàn bộ tệp HLC khi phân tích hiệu quả nén.

### 3.4. Giao diện và mức độ hoàn thiện

Các lớp giao diện:
- `ui/Main.java`: điểm vào ứng dụng Swing.
- `ui/MainFrame.java`: cửa sổ chính và các tab.
- `ui/CompressionPanel.java`: chọn tệp, chọn thuật toán, nén/giải nén và hiển thị thống kê.

Tab nén/giải nén đã được triển khai và đã kiểm tra round-trip với dữ liệu văn bản và nhị phân. Tab **Trực quan thuật toán** vẫn là placeholder; `HuffmanTrace` và `LzwTrace` hiện là mô hình dữ liệu truy vết, chưa được tích hợp thành màn hình trực quan hoàn chỉnh.

Vì chuyên đề chọn CĐ1, đây là phần còn thiếu quan trọng cần được nhóm phát triển tiếp. Báo cáo ở trạng thái hiện tại phải ghi rõ giới hạn này, hoặc chờ hoàn thiện rồi cập nhật ảnh chụp và mô tả demo thực tế. Không dùng ảnh giao diện minh họa giả làm ảnh chụp sản phẩm.

## 4. Bộ dữ liệu thực nghiệm

Thư mục: `data/benchmark/`

Có 5 nhóm dữ liệu, mỗi nhóm 3 kích thước, tổng cộng 15 tệp:
- `text`: văn bản.
- `repeated`: dữ liệu có mẫu lặp.
- `structured`: dữ liệu CSV có cấu trúc.
- `binary`: dữ liệu nhị phân có mẫu lặp.
- `random`: dữ liệu byte ngẫu nhiên.

Kích thước mỗi tệp: 10,240 bytes; 102,400 bytes; 1,048,576 bytes (tương ứng 10 KiB, 100 KiB, 1 MiB). Dùng đúng đơn vị byte khi trình bày bảng; nếu ghi KB/MB cần nêu quy ước.

Script tạo dữ liệu: `scripts/generate_benchmark_data.py`. Các tệp dữ liệu đã được commit trong repository. Có thể tái tạo bằng:
```bash
python scripts/generate_benchmark_data.py
```

Lưu ý: dữ liệu structured được đệm để đạt chính xác kích thước byte yêu cầu; khoảng trắng cuối một số dòng có thể là phần đệm do generator tạo ra. Không tự ý xóa/chuẩn hóa chúng trước khi chạy benchmark.

Ngoài ra, `data/gui-test/` có hai tệp đầu vào kiểm tra giao diện: `input.txt` và `binary.bin`. Đây là dữ liệu kiểm thử, không thay thế 15 bộ dữ liệu benchmark.

## 5. Quy trình thực nghiệm và tệp kết quả

Các thành phần liên quan:
- `src/main/java/vn/edu/project/benchmark/BenchmarkRunner.java`
- `scripts/analyze_benchmark.py`
- `scripts/plot_benchmark.py`
- `results/benchmark-results.csv`
- `results/summary-by-group.csv`
- `results/summary-by-size.csv`
- `results/summary-overall.csv`
- `results/benchmark-analysis.md`
- `results/figures/`

Theo README, benchmark chạy hai thuật toán trên 15 tệp, dự kiến 30 bản ghi. Quy trình tổng quát:
1. Chạy benchmark với các lượt warm-up và lượt đo.
2. Xác minh dữ liệu giải nén khớp dữ liệu gốc.
3. Phân tích CSV để tạo các bảng tổng hợp.
4. Sinh biểu đồ từ kết quả.

Đọc hướng dẫn CLI chính xác trong README và mã nguồn trước khi chạy. Ví dụ theo README:
```bash
mvn clean package
java -cp target/classes \
  vn.edu.project.benchmark.BenchmarkRunner \
  data/benchmark results/benchmark-results.csv 2 5
python scripts/analyze_benchmark.py
python scripts/plot_benchmark.py
```

README hiện mô tả benchmark đo thời gian xử lý trong bộ nhớ, không bao gồm thời gian đọc/ghi tệp đầu vào/đầu ra. Khi viết phương pháp thực nghiệm, phải xác nhận lại điều này trong implementation trước khi khẳng định.

**Không tự chép số liệu cũ từ README vào báo cáo mà chưa kiểm tra CSV hiện hành.** Hãy kiểm tra:
- Số dòng và số bản ghi hợp lệ.
- Tất cả trạng thái xác minh có thành công không.
- Đơn vị của các cột thời gian.
- Công thức và quy ước compression ratio trong mã phân tích.
- Kết quả tổng hợp có được tạo từ đúng CSV benchmark hiện tại không.

Nếu chạy lại benchmark, lưu lại cấu hình môi trường, số lượt warm-up/đo và commit hoặc phiên bản mã nguồn dùng để chạy. Không trộn kết quả từ các lần chạy hoặc cấu hình khác nhau mà không ghi chú.

## 6. Chỉ số và công thức cần trình bày

Dùng ký hiệu rõ ràng:
- (S_o): kích thước dữ liệu gốc (byte).
- (S_c): kích thước tệp nén thực tế (byte), cần xác định rõ có tính header/metadata HLC hay không.
- (T_c): thời gian nén.
- (T_d): thời gian giải nén.

Nếu dùng kích thước toàn bộ tệp nén:
```text
Compression ratio (%) = Sc / So × 100
Space saving (%)      = (1 - Sc / So) × 100
```

Nêu rõ quy ước của dự án trong phần phương pháp. Không so sánh kích thước payload của một thuật toán với kích thước toàn bộ container của thuật toán còn lại.

Cần phân tích:
- Tỷ lệ nén và dung lượng tiết kiệm theo từng nhóm, kích thước.
- Thời gian nén và giải nén.
- Tính đúng đắn qua đối chiếu dữ liệu gốc/khôi phục (có thể trình bày SHA-256 và trạng thái verified nếu CSV có).
- Ảnh hưởng của dữ liệu lặp, dữ liệu có cấu trúc và dữ liệu ngẫu nhiên.
- Chi phí metadata/header và trường hợp tệp sau nén lớn hơn dữ liệu gốc.

Không khẳng định một thuật toán luôn tốt hơn. Kết luận phải gắn với bộ dữ liệu và môi trường đã đo.

## 7. Đề cương báo cáo đề xuất

Có thể tổ chức báo cáo theo 6 chương:

### Chương 1. Giới thiệu
- Bối cảnh và lý do chọn bài toán nén dữ liệu.
- Phát biểu vấn đề.
- Mục tiêu, câu hỏi nghiên cứu.
- Phạm vi, đối tượng và phương pháp thực hiện.
- Đóng góp/sản phẩm của chuyên đề.

### Chương 2. Cơ sở lý thuyết
- Khái niệm nén không mất mát và các chỉ số đánh giá.
- Nguyên lý Huffman: tần suất, hàng đợi ưu tiên, cây mã, ví dụ minh họa.
- Nguyên lý LZW: từ điển, mã khởi tạo, quá trình phát hiện chuỗi, ví dụ minh họa.
- Mã giả cho encoder và decoder của từng thuật toán.
- Nêu chính xác biến thể và tham số tương ứng implementation.

### Chương 3. Phân tích thuật toán
- Phân tích độ phức tạp thời gian và không gian.
- Nêu rõ ký hiệu đầu vào và giả định của phân tích.
- Phân tích tính đúng đắn: bất biến/vòng lặp hoặc lập luận phù hợp cho từng thuật toán.
- Xử lý trường hợp biên: dữ liệu rỗng, một ký hiệu, byte bất kỳ, từ điển LZW đầy, lỗi/truncated input nếu được kiểm thử.
- Đối chiếu lý thuyết với hành vi triển khai; không khẳng định đã kiểm thử trường hợp chưa có test.

### Chương 4. Thiết kế và cài đặt
- Kiến trúc package/lớp.
- Luồng nén, giải nén và định dạng HLC.
- Cấu trúc dữ liệu sử dụng.
- Thiết kế giao diện Swing và các thao tác đã triển khai.
- Trình bày trace model và trạng thái tích hợp trực quan.
- Ảnh chụp màn hình thật, có chú thích.

### Chương 5. Thực nghiệm và đánh giá
- Môi trường phần cứng/phần mềm.
- Thiết kế bộ dữ liệu và lý do chọn 5 nhóm × 3 kích thước.
- Quy trình, warm-up, số lần đo, cách tổng hợp.
- Bảng kết quả, biểu đồ.
- Phân tích theo nhóm và kích thước; giải thích trường hợp nén kém.
- Kiểm chứng tính toàn vẹn.
- Hạn chế và nguy cơ ảnh hưởng độ tin cậy của phép đo.

### Chương 6. Kết luận và hướng phát triển
- Trả lời câu hỏi nghiên cứu bằng số liệu.
- Tóm tắt kết quả cài đặt và kiểm chứng.
- Hạn chế hiện tại, đặc biệt phần trực quan nếu chưa hoàn thiện.
- Hướng phát triển khả thi.

## 8. Kế hoạch công việc cho thành viên viết báo cáo

1. **Đọc mã nguồn và chạy lại dự án:** xác nhận package, cấu hình, test và giao diện; lập bảng đối chiếu nội dung báo cáo với file/lớp thực tế.
2. **Viết Chương 1–3:** ưu tiên nguồn học thuật/giáo trình đáng tin cậy; tự diễn đạt, trích dẫn IEEE; kiểm tra mọi mã giả và phân tích với implementation.
3. **Chạy và xác nhận benchmark:** kiểm tra dữ liệu đầu vào, CSV, script tổng hợp và biểu đồ; lưu cấu hình môi trường.
4. **Viết Chương 4–5:** dùng sơ đồ tự xây dựng từ kiến trúc thực tế, ảnh chụp thật, bảng và biểu đồ tái tạo được.
5. **Viết Chương 6:** kết luận có giới hạn, không suy rộng quá dữ liệu.
6. **Rà soát hình thức:** theo phiếu chấm và yêu cầu giảng viên: A4, lề, Times New Roman 13, giãn dòng, trang bìa, mục lục, đánh số trang, chú thích hình/bảng, trích dẫn IEEE và chính tả. Xác nhận mẫu định dạng cụ thể với giảng viên nếu có.
7. **Bàn giao:** nộp file báo cáo có thể chỉnh sửa, PDF, danh mục tài liệu tham khảo, hình/bảng gốc và hướng dẫn tái tạo kết quả.

## 9. Quy tắc học thuật và kiểm soát chất lượng

- Không sao chép nguyên văn nội dung trên Internet; trích dẫn mọi định nghĩa, thuật toán, hình ảnh và kết quả lấy từ nguồn khác.
- Ưu tiên bài báo, sách chuyên khảo, tài liệu gốc của thuật toán và tài liệu kỹ thuật chính thức.
- Tài liệu tham khảo đánh số theo thứ tự xuất hiện và định dạng IEEE.
- Mọi bảng/biểu đồ phải có tên, đơn vị, nguồn hoặc mô tả cách tạo.
- Mọi số liệu trong phần nhận xét phải truy ngược được về CSV hoặc quy trình đo.
- Phân biệt rõ: kết quả đo được; thông tin từ tài liệu tham khảo; nhận định/giải thích của nhóm.
- Không tạo số liệu, ảnh chụp, cấu hình máy hoặc kết quả kiểm thử không có thật.
- Nếu thay đổi mã nguồn hoặc tham số benchmark, ghi lại commit và chạy lại các thí nghiệm bị ảnh hưởng.

## 10. Danh sách kiểm tra trước khi nộp

- [ ] Tên đề tài và hướng CĐ1 thống nhất.
- [ ] Mục tiêu, phạm vi và câu hỏi nghiên cứu rõ ràng.
- [ ] Lý thuyết, mã giả đúng với biến thể đã cài đặt.
- [ ] Phân tích độ phức tạp và tính đúng đắn có lập luận.
- [ ] Mô tả kiến trúc và định dạng HLC chính xác.
- [ ] Nêu trung thực trạng thái GUI và trực quan hóa.
- [ ] Bộ dữ liệu, kích thước và cách tạo được mô tả rõ.
- [ ] Số liệu benchmark được xác nhận từ CSV hiện hành.
- [ ] Biểu đồ có đơn vị, chú giải và nguồn.
- [ ] Có kiểm chứng giải nén khôi phục đúng dữ liệu.
- [ ] Kết luận không vượt quá phạm vi thực nghiệm.
- [ ] Hạn chế và hướng phát triển được nêu.
- [ ] Định dạng báo cáo và trích dẫn IEEE đã rà soát.
- [ ] Đã kiểm tra đạo văn, lỗi chính tả và tính nhất quán thuật ngữ.

---

**Ghi chú bàn giao:** Tài liệu này là hướng dẫn triển khai báo cáo dựa trên trạng thái repository tại commit `22f1011`. Nếu nhóm tiếp tục phát triển GUI, trực quan hóa hoặc thay đổi benchmark, cần cập nhật lại mô tả trạng thái, ảnh chụp, số liệu và commit tham chiếu trước khi chốt báo cáo.
