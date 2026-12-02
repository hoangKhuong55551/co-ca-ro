package vn.dau.caro.mang;

import java.util.Optional;

import vn.dau.caro.model.KetQua;
import vn.dau.caro.model.MaLoi;
import vn.dau.caro.model.NuocDi;
import vn.dau.caro.model.QuanCo;
import vn.dau.caro.model.TrangThaiVan;

// F08: giao thức văn bản, mỗi thông điệp một dòng, các phần cách nhau bằng dấu cách.
//
// Khách gửi:  TEN <ten> | GHEP | DANH <hang> <cot> | CHOILAI | LICHSU | DSVAN | XEM <maVan> | THOAT
// Chủ gửi:    CHAO <ten> | CHO | BATDAU <maVan> <quan> <tenDoiThu> | XEMVAN <maVan> <tenX> <tenO>
//             NUOC <stt> <quan> <hang> <cot> | LUOT <quan> | KETTHUC <trangThai> | VANMOI
//             LS <stt> <quan> <hang> <cot> | HETLS <soNuoc> | VAN <ma> <tenX> <tenO> <trangThai> <soNuoc>
//             HETDS <soVan> | LOI <maLoi> <mo ta> | TIN <noi dung> | TAMBIET
public final class GiaoThuc {
    public static final int CONG_MAC_DINH = 5000;

    public static final String CHAO = "CHAO";
    public static final String CHO = "CHO";
    public static final String BATDAU = "BATDAU";
    public static final String XEMVAN = "XEMVAN";
    public static final String NUOC = "NUOC";
    public static final String LUOT = "LUOT";
    public static final String KETTHUC = "KETTHUC";
    public static final String VANMOI = "VANMOI";
    public static final String LS = "LS";
    public static final String HETLS = "HETLS";
    public static final String HETDS = "HETDS";
    public static final String VAN = "VAN";
    public static final String LOI = "LOI";
    public static final String TIN = "TIN";
    public static final String TAMBIET = "TAMBIET";

    private static final String MAU_TEN = "[A-Za-z0-9_]{1,20}";

    private GiaoThuc() { }

    /** Phân tích một dòng khách gửi lên. Dòng sai trả về ThatBai, không ném ngoại lệ. */
    public static KetQua<Lenh> phanTich(String dong) {
        if (dong == null || dong.isBlank()) {
            return KetQua.thatBai(MaLoi.SAI_CU_PHAP, "lenh rong");
        }
        String[] p = dong.strip().split("\\s+");
        return switch (p[0].toUpperCase()) {
            case "TEN" -> {
                if (p.length != 2) yield saiCuPhap("TEN <ten>");
                if (!p[1].matches(MAU_TEN)) yield KetQua.thatBai(MaLoi.TEN_KHONG_HOP_LE);
                yield KetQua.thanhCong(new Lenh.DatTen(p[1]));
            }
            case "GHEP" -> khongThamSo(p, new Lenh.Ghep());
            case "DANH", "D" -> {
                if (p.length != 3) yield saiCuPhap("DANH <hang> <cot>");
                Optional<Integer> hang = soNguyen(p[1]);
                Optional<Integer> cot = soNguyen(p[2]);
                if (hang.isEmpty() || cot.isEmpty()) yield saiCuPhap("DANH <hang> <cot>, hang va cot la so nguyen");
                yield KetQua.thanhCong(new Lenh.Danh(hang.get(), cot.get()));
            }
            case "CHOILAI" -> khongThamSo(p, new Lenh.ChoiLai());
            case "LICHSU" -> khongThamSo(p, new Lenh.XemLichSu());
            case "DSVAN" -> khongThamSo(p, new Lenh.DanhSachVan());
            case "XEM" -> {
                if (p.length != 2) yield saiCuPhap("XEM <maVan>");
                Optional<Integer> ma = soNguyen(p[1]);
                if (ma.isEmpty()) yield saiCuPhap("XEM <maVan>, maVan la so nguyen");
                yield KetQua.thanhCong(new Lenh.XemVan(ma.get()));
            }
            case "THOAT" -> khongThamSo(p, new Lenh.Thoat());
            default -> KetQua.thatBai(MaLoi.SAI_CU_PHAP, "khong biet lenh " + p[0]);
        };
    }

    private static KetQua<Lenh> khongThamSo(String[] p, Lenh lenh) {
        return p.length == 1 ? KetQua.thanhCong(lenh) : saiCuPhap(p[0].toUpperCase() + " khong co tham so");
    }

    private static KetQua<Lenh> saiCuPhap(String cachDung) {
        return KetQua.thatBai(MaLoi.SAI_CU_PHAP, "cach dung: " + cachDung);
    }

    /** Đọc số nguyên; chữ, số quá lớn hay rỗng đều trả về Optional rỗng. */
    public static Optional<Integer> soNguyen(String chu) {
        try {
            return Optional.of(Integer.parseInt(chu));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    // ----- Các dòng máy chủ gửi xuống -----

    public static String chao(String ten) {
        return CHAO + " " + ten;
    }

    public static String batDau(int maVan, QuanCo quan, String tenDoiThu) {
        return BATDAU + " " + maVan + " " + quan + " " + tenDoiThu;
    }

    public static String xemVan(int maVan, String tenX, String tenO) {
        return XEMVAN + " " + maVan + " " + tenX + " " + tenO;
    }

    public static String nuoc(NuocDi n) {
        return NUOC + " " + toaDo(n);
    }

    public static String lichSu(NuocDi n) {
        return LS + " " + toaDo(n);
    }

    private static String toaDo(NuocDi n) {
        return n.stt() + " " + n.quan() + " " + n.hang() + " " + n.cot();
    }

    public static String hetLichSu(int soNuoc) {
        return HETLS + " " + soNuoc;
    }

    public static String hetDanhSach(int soVan) {
        return HETDS + " " + soVan;
    }

    public static String luot(QuanCo quan) {
        return LUOT + " " + quan;
    }

    public static String ketThuc(TrangThaiVan trangThai) {
        return KETTHUC + " " + trangThai;
    }

    public static String loi(MaLoi ma, String lyDo) {
        return LOI + " " + ma + " " + lyDo;
    }

    public static String tin(String noiDung) {
        return TIN + " " + noiDung;
    }

    /** Đọc lại phần "<stt> <quan> <hang> <cot>" của dòng NUOC hoặc LS ở phía máy khách. */
    public static Optional<NuocDi> docNuoc(String[] p) {
        if (p.length != 5) return Optional.empty();
        Optional<Integer> stt = soNguyen(p[1]);
        Optional<QuanCo> quan = QuanCo.tu(p[2]);
        Optional<Integer> hang = soNguyen(p[3]);
        Optional<Integer> cot = soNguyen(p[4]);
        if (stt.isEmpty() || quan.isEmpty() || hang.isEmpty() || cot.isEmpty() || stt.get() < 1) {
            return Optional.empty();
        }
        return Optional.of(new NuocDi(stt.get(), quan.get(), hang.get(), cot.get()));
    }
}
