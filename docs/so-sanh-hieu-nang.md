# So sánh có số đo: ba lựa chọn thiết kế của đề 36

Chương trình đo: `test/vn/dau/caro/sosanh/SoSanh.java`. Chạy lại bằng `.\sosanh.bat`, kết quả thô ghi ra
`docs/ket-qua-so-sanh.txt`.

**Cách đo:** mỗi phép đo chạy nóng máy vài lần trước, sau đó đo 7 lần và lấy trung vị. Máy đo: 12 lõi CPU,
chạy bằng Java 25 (mã biên dịch với `--release 21`). Số tuyệt đối đổi theo từng lần chạy và từng máy
(bốn lần chạy lệch nhau tới 2–4 lần), nên kết luận chỉ dựa vào **tỉ lệ** giữa hai cách, và tỉ lệ
này cùng chiều ở cả bốn lần chạy. Các bảng dưới đây là số của lần chạy cuối.

## 1. Kiểm năm quân liên tiếp: quanh ô vừa đánh hay quét cả bàn

`BanCo.coNamLienTiep(hang, cot)` chỉ đếm theo 4 hướng từ ô vừa đánh. Cách thay thế là sau mỗi nước quét lại
cả 225 ô. Đo trên 2000 ván đánh ngẫu nhiên tới khi có người thắng (219 327 nước); hai cách cho cùng kết quả ở mọi ván.

| Cách kiểm | Tổng thời gian (ms) | Mỗi nước (ns) |
| --- | --- | --- |
| Chỉ quanh ô vừa đánh (đang dùng) | 21.3 | 97 |
| Quét lại cả bàn 225 ô | 849.5 | 3873 |

**Kết luận:** quét cả bàn chậm hơn 40 lần (28–44 lần qua bốn lần chạy). Giữ cách đang dùng. Phép kiểm này chạy
trong khoá `synchronized` của `VanCo`, nên càng nhanh thì luồng của đối thủ càng ít phải chờ.

## 2. Hàng chờ ghép cặp: `ArrayBlockingQueue` hay `LinkedBlockingQueue`

8 luồng cùng xếp hàng (mỗi luồng 50 000 người), một luồng lấy từng cặp, sức chứa 50 như `MayChu`, tổng 200 000 cặp.

| Hàng chờ | Thời gian (ms) | Cặp mỗi giây |
| --- | --- | --- |
| `ArrayBlockingQueue` (đang dùng) | 409.6 | 488 325 |
| `LinkedBlockingQueue` | 145.7 | 1 372 618 |

**Kết luận:** `LinkedBlockingQueue` nhanh hơn 1.2–2.8 lần khi nhiều luồng tranh nhau, vì nó dùng hai khoá riêng
cho đầu và cuối hàng, còn `ArrayBlockingQueue` dùng chung một khoá. Nhóm vẫn giữ `ArrayBlockingQueue` vì:

- Máy chủ nhận tối đa 50 khách, mỗi người gõ `GHEP` vài lần; cả hai loại đều dư hàng trăm nghìn lần so với nhu cầu.
- `ArrayBlockingQueue` bắt buộc khai sức chứa và cấp bộ nhớ một lần, nên trường hợp biên "hàng chờ đầy" luôn có giới hạn rõ.

Nếu sau này máy chủ phục vụ hàng nghìn khách ghép cặp liên tục thì nên đổi sang `LinkedBlockingQueue`.

## 3. Máy chủ thật: nhiều cặp chơi cùng lúc so với chơi lần lượt

Mở máy chủ thật trên cổng tự chọn. Mỗi cặp là hai người máy nối socket, ghép cặp rồi chơi một ván 9 nước (X thắng).
Cột "lần lượt" = số cặp × thời gian của một cặp chơi một mình.

| Số cặp | Cùng lúc (ms) | Lần lượt (ms) | Nhanh hơn | Ván mỗi giây |
| --- | --- | --- | --- | --- |
| 1 | 7.0 | 7.0 | 1.0 lần | 141 |
| 8 | 42.0 | 56.4 | 1.3 lần | 190 |
| 24 | 77.8 | 169.2 | 2.2 lần | 308 |

**Kết luận:** mô hình mỗi khách một luồng trong bể luồng cho 24 cặp chơi cùng lúc xong nhanh hơn 2.1–3.5 lần so với
phục vụ lần lượt (qua bốn lần chạy), và mọi ván đều chơi tới khi kết thúc. Mức tăng không tới 24 lần vì mọi cặp vẫn
đi qua một luồng ghép cặp duy nhất, và phần lớn thời gian của ván ngắn như vậy là mở kết nối và tạo luồng người máy.
24 cặp là mức gần trần: bể luồng của `MayChu` có 50 luồng, tức tối đa 25 cặp.
