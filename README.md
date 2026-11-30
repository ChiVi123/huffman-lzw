# Huffman & LZW

Ứng dụng desktop Java nghiên cứu, cài đặt và đánh giá thực nghiệm hai thuật toán nén Huffman và LZW.

## Môi trường phát triển
- Visual Studio Code
- Docker Desktop hoặc Docker Engine
- VS Code extension: Dev Containers
- JDK 21 và Maven 3.9.x được cung cấp bên trong container
- Dự án biên dịch tương thích Java 17 (`maven.compiler.release=17`)

## Mở dự án trong Docker
1. Cài và khởi động Docker Desktop (Windows/macOS) hoặc Docker Engine (Linux).
2. Cài extension `Dev Containers` trong VS Code.
3. Mở thư mục dự án trong VS Code.
4. Nhấn `Ctrl+Shift+P`.
5. Chọn `Dev Containers: Reopen in Container`.
6. Chờ VS Code build image và kết nối container.

## Kiểm tra môi trường
Mở Terminal trong VS Code (terminal này chạy bên trong container):
```bash
java -version
javac -version
mvn -version
```

## Chạy kiểm thử
```bash
mvn test
```

## Chạy ứng dụng Swing
Biên dịch được trong container. Việc hiển thị cửa sổ Swing cần cấu hình GUI forwarding riêng; hướng dẫn GUI sẽ được bổ sung khi triển khai giao diện.

## Cấu trúc
- `algorithm`: hợp đồng thuật toán và các cài đặt
- `codec`: định dạng tệp nén, đọc/ghi bit và metadata
- `service`: điều phối tác vụ nén/giải nén
- `benchmark`: đo đạc thực nghiệm
- `ui`: giao diện Swing
- `model`: kết quả và cấu hình dùng chung
- `docs`: đặc tả yêu cầu, kiến trúc, HLC và Huffman

## Trạng thái
Bộ khung khởi tạo; thuật toán chưa được cài đặt hoàn chỉnh.
