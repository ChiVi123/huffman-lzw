# Thiết kế kiến trúc – phiên bản 0.1

## 1. Nguyên tắc
Phân lớp theo trách nhiệm; thuật toán không phụ thuộc Swing, filesystem hay benchmark. Dữ liệu thuật toán biểu diễn bằng byte.

## 2. Các lớp logic
- `algorithm`: `CompressionAlgorithm`, `HuffmanAlgorithm`, `LzwAlgorithm`.
- `codec`: `BitReader`, `BitWriter`, `CompressedFileHeader`, bộ đọc/ghi định dạng.
- `service`: `CompressionService`, điều phối I/O và đo thời gian.
- `model`: `CompressionResult`, `AlgorithmType`, cấu hình và thống kê.
- `benchmark`: chạy lặp, tổng hợp median/mean và xuất CSV.
- `ui`: cửa sổ chính, màn hình Huffman, màn hình LZW, màn hình benchmark.

## 3. Luồng nén
UI -> CompressionService -> thuật toán -> codec -> tệp đầu ra -> kết quả thống kê.

## 4. Luồng giải nén
UI -> CompressionService -> nhận diện định dạng -> kiểm tra header -> thuật toán giải nén -> tệp đầu ra -> kiểm tra toàn vẹn tùy chọn.

## 5. Hợp đồng thuật toán
`compress(byte[])` và `decompress(byte[])` ở tầng thuật toán chỉ là hợp đồng nội bộ ban đầu. Khi tích hợp định dạng tệp, cần bổ sung metadata riêng cho từng thuật toán. Không được xem payload thuần là một tệp tự mô tả.

## 6. Định dạng tệp
Mỗi định dạng cần có:
- Magic bytes và version.
- Metadata cần thiết để giải nén.
- Payload mã hóa.
- Quy tắc kiểm tra dữ liệu thiếu/thừa và mã không hợp lệ.

Thiết kế header chính thức sẽ được chốt trước khi triển khai codec. Benchmark phải tính kích thước toàn bộ tệp, không chỉ payload.

## 7. Rủi ro kỹ thuật cần xử lý
- Huffman: trường hợp rỗng, một symbol, padding bit cuối, cây/mã không hợp lệ.
- LZW: trường hợp mã đặc biệt `code == nextCode`, giới hạn từ điển, độ rộng mã và quy tắc reset/freeze phải thống nhất giữa encoder/decoder.
- Hiệu năng: tách thời gian I/O khỏi thời gian thuật toán; dùng warm-up và nhiều lần chạy.
