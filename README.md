# Huffman & LZW – Compression Lab

## 1. Giới thiệu

Dự án nghiên cứu, cài đặt và đánh giá thực nghiệm hai thuật toán nén dữ liệu không mất mát (**lossless compression**):

- **Huffman Coding:** mã hóa các ký hiệu dựa trên tần suất xuất hiện, gán mã ngắn hơn cho ký hiệu xuất hiện thường xuyên.
- **Lempel–Ziv–Welch (LZW):** xây dựng từ điển các chuỗi con trong quá trình xử lý dữ liệu và thay thế chuỗi bằng mã từ điển.

Mục tiêu của dự án là:
- Tìm hiểu nguyên lý và cách cài đặt hai thuật toán.
- Xây dựng chương trình nén và giải nén dữ liệu.
- Kiểm tra tính chính xác của dữ liệu sau giải nén.
- Đánh giá hiệu quả nén và thời gian xử lý trên nhiều loại dữ liệu.
- So sánh kết quả thực nghiệm giữa Huffman và LZW.

## 2. Công nghệ sử dụng

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Java |
| Java runtime phát triển | JDK 21 |
| Phiên bản biên dịch mục tiêu | Java 17 |
| Quản lý và xây dựng dự án | Maven |
| Kiểm thử | JUnit 5 |
| Phân tích dữ liệu | Python 3 |
| Trực quan hóa | Matplotlib, NumPy |
| Môi trường phát triển | Visual Studio Code, Docker, Dev Containers |

## 3. Cấu trúc dự án

```text
huffman-lzw/
├── src/
│   ├── main/
│   │   └── java/vn/edu/project/
│   │       ├── algorithm/
│   │       │   ├── CompressionAlgorithm.java
│   │       │   ├── HuffmanEncoder.java
│   │       │   ├── HuffmanDecoder.java
│   │       │   ├── HuffmanEncodedData.java
│   │       │   ├── LzwEncoder.java
│   │       │   ├── LzwDecoder.java
│   │       │   └── LzwEncodedData.java
│   │       ├── benchmark/
│   │       │   └── BenchmarkRunner.java
│   │       ├── codec/
│   │       │   ├── BitReader.java
│   │       │   ├── BitWriter.java
│   │       │   └── HlcFileCodec.java
│   │       ├── model/
│   │       │   └── AlgorithmType.java
│   │       ├── service/
│   │       │   └── CompressionService.java
│   │       └── ui/
│   │           └── Main.java
│   └── test/
├── scripts/
│   ├── generate_benchmark_data.py
│   ├── analyze_benchmark.py
│   └── plot_benchmark.py
├── data/
│   └── benchmark/
├── results/
│   ├── benchmark-results.csv
│   ├── benchmark-analysis.md
│   ├── summary-by-group.csv
│   ├── summary-by-size.csv
│   ├── summary-overall.csv
│   └── figures/
├── pom.xml
└── README.md
```

### Vai trò các thành phần

- `algorithm/`: hợp đồng thuật toán và các lớp mã hóa, giải mã Huffman và LZW.
- `codec/`: xử lý bit và đóng gói/giải mã dữ liệu theo định dạng HLC.
- `service/`: điều phối các thao tác nén và giải nén.
- `model/`: các kiểu dữ liệu và cấu hình dùng chung.
- `benchmark/`: thực hiện đo đạc hiệu năng hai thuật toán.
- `ui/`: điểm vào ứng dụng Swing.
- `scripts/`: tạo dữ liệu thực nghiệm, tổng hợp kết quả và vẽ biểu đồ.
- `results/`: dữ liệu benchmark, bảng tổng hợp, báo cáo và biểu đồ.

## 4. Yêu cầu môi trường

- JDK 21 hoặc tương thích với cấu hình biên dịch Java 17.
- Maven 3.9.x.
- Python 3.
- Matplotlib và NumPy nếu cần tạo biểu đồ.
- Docker và VS Code Dev Containers nếu sử dụng môi trường phát triển container.

Cài đặt thư viện Python phục vụ trực quan hóa:

```bash
python -m pip install matplotlib numpy
```

## 5. Mở dự án và kiểm tra môi trường

Nếu sử dụng Docker Dev Containers:

1. Cài đặt và khởi động Docker.
2. Cài extension Dev Containers trong VS Code.
3. Mở thư mục dự án bằng VS Code.
4. Chọn `Dev Containers: Reopen in Container`.
5. Chờ container được khởi tạo.

Kiểm tra môi trường:

```bash
java -version
javac -version
mvn -version
python --version
```

## 6. Biên dịch và kiểm thử

Chạy kiểm thử:

```bash
mvn test
```

Xây dựng dự án:

```bash
mvn clean package
```

Các lệnh trên dùng Maven để biên dịch mã nguồn và thực hiện các kiểm thử được cấu hình trong dự án.

## 7. Tạo dữ liệu thực nghiệm

Dự án sử dụng bộ dữ liệu gồm 15 tệp, chia thành 5 nhóm:

| Nhóm dữ liệu | Đặc điểm |
|---|---|
| `text` | Dữ liệu văn bản |
| `repeated` | Dữ liệu có mẫu lặp lại |
| `structured` | Dữ liệu có cấu trúc CSV |
| `binary` | Dữ liệu nhị phân có mẫu lặp |
| `random` | Dữ liệu ngẫu nhiên |

Mỗi nhóm có 3 kích thước:

- 10 KB
- 100 KB
- 1 MB

Tổng cộng: **15 tệp dữ liệu**.

Tạo bộ dữ liệu:

```bash
python scripts/generate_benchmark_data.py
```

Hoặc chỉ định thư mục đầu ra:

```bash
python scripts/generate_benchmark_data.py --output-dir data/benchmark
```

Các tệp dữ liệu được tạo với kích thước xác định và có thể tái tạo bằng script.

## 8. Chạy benchmark

`BenchmarkRunner` thực hiện đo đạc hai thuật toán Huffman và LZW trên các tệp trong thư mục đầu vào.

Cú pháp:

```bash
java -cp target/classes \
  vn.edu.project.benchmark.BenchmarkRunner \
  <input-directory> \
  <output.csv> \
  [warmup-rounds] \
  [measure-rounds]
```

Trong đó:

- `input-directory`: thư mục chứa dữ liệu đầu vào.
- `output.csv`: đường dẫn tệp CSV kết quả.
- `warmup-rounds`: số lượt chạy làm nóng, mặc định là 2.
- `measure-rounds`: số lượt đo, mặc định là 5 và phải lớn hơn hoặc bằng 1.

Ví dụ:

```bash
java -cp target/classes \
  vn.edu.project.benchmark.BenchmarkRunner \
  data/benchmark \
  results/benchmark-results.csv \
  2 5
```

Benchmark ghi nhận:

- Kích thước dữ liệu ban đầu.
- Kích thước tệp HLC sau nén.
- Compression ratio.
- Tỷ lệ tiết kiệm dung lượng.
- Thời gian nén trung bình và trung vị.
- Thời gian giải nén trung bình và trung vị.
- SHA-256 của dữ liệu ban đầu.
- Trạng thái xác minh dữ liệu sau giải nén.

Chương trình kiểm tra dữ liệu giải nén có giống hoàn toàn dữ liệu gốc hay không. Nếu không khớp, benchmark báo lỗi thay vì ghi nhận kết quả thành công.

**Lưu ý:** thời gian benchmark được đo trong bộ nhớ, không bao gồm thời gian đọc và ghi tệp dữ liệu đầu vào/đầu ra trên ổ đĩa.

## 9. Phân tích kết quả

Sau khi benchmark hoàn thành, chạy:

```bash
python scripts/analyze_benchmark.py
```

Script đọc `results/benchmark-results.csv`, kiểm tra số lượng bản ghi và trạng thái xác minh, sau đó tạo ba bảng tổng hợp:

| Tệp kết quả | Nội dung |
|---|---|
| `summary-by-group.csv` | Tổng hợp theo nhóm dữ liệu và thuật toán |
| `summary-by-size.csv` | Tổng hợp theo kích thước và thuật toán |
| `summary-overall.csv` | Tổng hợp toàn bộ dữ liệu theo thuật toán |

Script hiện yêu cầu dữ liệu đầu vào có đúng 30 bản ghi, tương ứng 15 tệp × 2 thuật toán, và tất cả bản ghi phải có `verified=true`.

## 10. Trực quan hóa kết quả

Chạy:

```bash
python scripts/plot_benchmark.py
```

Các biểu đồ được lưu trong `results/figures/`:

1. `compression-ratio-by-group.png`: tỷ lệ nén theo nhóm dữ liệu.
2. `compression-ratio-by-size.png`: tỷ lệ nén theo kích thước.
3. `compression-time-by-group.png`: thời gian nén theo nhóm dữ liệu.
4. `decompression-time-by-group.png`: thời gian giải nén theo nhóm dữ liệu.

## 11. Kết quả thực nghiệm hiện tại

Bộ benchmark hiện tại gồm 15 tệp dữ liệu, hai thuật toán và 30 bản ghi kết quả. Tất cả các bản ghi đều xác minh thành công dữ liệu sau giải nén.

Kết quả trung bình theo 15 tệp:

| Chỉ số | Huffman | LZW |
|---|---:|---:|
| Compression ratio | 61.3866% | 41.2850% |
| Tiết kiệm dung lượng | 38.6134% | 58.7150% |
| Thời gian nén trung bình (ms) | 32.6881 | 46.4520 |
| Thời gian giải nén trung bình (ms) | 29.0976 | 19.7075 |

Nhận xét sơ bộ:

- LZW đạt tỷ lệ nén trung bình tốt hơn trên bộ dữ liệu thực nghiệm hiện tại.
- Huffman có thời gian nén trung bình thấp hơn.
- LZW có thời gian giải nén trung bình thấp hơn.
- Hiệu quả nén thay đổi theo đặc điểm dữ liệu; dữ liệu ngẫu nhiên có thể làm kích thước sau nén tăng lên.

Các nhận xét trên chỉ phản ánh bộ dữ liệu, cấu hình và môi trường thử nghiệm hiện tại, không phải kết luận phổ quát cho mọi loại dữ liệu.

Báo cáo phân tích chi tiết: `results/benchmark-analysis.md`.

## 12. Chạy giao diện

Dự án sử dụng Java Swing để cung cấp giao diện thao tác nén, giải nén và trực quan hóa thuật toán Huffman, LZW.

### 12.1. Khởi chạy

Biên dịch và kiểm thử dự án:

```bash
mvn clean test
```

Khởi chạy ứng dụng:

```bash
mvn exec:java -Dexec.mainClass="vn.edu.project.ui.Main"
```

Điểm vào ứng dụng: `vn.edu.project.ui.Main`.

Ứng dụng cần môi trường hỗ trợ hiển thị giao diện đồ họa. Khi chạy trong Docker hoặc Dev Container, cần cấu hình GUI forwarding.

### 12.2. Chức năng giao diện

**Tab Nén / Giải nén**

- Chọn tệp đầu vào.
- Chọn thuật toán Huffman hoặc LZW.
- Thực hiện nén và lựa chọn vị trí lưu tệp kết quả.
- Thực hiện giải nén tệp đã được đóng gói.
- Hiển thị dung lượng đầu vào, dung lượng đầu ra, tỷ lệ kích thước và thời gian xử lý.
- Thực hiện tác vụ nền để tránh làm treo giao diện.

**Tab Trực quan thuật toán**

Gồm hai khu vực mô phỏng:

- **Huffman:** hiển thị tần suất xuất hiện của các byte, quá trình hợp nhất các nút để xây dựng cây Huffman, cây mã hóa và bảng mã. Hỗ trợ chuyển bước, quay lại, đặt lại và chạy tự động.
- **LZW:** hiển thị quá trình xử lý dữ liệu, mã được phát ra, các mục từ điển được tạo và trạng thái từ điển. Hỗ trợ chuyển bước, quay lại, đặt lại và chạy tự động.

Dữ liệu đầu vào của phần trực quan có thể được nhập dưới dạng văn bản hoặc đọc từ tệp. Việc đọc tệp theo byte cho phép kiểm thử cả dữ liệu nhị phân.

### 12.3. Cấu trúc mã nguồn giao diện

- `ui/Main.java`: điểm vào ứng dụng.
- `ui/MainFrame.java`: cửa sổ chính và các tab chức năng.
- `ui/CompressionPanel.java`: giao diện nén và giải nén.
- `ui/visualization/VisualizationPanel.java`: tổ chức các tab trực quan.
- `ui/visualization/HuffmanVisualizationPanel.java`: mô phỏng Huffman.
- `ui/visualization/HuffmanTreePanel.java`: hiển thị cây Huffman.
- `ui/visualization/LzwVisualizationPanel.java`: mô phỏng LZW.
- `ui/visualization/LzwDictionaryPanel.java`: hiển thị từ điển LZW.

Các lớp trace trong package `visualization/` chịu trách nhiệm ghi nhận trạng thái từng bước của thuật toán, tách biệt với phần hiển thị Swing.

## 13. Trạng thái dự án

Các hạng mục đã triển khai:

- Cài đặt thuật toán Huffman và LZW.
- Xây dựng các thành phần đọc/ghi bit và đóng gói dữ liệu HLC.
- Tích hợp thông qua `CompressionService`.
- Kiểm thử và xác minh tính toàn vẹn dữ liệu.
- Xây dựng bộ dữ liệu benchmark gồm 15 tệp.
- Đo đạc hai thuật toán và xuất kết quả CSV.
- Tổng hợp kết quả theo nhóm dữ liệu, kích thước và toàn bộ bộ dữ liệu.
- Tạo bốn biểu đồ so sánh.
- Viết báo cáo phân tích thực nghiệm.
- Xây dựng giao diện Swing hỗ trợ nén và giải nén.
- Xây dựng giao diện trực quan quá trình thực hiện Huffman và LZW.
- Kiểm thử mô phỏng với dữ liệu văn bản, dữ liệu biên
  và tệp nhị phân chứa đủ 256 giá trị byte.

Các hạng mục cần tiếp tục hoàn thiện:

- Hoàn thiện tài liệu chuyên đề.
- Bổ sung phân tích lý thuyết, giả mã và độ phức tạp thuật toán.
- Đánh giá tính đúng đắn, ưu nhược điểm và ứng dụng thực tế.
- Hoàn thiện báo cáo và hình ảnh minh họa kết quả thực nghiệm.

## 14. Tài liệu liên quan

- `results/benchmark-analysis.md`: phân tích kết quả thực nghiệm.
- `results/benchmark-results.csv`: dữ liệu đo đạc chi tiết.
- `results/summary-by-group.csv`: kết quả tổng hợp theo nhóm.
- `results/summary-by-size.csv`: kết quả tổng hợp theo kích thước.
- `results/summary-overall.csv`: kết quả tổng hợp toàn bộ.
- `results/figures/`: các biểu đồ thực nghiệm.
