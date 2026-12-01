# BÁO CÁO KẾT QUẢ THỰC NGHIỆM HUFFMAN VÀ LZW

## 1. Mục tiêu thực nghiệm

Thực nghiệm nhằm đánh giá và so sánh hai thuật toán nén dữ liệu
Huffman và LZW trên các nhóm dữ liệu khác nhau.

Các tiêu chí đánh giá:
- Tỷ lệ nén (Compression Ratio).
- Phần trăm tiết kiệm dung lượng (Space Saving).
- Thời gian nén.
- Thời gian giải nén.
- Tính chính xác của dữ liệu sau giải nén.

## 2. Môi trường và dữ liệu thực nghiệm

### 2.1. Môi trường

- Ngôn ngữ lập trình: Java.
- Phiên bản Java: OpenJDK 21.
- Công cụ xây dựng: Maven.
- Công cụ phân tích và trực quan hóa: Python, Matplotlib.

### 2.2. Bộ dữ liệu

Bộ dữ liệu gồm 15 tệp, chia thành 5 nhóm:

| Nhóm | Mô tả |
|---|---|
| binary | Dữ liệu nhị phân có mẫu lặp |
| random | Dữ liệu byte ngẫu nhiên |
| repeated | Dữ liệu có chuỗi lặp lại |
| structured | Dữ liệu CSV có cấu trúc |
| text | Dữ liệu văn bản UTF-8 |

Mỗi nhóm có ba kích thước:
- 10 KB (10.240 bytes).
- 100 KB (102.400 bytes).
- 1 MB (1.048.576 bytes).

Tổng cộng có 15 tệp đầu vào.

### 2.3. Quy trình đo

BenchmarkRunner thực hiện:
- 2 lượt chạy warm-up.
- 5 lượt đo chính thức.
- Đo thời gian nén và giải nén.
- Ghi nhận kích thước dữ liệu trước và sau nén.
- Kiểm tra tính toàn vẹn sau giải nén bằng SHA-256.

Có 30 bản ghi kết quả, tương ứng 15 tệp và 2 thuật toán.
Tất cả các bản ghi đều có trạng thái verified = true.

## 3. Kết quả thực nghiệm

### 3.1. Kết quả tổng thể

| Chỉ số | Huffman | LZW |
|---|---:|---:|
| Số mẫu | 15 | 15 |
| Compression ratio (%) | 61,3866 | 41,2850 |
| Space saving (%) | 38,6134 | 58,7150 |
| Thời gian nén trung bình (ms) | 32,6881 | 46,4520 |
| Thời gian giải nén trung bình (ms) | 29,0976 | 19,7075 |

Compression ratio càng thấp thì hiệu quả nén càng cao.
Space saving càng cao thì dung lượng tiết kiệm càng lớn.

Nhìn chung, LZW có khả năng tiết kiệm dung lượng tốt hơn
trong bộ dữ liệu thử nghiệm. Huffman có thời gian nén trung bình
thấp hơn, trong khi LZW có thời gian giải nén trung bình thấp hơn.

### 3.2. Kết quả theo nhóm dữ liệu

| Nhóm | Huffman ratio (%) | LZW ratio (%) |
|---|---:|---:|
| binary | 37,6517 | 3,9947 |
| random | 101,2716 | 142,6273 |
| repeated | 56,1620 | 7,3155 |
| structured | 58,3915 | 29,8658 |
| text | 53,4564 | 22,6216 |

LZW đạt tỷ lệ nén tốt hơn trên các nhóm binary, repeated,
structured và text.

Đối với dữ liệu random, cả hai thuật toán đều làm tăng kích thước
dữ liệu sau nén. Huffman có kết quả tốt hơn LZW trong trường hợp này.

### 3.3. Kết quả theo kích thước

| Kích thước | Huffman ratio (%) | LZW ratio (%) |
|---|---:|---:|
| 10 KB | 62,0879 | 47,0625 |
| 100 KB | 61,0721 | 38,9674 |
| 1 MB | 60,9999 | 37,8250 |

Trong bộ dữ liệu này, tỷ lệ nén trung bình của LZW giảm khi
kích thước đầu vào tăng. Huffman có tỷ lệ nén tương đối ổn định.

## 4. Phân tích biểu đồ

Các biểu đồ được lưu tại `results/figures/`.

### 4.1. Tỷ lệ nén theo nhóm dữ liệu

![Compression ratio by group](figures/compression-ratio-by-group.png)

Biểu đồ cho thấy hiệu quả của thuật toán phụ thuộc đáng kể
vào đặc điểm dữ liệu đầu vào.

LZW thể hiện ưu thế rõ trên dữ liệu có mẫu lặp.
Với dữ liệu ngẫu nhiên, LZW tạo ra dữ liệu đầu ra lớn hơn
đáng kể so với dữ liệu ban đầu.

### 4.2. Tỷ lệ nén theo kích thước

![Compression ratio by size](figures/compression-ratio-by-size.png)

LZW có tỷ lệ nén thấp hơn Huffman ở cả ba kích thước.
Khoảng cách giữa hai thuật toán lớn hơn ở các tệp có kích thước lớn.

### 4.3. Thời gian nén theo nhóm dữ liệu

![Compression time by group](figures/compression-time-by-group.png)

Huffman có thời gian nén trung bình thấp hơn LZW trong cả
năm nhóm dữ liệu của thực nghiệm này.

### 4.4. Thời gian giải nén theo nhóm dữ liệu

![Decompression time by group](figures/decompression-time-by-group.png)

LZW có thời gian giải nén trung bình thấp hơn Huffman
ở bốn nhóm dữ liệu: binary, repeated, structured và text.
Ở nhóm random, Huffman giải nén nhanh hơn.

## 5. Đánh giá và hạn chế

### 5.1. Đánh giá

- LZW phù hợp hơn với các dữ liệu có tính lặp lại trong bộ thử nghiệm.
- Huffman có thời gian nén trung bình thấp hơn.
- LZW có thời gian giải nén trung bình thấp hơn.
- Dữ liệu ngẫu nhiên không phù hợp với cả hai thuật toán
  trong cấu hình thực nghiệm hiện tại.
- Tất cả dữ liệu sau giải nén đều vượt qua kiểm tra SHA-256.

### 5.2. Hạn chế

- Bộ dữ liệu thử nghiệm mới có 5 nhóm và 3 kích thước.
- Kết quả thời gian phụ thuộc môi trường thực thi.
- Số lượt đo chính thức là 5 lượt cho mỗi tệp.
- Chưa đánh giá mức sử dụng bộ nhớ.
- Kết quả không đại diện cho mọi loại dữ liệu hoặc mọi cấu hình thuật toán.

## 6. Kết luận

Trong phạm vi bộ dữ liệu và môi trường thực nghiệm hiện tại,
LZW đạt hiệu quả tiết kiệm dung lượng tốt hơn Huffman,
đặc biệt trên các dữ liệu có mẫu lặp.

Huffman có ưu thế về thời gian nén trung bình.
LZW có ưu thế về thời gian giải nén trung bình.

Không có thuật toán nào tối ưu cho tất cả các nhóm dữ liệu.
Việc lựa chọn thuật toán cần căn cứ vào đặc điểm dữ liệu
và yêu cầu về dung lượng, thời gian nén, thời gian giải nén.

## 7. Tệp kết quả tham chiếu

- `results/benchmark-results.csv`
- `results/summary-by-group.csv`
- `results/summary-by-size.csv`
- `results/summary-overall.csv`
- `results/figures/compression-ratio-by-group.png`
- `results/figures/compression-ratio-by-size.png`
- `results/figures/compression-time-by-group.png`
- `results/figures/decompression-time-by-group.png`