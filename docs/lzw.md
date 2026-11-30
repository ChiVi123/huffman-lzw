# Đặc tả thuật toán LZW và metadata HLC – v1.0

## 1. Phạm vi và nguyên tắc

Tài liệu này chốt cách mã hóa/giải mã LZW cho ứng dụng Huffman & LZW, tương thích container HLC phiên bản 1.

- Đầu vào là chuỗi byte; không chuyển đổi qua `String`, charset hoặc ký tự Unicode.
- LZW dùng từ điển khởi tạo gồm 256 chuỗi độ dài một byte.
- Mỗi mã có độ rộng cố định 12 bit.
- Từ điển tối đa 4096 mục, mã từ 0 đến 4095.
- Khi từ điển đầy, bộ mã hóa và giải mã **đóng băng từ điển**; không xóa hoặc khởi tạo lại từ điển.
- Mã kết thúc luồng (EOI) là 256. Không sử dụng mã CLEAR.
- Bit được đóng gói MSB-first, thống nhất với quy ước HLC.

Lựa chọn độ rộng cố định 12 bit và chính sách freeze giúp encoder/decoder có cùng trạng thái từ điển, tránh phải đồng bộ thay đổi độ rộng mã hoặc thời điểm reset.

## 2. Bảng mã và khởi tạo từ điển

| Phạm vi mã | Ý nghĩa |
|---|---|
| 0–255 | Chuỗi gồm đúng một byte có giá trị tương ứng |
| 256 | EOI – kết thúc luồng mã |
| 257–4095 | Các chuỗi được tạo trong quá trình nén |

Trạng thái khởi tạo:

- `nextCode = 257`.
- Từ điển encoder: ánh xạ từng cặp `(prefixCode, nextByte)` sang mã mới.
- Từ điển decoder: lưu `prefix[code]` và `suffix[code]` để tái tạo chuỗi.
- Các mã 0–255 là literal và không cần cấp phát lại trong từ điển động.
- Mã động tiếp theo được cấp là 257; sau mỗi lần thêm, tăng `nextCode` một đơn vị.
- Chỉ được thêm mục khi `nextCode < 4096`.

Mã 256 được dành riêng cho EOI nên không được cấp cho chuỗi từ điển.

## 3. Thuật toán mã hóa (Encoder)

Với đầu vào byte[]:

1. Khởi tạo từ điển và `nextCode = 257`.
2. Nếu đầu vào rỗng, ghi mã EOI rồi kết thúc.
3. Đặt `w` là chuỗi gồm byte đầu tiên.
4. Với từng byte tiếp theo `k`:
   - Nếu chuỗi `w + k` đã có trong từ điển, đặt `w = w + k`.
   - Nếu chưa có:
     1. Ghi mã của `w` ra luồng.
     2. Nếu `nextCode < 4096`, thêm chuỗi `w + k` với mã `nextCode`, sau đó tăng `nextCode`.
     3. Nếu từ điển đã đầy, bỏ qua việc thêm mục; không reset.
     4. Đặt `w` thành chuỗi chỉ chứa byte `k`.
5. Sau khi duyệt hết đầu vào, ghi mã của `w`.
6. Ghi mã EOI (256).

Không ghi mã cho chuỗi rỗng. Với đầu vào không rỗng, mã đầu tiên luôn thuộc 0–255.

### 3.1 Tối ưu cấu trúc encoder

Không cần lưu các chuỗi byte đầy đủ làm key. Có thể dùng khóa cặp:
`key = (prefixCode << 8) | unsigned(nextByte)`.

Bảng ánh xạ khóa sang mã mới có tối đa 3839 mục động. Phải chuyển byte sang số không dấu bằng `input[i] & 0xFF`.

## 4. Thuật toán giải mã (Decoder)

1. Khởi tạo bảng literal 0–255 và `nextCode = 257`.
2. Đọc mã 12 bit đầu tiên.
   - Nếu là EOI: chỉ chấp nhận khi Original Size = 0.
   - Nếu thuộc 0–255: giải mã thành một byte và đặt làm `previousPhrase`.
   - Mã đầu tiên khác các trường hợp trên là không hợp lệ.
3. Đọc từng mã tiếp theo:
   - Nếu mã là EOI: kết thúc luồng.
   - Nếu `code < nextCode` và là mã hợp lệ:
     - Nếu `code <= 255`, phrase là literal tương ứng.
     - Nếu `257 <= code < nextCode`, dựng phrase từ bảng prefix/suffix.
   - Nếu `code == nextCode` và `nextCode < 4096`, áp dụng trường hợp đặc biệt:
     `phrase = previousPhrase + firstByte(previousPhrase)`.
   - Các trường hợp còn lại (mã chưa được cấp, mã 256 ngoài vị trí EOI, mã vượt 4095) đều không hợp lệ.
   - Xuất phrase.
   - Nếu `nextCode < 4096`, thêm mục mới:
     `dictionary[nextCode] = previousPhrase + firstByte(phrase)`,
     sau đó tăng `nextCode`.
   - Đặt `previousPhrase = phrase`.
4. Bắt buộc gặp EOI. Thiếu EOI là luồng bị cắt cụt.

### 4.1 Trường hợp đặc biệt code == nextCode

Đây là trường hợp LZW hợp lệ thường gọi là KwKwK. Nó xảy ra khi encoder vừa phát ra một phrase và phrase tiếp theo chính là mục từ điển mà decoder chưa kịp tạo.

Công thức giải mã là:

`phrase = previousPhrase + firstByte(previousPhrase)`.

Chỉ chấp nhận khi `code == nextCode` và `nextCode < 4096`. Không chấp nhận trường hợp này khi từ điển đã đầy.

### 4.2 Cấu trúc decoder tiết kiệm bộ nhớ

Có thể dùng hai mảng có 4096 phần tử:

- `prefix[code]`: mã của tiền tố.
- `suffix[code]`: byte cuối của phrase.

Để dựng phrase, lần ngược prefix đến literal, lưu suffix vào stack rồi đảo thứ tự. Giới hạn số bước tối đa 4096 để phát hiện chu trình hoặc dữ liệu sai. Mỗi phrase được dựng không được vượt giới hạn kích thước đầu ra còn lại.

## 5. Đóng gói bit và payload

- Mỗi mã LZW luôn chiếm đúng 12 bit, không phụ thuộc kích thước từ điển hiện tại.
- Ghi từng mã theo thứ tự bit từ bit 11 đến bit 0 (MSB-first).
- Không căn chỉnh giữa các mã; mã tiếp theo bắt đầu ngay sau bit thứ 12 của mã trước.
- Sau mã EOI, nếu byte cuối chưa đầy, các bit thấp còn trống được đệm bằng 0.
- Các bit đệm không thuộc Payload Bit Length.
- `Payload Bit Length = 12 × số_mã_đã_ghi`, bao gồm cả mã EOI.
- Metadata LZW của HLC v1 có độ dài bằng 0; mọi thông tin cần để giải mã đã được quy định cố định trong phiên bản này.

Số byte payload chính xác là `ceil(Payload Bit Length / 8)`. Do số mã luôn là số nguyên, Payload Bit Length luôn chia hết cho 12.

## 6. Tích hợp với container HLC v1

Với tệp LZW:

| Trường HLC | Giá trị |
|---|---|
| Magic | `HLC1` |
| Version | 1 |
| Algorithm ID | 2 |
| Flags | 0 |
| Original Size | Số byte đầu vào |
| Metadata Length | 0 |
| Payload Bit Length | 12 × số mã, gồm EOI |
| CRC32 | CRC-32/ISO-HDLC của dữ liệu gốc |
| Metadata | Không có |
| Payload | Dãy mã LZW 12 bit |

Quy tắc kiểm tra khi đọc:

1. Header phải hợp lệ theo đặc tả HLC v1.
2. Với Algorithm ID = 2, Metadata Length bắt buộc bằng 0.
3. Payload Bit Length phải lớn hơn hoặc bằng 12 và chia hết cho 12.
4. Kích thước tệp phải chính xác bằng 32 + ceil(Payload Bit Length / 8).
5. Phải có đúng một mã EOI ở cuối luồng; không cho phép mã nào sau EOI.
6. Bit padding cuối payload phải bằng 0.
7. Số byte giải mã không được vượt Original Size; khi gặp EOI phải bằng chính xác Original Size.
8. CRC32 sau giải mã phải khớp header.
9. Từ chối mã không hợp lệ, thiếu EOI, payload bị cắt cụt, metadata khác 0 hoặc dữ liệu thừa.

Với Original Size = 0, payload hợp lệ chỉ gồm mã EOI (12 bit), CRC32 là CRC của chuỗi rỗng.

## 7. Giới hạn và độ phức tạp

Gọi n là số byte đầu vào và m là số mã 12 bit được phát ra.

- Khởi tạo từ điển: O(1) với bảng literal cố định.
- Encoder dùng hash map: O(n) kỳ vọng; tối đa 3839 mục từ điển động.
- Decoder: O(n + m) với cấu trúc prefix/suffix và stack.
- Không gian từ điển: O(4096), không tăng theo kích thước tệp.
- Payload chiếm đúng 12m bit, chưa tính header HLC 32 byte.
- Đây là LZW 12-bit cố định; không cam kết tỷ lệ nén tốt trên dữ liệu ngẫu nhiên hoặc dữ liệu nhỏ.

Trong phiên bản đầu, API `byte[]` có thể giới hạn kích thước dữ liệu theo giới hạn mảng của JVM. Khi triển khai đọc/ghi streaming, vẫn phải giữ nguyên quy tắc mã và định dạng payload nêu trên.

## 8. Bộ kiểm thử LZW bắt buộc

Tất cả kiểm thử round-trip phải xác nhận:
`decode(encode(input)) == input` theo từng byte.

| ID | Dữ liệu/điều kiện | Mục tiêu |
|---|---|---|
| L01 | Mảng rỗng | Chỉ phát EOI; giải mã rỗng |
| L02 | Một byte | Literal và EOI |
| L03 | Nhiều byte giống nhau, ví dụ `AAAAAAA` | Tạo phrase lặp |
| L04 | Chuỗi `TOBEORNOTTOBEORTOBEORNOT` dạng ASCII | Luồng LZW thông thường |
| L05 | Mẫu gây `code == nextCode` | Xử lý KwKwK |
| L06 | Đủ 256 giá trị byte | Literal 0x00–0xFF |
| L07 | Byte 0x00, 0x80, 0xFF xen kẽ | Không phụ thuộc signed byte/charset |
| L08 | Dữ liệu làm từ điển đạt 4096 mục | Chuyển sang freeze đúng thời điểm |
| L09 | Dữ liệu lớn sau khi từ điển đầy | Encoder/decoder vẫn đồng bộ |
| L10 | Thiếu 1–11 bit hoặc thiếu EOI | Từ chối payload cắt cụt |
| L11 | Mã chưa được cấp hoặc mã ngoài phạm vi | Từ chối mã không hợp lệ |
| L12 | Sửa padding bit cuối thành 1 | Từ chối padding sai |
| L13 | Original Size không khớp | Từ chối kích thước giải mã sai |
| L14 | CRC32 sai | Phát hiện dữ liệu hỏng |
| L15 | Metadata Length khác 0 hoặc có byte thừa | Từ chối container sai cấu trúc |

## 9. Tiêu chí nghiệm thu

- Encoder và decoder tuân thủ cùng bảng mã, độ rộng 12 bit và chính sách freeze.
- Round-trip đúng cho toàn bộ test L01–L09.
- Các container sai ở L10–L15 phải bị từ chối bằng lỗi rõ ràng, không trả kết quả giải nén thành công một phần.
- Decoder không cấp phát bộ nhớ theo mã chưa xác thực hoặc theo kích thước không được giới hạn.
- Kích thước đầu ra phải được kiểm tra trước khi ghi phrase để không vượt Original Size.
- Tệp HLC LZW có thể được giải nén độc lập mà không cần trạng thái encoder.
- Benchmark tính toàn bộ kích thước tệp HLC, gồm header và payload.
