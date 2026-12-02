package vn.dau.caro.mang;

// F08: các lệnh máy khách gửi lên, sau khi đã phân tích từ một dòng văn bản.
// sealed để switch ở XuLyKhach phải xử lý đủ mọi lệnh, thiếu thì lỗi biên dịch.
public sealed interface Lenh {
    record DatTen(String ten) implements Lenh { }
    record Ghep() implements Lenh { }
    record Danh(int hang, int cot) implements Lenh { }
    record ChoiLai() implements Lenh { }
    record XemLichSu() implements Lenh { }
    record DanhSachVan() implements Lenh { }
    record XemVan(int maVan) implements Lenh { }
    record Thoat() implements Lenh { }
}
