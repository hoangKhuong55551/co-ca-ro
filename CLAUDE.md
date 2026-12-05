# CLAUDE.md

## Dự án

- **Đề 36 "Cờ caro hai người qua mạng"** của bài tập lớn AJP201 (đề gốc: `../detai36.png`).
  Bảng chức năng: `docs/danh-sach-chuc-nang.md`. Sơ đồ: `docs/so-do/`.
- **Cấu trúc package** (gốc `vn.dau.caro`), phụ thuộc chỉ đi từ trên xuống:
  - `giaodien`: máy khách đồ hoạ Swing (`MayKhachDoHoa`, `TrangThaiKhach`) và dòng lệnh (`MayKhach`, `ManHinh`)
  - `mang`: giao thức văn bản, máy chủ socket đa luồng, điều phối ván (`GiaoThuc`, `Lenh`, `MayChu`, `XuLyKhach`, `PhienVan`, `KenhGui`)
  - `nghiepvu`: luật ván và ghép cặp (`VanCo`, `PhongGhepCap`). **Không được import `mang` hay `giaodien`.**
  - `model`: dữ liệu (`BanCo`, `QuanCo`, `TrangThaiVan`, `NuocDi`, `KetQua`, `MaLoi`)
- **Cách diễn đạt thất bại dùng chung:** `sealed interface KetQua<T>` (`ThanhCong`, `ThatBai` kèm `MaLoi`).
  Mọi phép nghiệp vụ trả về kiểu này; không ném ngoại lệ cho lỗi do người chơi gây ra.
- **Java 21** (`--release 21`), không thêm thư viện nào ngoài JUnit 5 trong `lib/`.
- Chỉ dùng kỹ thuật có trong slide các chương đã học (`../chuong-01-slide.pdf` … `../chuong-06-slide.pdf`).
  Ngoại lệ duy nhất: Swing trong `MayKhachDoHoa` (nhóm tự thêm giao diện đồ hoạ, slide không dạy).
- Đóng tệp, socket, luồng bằng try-with-resources; không dùng biến toàn cục.
- Thứ tự giành khoá: khoá `this` của `XuLyKhach` → khoá của `PhienVan` → `khoaGui`. Không giành ngược lại.
  Khi đang giữ `khoaGui` chỉ được ghi socket hoặc `xepHang` vào hàng chờ, không gọi sang `PhienVan` hay `MayChu.roiVan`.
- Mỗi lần chỉ làm một chức năng trong bảng; viết test trước; **không sửa test cho xanh**.
- Toạ độ hàng, cột đánh số từ 0 đến 14 ở mọi nơi. Chuỗi gửi qua mạng và in ra màn hình viết không dấu.
- Trả lời bằng tiếng Việt.

## Lệnh (chạy trong thư mục dự án, lấy từ README.md)

```powershell
# Biên dịch
javac --release 21 -encoding UTF-8 -d bin (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName })

# Chạy máy chủ và máy khách
java -cp bin vn.dau.caro.mang.MayChu
java -cp bin vn.dau.caro.giaodien.MayKhach

# Toàn bộ kiểm thử (dòng cuối phải là TONG KET: DAT)
.\kiemthu.bat
```
