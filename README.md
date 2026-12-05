# Đề 36: Cờ caro hai người qua mạng (AJP201)

Máy chủ ghép cặp và điều phối ván cờ caro 15×15 qua socket TCP. Nhiều cặp chơi đồng thời, ghép cặp bằng
`BlockingQueue`, giao thức văn bản, có chơi lại và người xem theo thời gian thực.

- Bảng chức năng: [docs/danh-sach-chuc-nang.md](docs/danh-sach-chuc-nang.md)
- Sơ đồ: [docs/so-do/](docs/so-do/)
- Kết quả kiểm thử gần nhất: [docs/ket-qua-kiem-thu.txt](docs/ket-qua-kiem-thu.txt)

## Yêu cầu

- JDK 21 trở lên (mã nguồn biên dịch với `--release 21`).
- Không dùng thư viện nào ngoài JUnit 5 (đã có sẵn trong `lib/`). Giao diện đồ hoạ dùng Swing có sẵn trong JDK.

## Cây thư mục

```
duanjava/
├── src/vn/dau/caro/
│   ├── model/        QuanCo, TrangThaiVan, NuocDi, BanCo, KetQua, MaLoi
│   ├── nghiepvu/     VanCo, PhongGhepCap           (không phụ thuộc mạng, giao diện)
│   ├── mang/         GiaoThuc, Lenh, KenhGui, PhienVan, XuLyKhach, MayChu
│   └── giaodien/     MayKhachDoHoa, TrangThaiKhach (đồ hoạ); MayKhach, ManHinh (dòng lệnh)
├── test/vn/dau/caro/ các lớp test JUnit 5, cùng cấu trúc package với src
├── lib/              junit-platform-console-standalone-1.11.4.jar
├── docs/             bảng chức năng, sơ đồ, kết quả kiểm thử, bảng so sánh có số đo
├── .vscode/          cấu hình để mở và chạy bằng Visual Studio Code
├── choi.bat          bấm đúp để chơi thử: mở máy chủ và hai cửa sổ đồ hoạ
├── kiemthu.bat       một lệnh biên dịch lại và chạy toàn bộ kiểm thử
├── sosanh.bat        chạy các phép so sánh có số đo
└── README.md
```

## Chơi nhanh bằng giao diện đồ hoạ

Bấm đúp `choi.bat` (hoặc gõ `.\choi.bat`). Tệp này biên dịch lại mã nguồn, mở một cửa sổ máy chủ và hai cửa sổ
người chơi tên An và Binh đã kết nối sẵn. Ở mỗi cửa sổ bấm **Ghép cặp**, rồi **bấm chuột vào ô** để đánh.

- Dòng chữ lớn phía trên cho biết đang tới lượt ai, hoặc ai thắng. Ô vừa đánh được tô vàng.
- **Chơi lại**: bấm sau khi hết ván; cả hai cùng bấm thì ván mới bắt đầu.
- **Xem ván**: ở khung "Các ván đang có" chọn một ván rồi bấm **Xem ván đã chọn**.
- Chơi giữa hai máy: máy kia chạy `javaw -cp bin vn.dau.caro.giaodien.MayKhachDoHoa <IP máy chủ> 5000 <tên>`,
  hoặc mở cửa sổ rồi tự nhập máy chủ, cổng, tên và bấm **Kết nối**.

Máy khách đồ hoạ và máy khách dòng lệnh dùng chung một giao thức nên chơi được với nhau.

## Biên dịch và chạy bằng dòng lệnh

Chạy các lệnh trong thư mục `duanjava` (PowerShell):

```powershell
# Biên dịch mã nguồn chính vào bin/
javac --release 21 -encoding UTF-8 -d bin (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName })

# Cửa sổ 1: máy chủ (cổng mặc định 5000, đổi cổng bằng tham số)
java -cp bin vn.dau.caro.mang.MayChu
java -cp bin vn.dau.caro.mang.MayChu 6000

# Cửa sổ 2, 3, ...: mỗi người chơi hoặc người xem một cửa sổ
java -cp bin vn.dau.caro.giaodien.MayKhachDoHoa      # đồ hoạ
java -cp bin vn.dau.caro.giaodien.MayKhach           # dòng lệnh
java -cp bin vn.dau.caro.giaodien.MayKhach 192.168.1.10 6000
```

Hai máy khác nhau trong cùng mạng nội bộ: thay `localhost` bằng IP của máy chạy máy chủ.

## Cách chơi bằng dòng lệnh

Sau khi kết nối, gõ lệnh rồi Enter (không phân biệt hoa thường):

| Lệnh | Ý nghĩa |
| --- | --- |
| `TEN <ten>` | đặt tên (chữ, số, gạch dưới, tối đa 20 ký tự) |
| `GHEP` | vào hàng chờ; đủ hai người thì ván bắt đầu, người vào trước cầm X |
| `DANH <hang> <cot>` | đánh một nước, hàng và cột từ 0 đến 14 (viết tắt `D 7 7`) |
| `LICHSU` | xem lịch sử nước đi của ván |
| `CHOILAI` | đề nghị chơi lại khi ván đã kết thúc; cả hai cùng gõ thì ván mới bắt đầu |
| `DSVAN` | liệt kê các ván đang có |
| `XEM <maVan>` | xem một ván theo thời gian thực |
| `THOAT` | ngắt kết nối (đang chơi dở thì đối thủ thắng) |

## Giao thức văn bản

Mỗi thông điệp một dòng, các phần cách nhau bằng dấu cách, mã hoá UTF-8.

| Chiều | Dòng |
| --- | --- |
| Khách → Chủ | `TEN`, `GHEP`, `DANH`, `CHOILAI`, `LICHSU`, `DSVAN`, `XEM`, `THOAT` (như bảng trên) |
| Chủ → Khách | `CHAO <ten>` · `CHO` · `BATDAU <maVan> <quan> <tenDoiThu>` · `XEMVAN <maVan> <tenX> <tenO>` |
| | `NUOC <stt> <quan> <hang> <cot>` · `LUOT <quan>` · `KETTHUC <X_THANG\|O_THANG\|HOA>` · `VANMOI` |
| | `LS <stt> <quan> <hang> <cot>` · `HETLS <soNuoc>` · `VAN <ma> <tenX> <tenO> <trangThai> <soNuoc>` |
| | `HETDS <soVan>` · `LOI <maLoi> <mo ta>` · `TIN <noi dung>` · `TAMBIET` |

## Kiểm thử

Một lệnh duy nhất: xoá `bin/`, biên dịch lại `src/` và `test/` bằng Java 21, chạy toàn bộ test JUnit 5 **năm lần**
(vì có test đa luồng và socket), in `TONG KET: DAT` hoặc `TONG KET: HONG`, trả mã thoát khác 0 nếu có phép thử hỏng,
ghi kết quả ra `docs/ket-qua-kiem-thu.txt`.

```powershell
.\kiemthu.bat
```

Chạy test bằng tay (sau khi `kiemthu.bat` đã biên dịch vào `bin/`):

```powershell
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute --class-path bin --scan-class-path
```

## So sánh có số đo

Ba lựa chọn thiết kế được đo bằng `test/vn/dau/caro/sosanh/SoSanh.java`: kiểm năm quân quanh ô vừa đánh so với quét cả bàn,
`ArrayBlockingQueue` so với `LinkedBlockingQueue`, và nhiều cặp chơi cùng lúc so với lần lượt trên máy chủ thật.
Bảng kết quả và kết luận: `docs/so-sanh-hieu-nang.md`. Chạy lại (kết quả thô ghi ra `docs/ket-qua-so-sanh.txt`):

```powershell
.\sosanh.bat
```

## Mở bằng Visual Studio Code

1. Cài extension **Extension Pack for Java** (Microsoft).
2. **File > Open Folder**, chọn thư mục `duanjava`.
3. Mở tab **Run and Debug** (`Ctrl+Shift+D`): chạy cấu hình **May chu** trước, rồi **May khach do hoa** (chạy hai lần để có hai người chơi).
4. Chạy test trong **Testing view** (biểu tượng bình thí nghiệm).

## Giới hạn đã biết

- Bể luồng cố định 50 luồng: tối đa 50 khách kết nối cùng lúc, khách thứ 51 phải chờ có người rời.
- Luật thắng là từ năm quân liên tiếp trở lên, không áp dụng luật chặn hai đầu.
- Không lưu ván ra tệp: tắt máy chủ là mất các ván đang chơi (đề không yêu cầu lưu tệp).
