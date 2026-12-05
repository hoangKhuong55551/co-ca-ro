# Danh sách chức năng: Đề 36 "Cờ caro hai người qua mạng"

Nguồn đề: `detai36.png` (Chương 5, nhóm D: dịch vụ mạng cơ bản). Đề gồm các mục Mô tả, Ứng dụng mạng,
Đồng thời, Dữ liệu và Streams, Kỹ thuật bắt buộc, Mở rộng. Cột **Nguồn** ghi mục của đề sinh ra chức năng.
Cột **Kỹ thuật Java** chỉ dùng kỹ thuật có trong slide chương 1 đến 6, số chương ghi trong ngoặc.

Bảng sắp theo thứ tự nên làm: mô hình dữ liệu → nghiệp vụ → mạng → giao diện → mở rộng → kiểm thử.

| Mã | Chức năng | Nguồn | Trường hợp biên | Kỹ thuật Java (chương) | Phụ thuộc | Người phụ trách |
| --- | --- | --- | --- | --- | --- | --- |
| F01 | Quân cờ `QuanCo` (X, O) và kiểu kết quả dùng chung `KetQua`, `MaLoi` | Kỹ thuật bắt buộc | Chữ lạ khi đọc quân cờ; chữ `null` | enum có trường và hành vi (Ch6), sealed interface + record (Ch6), generic `KetQua<T>` (Ch2), Optional (Ch6) | không | Khương |
| F02 | Bàn 15×15 bằng mảng hai chiều `BanCo` | Dữ liệu và Streams; Kỹ thuật bắt buộc | Ô ngoài bàn (âm, ≥ 15); đặt vào ô đã có quân; bàn đầy 225 ô | mảng hai chiều `QuanCo[15][15]` (Ch1), `Arrays.fill` (Ch1), static final (Ch1), Optional (Ch6) | F01 | Khương |
| F03 | Kiểm năm quân liên tiếp theo 4 hướng | Dữ liệu và Streams | 5 quân sát mép và góc bàn; 4 quân chưa thắng; 6 quân vẫn thắng; dãy bị quân đối thủ cắt ngang; cuối hàng này nối đầu hàng sau không tính | mảng hai chiều, vòng lặp (Ch1) | F02 | Khương |
| F04 | Luân phiên nước đi, trạng thái ván `TrangThaiVan` | Ứng dụng mạng; Kỹ thuật bắt buộc | Đánh sai lượt; đánh ngoài bàn; đánh vào ô đã có quân; hai luồng cùng đánh một ô | enum trạng thái ván (Ch6), `synchronized` (Ch4), `KetQua` (Ch6) | F02, F03 | Khương |
| F05 | Lịch sử nước đi `NuocDi`, thống kê số nước mỗi bên | Dữ liệu và Streams | Nước bị từ chối không vào lịch sử; lịch sử trả ra không sửa được; ván chưa có nước nào | record + compact constructor (Ch6), `ArrayList` (Ch3), Streams `groupingBy`, `counting` (Ch2), Optional (Ch6) | F04 | Khương |
| F06 | Kết thúc ván: thắng, hoà, bỏ cuộc | Ứng dụng mạng (báo hết ván) | Hoà khi bàn đầy mà không ai đủ 5; đánh tiếp sau khi hết ván; bỏ cuộc khi ván đã hết | enum (Ch6), `synchronized` (Ch4) | F04 | Khương |
| F07 | Ghép cặp hai khách bằng `BlockingQueue` | Đồng thời; Kỹ thuật bắt buộc | Chỉ một người thì phải chờ; khách ngắt kết nối khi đang chờ; hàng chờ đầy; nhiều luồng cùng xếp hàng; gõ GHEP hai lần | `ArrayBlockingQueue` (Ch4), lớp generic `PhongGhepCap<T>` (Ch2), `Predicate` (Ch2), record (Ch6) | F01 | Khương |
| F08 | Giao thức văn bản: mỗi thông điệp một dòng | Kỹ thuật bắt buộc | Dòng rỗng; lệnh lạ; thiếu, thừa tham số; tham số không phải số; số quá lớn; tên có ký tự lạ hoặc quá dài; chữ thường, thừa khoảng trắng | sealed interface `Lenh` + record (Ch6), biểu thức switch (Ch6), Optional (Ch6), bắt `NumberFormatException` (Ch6) | F01 | Khương |
| F09 | Máy chủ socket đa luồng, điều phối ván `PhienVan` | Mô tả; Ứng dụng mạng; Kỹ thuật bắt buộc | Đánh khi chưa vào ván; đối thủ ngắt kết nối giữa ván (bên còn lại thắng); khách rớt mạng đúng lúc ghép cặp; ghép ván khác khi đang chơi dở | `ServerSocket`, `Socket`, `BufferedReader`, `PrintWriter` auto-flush (Ch5), `ExecutorService` + `Runnable` (Ch4, Ch5), `synchronized`, `volatile` (Ch4), try-with-resources (Ch6), switch trên sealed (Ch6) | F04, F06, F07, F08 | Khương |
| F10 | Nhiều cặp chơi đồng thời | Đồng thời | 8 cặp cùng chơi không lẫn nước của nhau; cả hai rời thì ván bị xoá khỏi danh sách | `ConcurrentHashMap` (Ch5), bể luồng (Ch4), Streams `sorted`, `map`, `collect` (Ch2), `Comparator.comparingInt` (Ch3) | F09 | Khương |
| F13 | Máy khách dòng lệnh, vẽ bàn cờ | Ứng dụng mạng | Dòng lạ hoặc hỏng từ máy chủ; máy chủ đóng kết nối; không kết nối được | `Socket` (Ch5), `Thread` + lambda `Runnable` (Ch2, Ch4), text block (Ch6), biểu thức switch (Ch6), try-with-resources (Ch6) | F08, F09 | Khương |
| F11 | Chơi lại sau khi hết ván | Mở rộng | Xin chơi lại khi ván chưa hết; chỉ một bên đồng ý; một bên gõ hai lần; đối thủ đã rời | `HashSet` (Ch3), `synchronized` (Ch4) | F06, F09 | Khương |
| F12 | Người xem nhận nước đi theo thời gian thực | Mở rộng | Vào xem giữa chừng (nhận lại lịch sử); xem ván đã hết; mã ván không tồn tại; người xem gõ DANH; người xem rời đi | `ArrayList` (Ch3), Streams `map`, `forEach`, tham chiếu phương thức (Ch2), giao tiếp hàm `KenhGui` (Ch2) | F05, F09, F10 | Khương |
| F15 | Máy khách đồ hoạ: bấm chuột để đánh, danh sách ván để xem | Ngoài đề (nhóm tự thêm cho dễ chơi) | Bấm khi chưa tới lượt hoặc vào ô đã có quân; tên không hợp lệ; không kết nối được; mất kết nối giữa ván; danh sách ván tới từng dòng | Swing (`JFrame`, `JPanel`), **không có trong slide**; lớp ẩn danh `MouseAdapter` (Ch1), lambda (Ch2), `Thread` + `volatile` (Ch4), `Socket` (Ch5), record, biểu thức switch, try-with-resources (Ch6) | F08, F09 | Khương |
| F14 | Một lệnh kiểm thử `kiemthu.bat` | Plan bước 6 | Một phép thử hỏng thì mã thoát khác 0 | JUnit 5 (thư viện duy nhất ngoài JDK) | tất cả | Khương |

## Đối chiếu trường hợp biên với phép thử

Mỗi trường hợp biên trong bảng có ít nhất một phép thử:

| Mã | Lớp test |
| --- | --- |
| F01 | `test/vn/dau/caro/model/MoHinhTest.java` |
| F02, F03 | `test/vn/dau/caro/model/BanCoTest.java` |
| F04, F05, F06 | `test/vn/dau/caro/nghiepvu/VanCoTest.java` |
| F07 | `test/vn/dau/caro/nghiepvu/PhongGhepCapTest.java` |
| F08 | `test/vn/dau/caro/mang/GiaoThucTest.java` |
| F09, F11, F12 (không socket) | `test/vn/dau/caro/mang/PhienVanTest.java` |
| F09, F10, F11, F12 (socket thật) | `test/vn/dau/caro/mang/MayChuTest.java` |
| F13 | `test/vn/dau/caro/giaodien/ManHinhTest.java` |
| F15 (phần trạng thái, không gồm cửa sổ Swing) | `test/vn/dau/caro/giaodien/TrangThaiKhachTest.java` |

## Quyết định chung của nhóm

- **Cách diễn đạt thất bại dùng chung:** `sealed interface KetQua<T>` với hai record `ThanhCong<T>` và `ThatBai<T>(MaLoi, lyDo)`.
  Mọi phép nghiệp vụ trả về kiểu này; ngoại lệ chỉ dành cho lỗi của người lập trình (ví dụ `BanCo.dat` vào ô đã có quân).
- **Toạ độ:** hàng và cột đều đánh số từ 0 đến 14, giống nhau ở bàn cờ, giao thức và màn hình.
- **Luật thắng:** từ năm quân liên tiếp trở lên theo hàng ngang, dọc hoặc chéo; không áp dụng luật chặn hai đầu.
- **Ai đi trước:** người vào hàng chờ trước cầm X và đi trước, kể cả khi chơi lại.

## Sơ đồ (thư mục `docs/so-do/`)

Tệp `.drawio.png` vừa là ảnh chèn báo cáo, vừa mở và sửa được bằng draw.io.

1. `01-phan-ra-chuc-nang.drawio.png`: phân rã chức năng
2. `02-kien-truc-cac-tang.drawio.png`: kiến trúc các tầng
3. `03-so-do-lop.drawio.png`: sơ đồ lớp UML
4. `04-tuan-tu-ghep-cap.drawio.png`: tuần tự luồng ghép cặp
5. `05-tuan-tu-danh-nuoc.drawio.png`: tuần tự luồng đánh một nước
6. `06-luu-do-danh-nuoc.drawio.png`: lưu đồ phần lõi (`VanCo.danhNuoc`)
