package vn.dau.caro.mang;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import vn.dau.caro.model.KetQua;
import vn.dau.caro.model.MaLoi;
import vn.dau.caro.model.NuocDi;
import vn.dau.caro.model.QuanCo;
import vn.dau.caro.model.TrangThaiVan;

// F08: giao thức văn bản.
class GiaoThucTest {

    private static MaLoi maLoi(String dong) {
        return switch (GiaoThuc.phanTich(dong)) {
            case KetQua.ThatBai<Lenh> f -> f.ma();
            case KetQua.ThanhCong<Lenh> t -> throw new AssertionError("le ra phai sai: " + t.giaTri());
        };
    }

    @Test
    void phanTichCacLenhHopLe() {
        assertEquals(KetQua.thanhCong(new Lenh.DatTen("An_01")), GiaoThuc.phanTich("TEN An_01"));
        assertEquals(KetQua.thanhCong(new Lenh.Ghep()), GiaoThuc.phanTich("GHEP"));
        assertEquals(KetQua.thanhCong(new Lenh.Danh(7, 8)), GiaoThuc.phanTich("DANH 7 8"));
        assertEquals(KetQua.thanhCong(new Lenh.ChoiLai()), GiaoThuc.phanTich("CHOILAI"));
        assertEquals(KetQua.thanhCong(new Lenh.XemLichSu()), GiaoThuc.phanTich("LICHSU"));
        assertEquals(KetQua.thanhCong(new Lenh.DanhSachVan()), GiaoThuc.phanTich("DSVAN"));
        assertEquals(KetQua.thanhCong(new Lenh.XemVan(3)), GiaoThuc.phanTich("XEM 3"));
        assertEquals(KetQua.thanhCong(new Lenh.Thoat()), GiaoThuc.phanTich("THOAT"));
    }

    @Test
    void khongPhanBietHoaThuongVaBoKhoangTrangThua() {
        assertEquals(KetQua.thanhCong(new Lenh.Danh(7, 8)), GiaoThuc.phanTich("  danh   7    8  "));
        assertEquals(KetQua.thanhCong(new Lenh.Danh(0, 14)), GiaoThuc.phanTich("d 0 14"));
        assertEquals(KetQua.thanhCong(new Lenh.Ghep()), GiaoThuc.phanTich("Ghep"));
    }

    @Test
    void toaDoNgoaiBanVanPhanTichDuocDeNghiepVuTuChoi() {
        assertEquals(KetQua.thanhCong(new Lenh.Danh(-1, 99)), GiaoThuc.phanTich("DANH -1 99"));
    }

    @Test
    void dongRongHoacNullLaSaiCuPhap() {
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi(""));
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi("    "));
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi(null));
    }

    @Test
    void lenhLaLaSaiCuPhap() {
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi("NHAY 1 2"));
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi("DANH7 8"));
    }

    @Test
    void danhThieuThuaHoacSaiKieuThamSo() {
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi("DANH"));
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi("DANH 7"));
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi("DANH 7 8 9"));
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi("DANH a b"));
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi("DANH 7.5 8"));
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi("DANH 99999999999 1"));
    }

    @Test
    void lenhKhongThamSoMaCoThamSoLaSai() {
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi("GHEP ngay"));
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi("THOAT 1"));
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi("XEM"));
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi("XEM abc"));
    }

    @Test
    void tenKhongHopLe() {
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi("TEN"));
        assertEquals(MaLoi.SAI_CU_PHAP, maLoi("TEN Nguyen Van A"));
        assertEquals(MaLoi.TEN_KHONG_HOP_LE, maLoi("TEN a@b"));
        assertEquals(MaLoi.TEN_KHONG_HOP_LE, maLoi("TEN " + "a".repeat(21)));
    }

    @Test
    void dongMayChuGuiDungDinhDang() {
        NuocDi n = new NuocDi(3, QuanCo.O, 7, 8);
        assertEquals("NUOC 3 O 7 8", GiaoThuc.nuoc(n));
        assertEquals("LS 3 O 7 8", GiaoThuc.lichSu(n));
        assertEquals("BATDAU 2 X Binh", GiaoThuc.batDau(2, QuanCo.X, "Binh"));
        assertEquals("LUOT O", GiaoThuc.luot(QuanCo.O));
        assertEquals("KETTHUC X_THANG", GiaoThuc.ketThuc(TrangThaiVan.X_THANG));
        assertEquals("LOI SAI_LUOT chua toi luot", GiaoThuc.loi(MaLoi.SAI_LUOT, "chua toi luot"));
        assertEquals("HETLS 5", GiaoThuc.hetLichSu(5));
    }

    @Test
    void docLaiDongNuocDiOPhiaKhach() {
        assertEquals(Optional.of(new NuocDi(3, QuanCo.O, 7, 8)),
                GiaoThuc.docNuoc("NUOC 3 O 7 8".split(" ")));
        assertEquals(Optional.empty(), GiaoThuc.docNuoc("NUOC 3 O 7".split(" ")));
        assertEquals(Optional.empty(), GiaoThuc.docNuoc("NUOC 3 Z 7 8".split(" ")));
        assertEquals(Optional.empty(), GiaoThuc.docNuoc("NUOC 0 X 7 8".split(" ")));
        assertEquals(Optional.empty(), GiaoThuc.docNuoc("NUOC x X 7 8".split(" ")));
    }
}
