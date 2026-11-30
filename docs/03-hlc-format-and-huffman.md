# Đặc tả định dạng HLC và thuật toán Huffman – v0.2

## 1. Phạm vi và quy ước
HLC là định dạng tệp nội bộ của ứng dụng Huffman & LZW. Đây không phải định dạng nén tiêu chuẩn bên ngoài.
- Đơn vị dữ liệu: byte.
- Thứ tự byte của các trường số nhiều byte: Big-endian.
- Bit trong mỗi byte payload/metadata: ghi từ bit có trọng số cao (MSB) đến bit có trọng số thấp (LSB).
- Phiên bản ban đầu: Version = 1.
- Algorithm ID: 1 = Huffman, 2 = LZW.
- Flags: phiên bản 1 yêu cầu tất cả bit bằng 0; giá trị khác 0 bị từ chối.
- CRC32: CRC-32/ISO-HDLC của dữ liệu gốc, lưu unsigned 32-bit theo Big-endian.

## 2. Container HLC

### 2.1 Header cố định – 32 byte
| Offset | Trường | Kích thước | Quy tắc |
|---:|---|---:|---|
| 0 | Magic | 4 | ASCII `HLC1` |
| 4 | Version | 1 | `1` |
| 5 | Algorithm | 1 | `1` Huffman, `2` LZW |
| 6 | Flags | 2 | Hiện phải bằng 0 |
| 8 | Original Size | 8 | Số byte gốc, unsigned; Java giới hạn triển khai bằng `long` không âm |
| 16 | Metadata Length | 4 | Số byte metadata |
| 20 | Payload Bit Length | 8 | Số bit payload có nghĩa |
| 28 | CRC32 | 4 | CRC32 dữ liệu gốc |

Ngay sau header là `Metadata Length` byte metadata, tiếp theo là `ceil(Payload Bit Length / 8)` byte payload.

Tệp phiên bản 1 phải có độ dài chính xác bằng tổng header + metadata + payload. Tệp thiếu hoặc có byte thừa đều bị từ chối trong phiên bản đầu.

### 2.2 Quy tắc kiểm tra chung
- Kiểm tra Magic, Version, Algorithm, Flags.
- Từ chối kích thước âm khi biểu diễn trong Java, kích thước vượt giới hạn cấu hình hoặc phép tính kích thước bị tràn.
- Kiểm tra độ dài metadata/payload với kích thước tệp thực tế trước khi cấp phát bộ nhớ.
- Sau giải nén: số byte phải bằng Original Size và CRC32 phải khớp.
- Không ghi đè tệp đầu ra nếu giải nén thất bại; nên ghi ra tệp tạm rồi đổi tên sau khi xác minh thành công.

## 3. Metadata Huffman (Algorithm = 1)

Metadata là cây Huffman tuần tự hóa theo Preorder:
- Bit `0`: nút trong; tiếp theo là cây trái rồi cây phải.
- Bit `1`: nút lá; tiếp theo là 8 bit của giá trị byte tại lá.
- Không lưu tần suất.
- Cây là cây nhị phân đầy đủ: mỗi nút trong có đúng hai con.
- Mỗi giá trị byte xuất hiện tối đa một lần ở các lá.

Với `d` lá, số bit metadata chính xác là `10*d - 1`; số byte metadata là `ceil((10*d - 1)/8)`. `d` thuộc [1, 256]. Trường hợp dữ liệu rỗng có metadata length = 0 và payload bit length = 0.

Payload chứa mã Huffman của từng byte theo thứ tự đầu vào. Mã trái là `0`, mã phải là `1`. Các bit được ghi MSB-first. Những bit đệm ở cuối byte cuối cùng phải bằng 0 và không được tính vào Payload Bit Length.

### 3.1 Trường hợp đặc biệt
- Tệp rỗng: Original Size = 0, metadata = rỗng, payload bit length = 0, CRC32 của chuỗi rỗng.
- Một loại byte duy nhất: metadata là một nút lá (9 bit); mã của byte đó quy ước là `0`, một bit cho mỗi byte đầu vào.
- Không cho phép Original Size = 0 nhưng metadata/payload khác rỗng, hoặc Original Size > 0 nhưng cây rỗng.

### 3.2 Xây dựng cây xác định
Tính tần suất cho 256 giá trị byte. Mỗi nút lưu `frequency` và `minSymbol` (giá trị byte nhỏ nhất trong các lá thuộc cây con).
PriorityQueue sắp tăng dần theo:
1. frequency;
2. minSymbol.

Lấy nút đầu tiên làm trái, nút thứ hai làm phải; nút cha có frequency bằng tổng hai con và minSymbol bằng min của hai con. Với các cây con rời nhau, minSymbol khác nhau nên quy tắc phá hòa này xác định thứ tự ổn định. Duyệt trái thêm `0`, phải thêm `1`.

### 3.3 Giải mã
Đọc cây metadata với bộ đếm bit và giới hạn độ sâu/nút:
- Cây không được vượt 511 nút (tối đa 256 lá và 255 nút trong).
- Từ chối cây không đầy đủ, metadata thiếu/thừa bit, byte lá trùng.
- Với mỗi bit payload, đi trái/phải; khi tới lá thì xuất byte và quay về gốc.
- Dừng đúng khi đã xuất Original Size byte; phải tiêu thụ đúng Payload Bit Length bit.
- Nếu chưa đủ byte, thừa bit có ý nghĩa, đi vào nhánh không tồn tại hoặc CRC sai: từ chối tệp.
- Với cây một lá, mỗi bit payload phải bằng 0; mỗi bit tạo ra một byte của symbol đó.

## 4. Phân tích thuật toán Huffman

Ký hiệu n là số byte đầu vào, k là số giá trị byte khác nhau (0..256), B là tổng số bit payload.
- Đếm tần suất: O(n).
- Xây cây bằng PriorityQueue: O(k log k).
- Sinh mã: O(k) với bảng chữ cái cố định; độ sâu tối đa 255.
- Mã hóa: O(n + B).
- Giải mã: O(B + n).
- Với tối đa 256 lá, mã một symbol dài không quá 255 bit, do đó B <= 255n.
- Cài đặt byte[] dùng O(n + k) bộ nhớ ngoài cấu trúc cây/bảng mã và bộ đệm kết quả. Phiên bản streaming sẽ được thiết kế riêng để giảm RAM.

## 5. Tính đúng đắn và nghiệm thu
Các điều kiện:
1. Mỗi byte xuất hiện có đúng một lá.
2. Mã lá là prefix-free do mỗi symbol ứng với một lá của cây.
3. Encoder và decoder dùng cùng cây và cùng quy ước trái=0, phải=1.
4. Decoder khôi phục chính xác một byte khi đi từ gốc tới lá.
5. Tổng số byte giải mã bằng Original Size.
6. CRC32 khớp.

Điều kiện round-trip: `decode(encode(input))` phải bằng input từng byte.

## 6. Test case Huffman tối thiểu
| ID | Input | Mục tiêu |
|---|---|---|
| H01 | rỗng | cây rỗng, CRC rỗng |
| H02 | một byte `A` | cây một lá |
| H03 | `AAAAAAA` | symbol đơn, payload toàn bit 0 |
| H04 | `ABABABAB` | tần suất bằng nhau, tie-break xác định |
| H05 | `BANANA` | mã hóa/giải mã thông thường |
| H06 | đủ 256 giá trị byte | kích thước bảng chữ cái cực đại |
| H07 | byte ngẫu nhiên gồm 0x00 và 0xFF | không phụ thuộc charset |
| H08 | dữ liệu lớn | hiệu năng và giới hạn bộ nhớ |
| H09 | sửa Magic/Version/metadata | từ chối header/cây không hợp lệ |
| H10 | cắt payload hoặc sửa CRC | phát hiện tệp hỏng |

## 7. Lưu ý triển khai
- Không dùng `String` làm biểu diễn dữ liệu nén.
- Dùng `long` cho kích thước/tần suất có thể vượt int; kiểm tra overflow khi cộng.
- Mã Huffman có thể dài tới 255 bit; không giả định mã vừa `int` hoặc `long`. Dùng đường đi bit (`boolean[]`, `BitSet` hoặc cấu trúc tương đương).
- Tách thuật toán khỏi HLC container và khỏi Swing.
- Benchmark phải tính toàn bộ kích thước tệp HLC (header + metadata + payload), không chỉ payload.
