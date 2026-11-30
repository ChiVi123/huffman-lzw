# Đặc tả yêu cầu – phiên bản 0.1

## 1. Mục tiêu
Xây dựng ứng dụng desktop Java cho phép nén/giải nén dữ liệu bằng Huffman và LZW, quan sát trạng thái nội bộ của thuật toán và thu thập số liệu thực nghiệm có thể tái hiện.

## 2. Phạm vi
- Hai thuật toán: Huffman và LZW; không mở rộng thuật toán thứ ba.
- Dữ liệu đầu vào là byte, không giả định nội dung là văn bản.
- Giao diện desktop Java Swing.
- Thống kê kích thước trước/sau nén, tỷ lệ kích thước, phần trăm tiết kiệm, thời gian nén và giải nén.
- Thực nghiệm với TXT, CSV, mã nguồn và dữ liệu byte ngẫu nhiên/lặp.
- Không đặt mục tiêu cạnh tranh với ZIP/GZIP hay định dạng nén thương mại.

## 3. Yêu cầu chức năng
F01. Chọn tệp đầu vào từ hệ thống tệp.
F02. Chọn Huffman hoặc LZW.
F03. Nén tệp và tạo tệp đầu ra độc lập.
F04. Giải nén từ tệp do ứng dụng tạo.
F05. Báo lỗi rõ ràng khi tệp sai magic/version, bị cắt cụt hoặc metadata không hợp lệ.
F06. Hiển thị thống kê kích thước và thời gian xử lý.
F07. Trực quan hóa cây/bảng mã Huffman.
F08. Trực quan hóa từ điển và các bước mã hóa/giải mã LZW.
F09. Chạy bộ thực nghiệm trên tập tệp đã chọn và xuất CSV.
F10. Kiểm chứng tính toàn vẹn bằng so sánh byte đầu vào và đầu ra.

## 4. Yêu cầu phi chức năng
NF01. Kết quả giải nén phải giống đầu vào từng byte.
NF02. Xử lý tệp rỗng, tệp một byte, dữ liệu chỉ có một giá trị byte và dữ liệu không lặp.
NF03. Không phụ thuộc charset mặc định của hệ điều hành.
NF04. UI không chứa logic thuật toán.
NF05. Kết quả benchmark phải ghi lại kích thước đầu vào/đầu ra, thuật toán, số lần chạy và thời gian.
NF06. Các phép đo phải tính cả overhead của định dạng tệp nén.
NF07. Lỗi I/O không được báo thành công giả.

## 5. Ngoài phạm vi
- Mã hóa mật mã/bảo mật.
- Nén mất dữ liệu.
- Thuật toán thứ ba.
- Cam kết tỷ lệ nén tốt trên mọi loại dữ liệu.
- Tối ưu đa luồng ở phiên bản đầu.

## 6. Tiêu chí nghiệm thu
- Tất cả test round-trip: decompress(compress(input)) == input.
- Tệp nén có thể giải nén ở một tiến trình chạy độc lập.
- Tệp rỗng và các trường hợp biên được kiểm thử.
- Có báo cáo benchmark CSV và hướng dẫn tái hiện.
