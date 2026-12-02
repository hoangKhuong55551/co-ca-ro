package vn.dau.caro.model;

// F04: enum trạng thái ván (kỹ thuật bắt buộc của đề), mỗi hằng mang mô tả và cờ kết thúc.
public enum TrangThaiVan {
    DANG_CHOI("van dang choi", false),
    X_THANG("X thang", true),
    O_THANG("O thang", true),
    HOA("hoa, ban da day", true);

    private final String moTa;
    private final boolean ketThuc;

    TrangThaiVan(String moTa, boolean ketThuc) {
        this.moTa = moTa;
        this.ketThuc = ketThuc;
    }

    public String moTa() {
        return moTa;
    }

    public boolean daKetThuc() {
        return ketThuc;
    }

    public static TrangThaiVan thangCua(QuanCo quan) {
        return quan == QuanCo.X ? X_THANG : O_THANG;
    }
}
