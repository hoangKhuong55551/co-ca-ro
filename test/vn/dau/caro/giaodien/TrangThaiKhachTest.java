package vn.dau.caro.giaodien;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import vn.dau.caro.model.NuocDi;
import vn.dau.caro.model.QuanCo;
import vn.dau.caro.model.TrangThaiVan;

// F15: trạng thái phía máy khách đồ hoạ.
class TrangThaiKhachTest {

    private static TrangThaiKhach sauKhi(String... cacDong) {
        TrangThaiKhach t = new TrangThaiKhach();
        t.datTen("An");
        for (String d : cacDong) {
            t.nhan(d);
        }
        return t;
    }

    @Test
    void moiKetNoiThiChuaVaoVan() {
        TrangThaiKhach t = sauKhi("CHAO Khach1");
        assertEquals(TrangThaiKhach.GiaiDoan.CHUA_VAO_VAN, t.giaiDoan());
        assertFalse(t.toiLuotToi());
    }

    @Test
    void tenTuDatKhongBiTenTamCuaMayChuGhiDe() {
        TrangThaiKhach t = sauKhi("CHAO Khach7", "BATDAU 1 X Binh");
        assertEquals("An", t.tenX());

        TrangThaiKhach chuaDatTen = new TrangThaiKhach();
        chuaDatTen.nhan("CHAO Khach7");
        chuaDatTen.nhan("BATDAU 1 O Binh");
        assertEquals("Khach7", chuaDatTen.tenO());
    }

    @Test
    void choGhepRoiBatDauVan() {
        TrangThaiKhach t = sauKhi("CHO");
        assertEquals(TrangThaiKhach.GiaiDoan.DANG_CHO, t.giaiDoan());

        t.nhan("BATDAU 3 X Binh");
        t.nhan("LUOT X");
        assertEquals(TrangThaiKhach.GiaiDoan.TRONG_VAN, t.giaiDoan());
        assertEquals(Optional.of(QuanCo.X), t.quanCuaToi());
        assertEquals("An", t.tenX());
        assertEquals("Binh", t.tenO());
        assertTrue(t.toiLuotToi());
        assertEquals("Tới lượt bạn (X)", t.moTa());
    }

    @Test
    void camOThiChoDoiThuDanhTruoc() {
        TrangThaiKhach t = sauKhi("BATDAU 1 O Binh", "LUOT X");
        assertEquals("Binh", t.tenX());
        assertEquals("An", t.tenO());
        assertFalse(t.toiLuotToi());
        assertEquals("Chờ Binh đánh (X)", t.moTa());
    }

    @Test
    void nuocDiVaoBanVaLichSu() {
        TrangThaiKhach t = sauKhi("BATDAU 1 X Binh", "LUOT X", "NUOC 1 X 7 7", "LUOT O");
        assertEquals(Optional.of(QuanCo.X), t.ban().quanTai(7, 7));
        assertEquals(List.of(new NuocDi(1, QuanCo.X, 7, 7)), t.cacNuoc());
        assertEquals(Optional.of(new NuocDi(1, QuanCo.X, 7, 7)), t.nuocCuoi());
        assertFalse(t.toiLuotToi());
    }

    @Test
    void lichSuGuiLaiKhongLamTrungNuoc() {
        TrangThaiKhach t = sauKhi("BATDAU 1 X Binh", "NUOC 1 X 7 7", "LS 1 X 7 7", "HETLS 1");
        assertEquals(1, t.cacNuoc().size());
    }

    @Test
    void thangThuaHoaHienDungTheoQuanCuaMinh() {
        assertEquals("Bạn thắng!", sauKhi("BATDAU 1 X Binh", "KETTHUC X_THANG").moTa());
        assertEquals("Bạn thua", sauKhi("BATDAU 1 X Binh", "KETTHUC O_THANG").moTa());
        assertEquals("Hoà: bàn đã đầy", sauKhi("BATDAU 1 X Binh", "KETTHUC HOA").moTa());
    }

    @Test
    void hetVanThiKhongAiDuocDanh() {
        TrangThaiKhach t = sauKhi("BATDAU 1 X Binh", "LUOT X", "KETTHUC O_THANG");
        assertEquals(TrangThaiKhach.GiaiDoan.HET_VAN, t.giaiDoan());
        assertEquals(Optional.of(TrangThaiVan.O_THANG), t.ketQua());
        assertFalse(t.toiLuotToi());
    }

    @Test
    void vanMoiXoaBanVaLichSu() {
        TrangThaiKhach t = sauKhi("BATDAU 1 X Binh", "NUOC 1 X 7 7", "KETTHUC X_THANG", "VANMOI", "LUOT X");
        assertTrue(t.cacNuoc().isEmpty());
        assertTrue(t.ban().oTrong(7, 7));
        assertEquals(TrangThaiKhach.GiaiDoan.TRONG_VAN, t.giaiDoan());
        assertTrue(t.toiLuotToi());
    }

    @Test
    void nguoiXemNhanLichSuVaKhongBaoGioToiLuot() {
        TrangThaiKhach t = sauKhi("XEMVAN 2 Binh Cuong", "LS 1 X 7 7", "LS 2 O 7 8", "HETLS 2", "LUOT X");
        assertTrue(t.dangXem());
        assertEquals(2, t.cacNuoc().size());
        assertFalse(t.toiLuotToi());
        assertEquals("Đang xem ván #2 · lượt của X (Binh)", t.moTa());

        t.nhan("NUOC 3 X 6 6");
        t.nhan("KETTHUC X_THANG");
        assertEquals("X (Binh) thắng", t.moTa());
    }

    @Test
    void danhSachVanChiDoiKhiNhanDuHetds() {
        TrangThaiKhach t = sauKhi("VAN 1 An Binh DANG_CHOI 4", "VAN 2 Cuong Dung X_THANG 9");
        assertTrue(t.cacVan().isEmpty());
        t.nhan("HETDS 2");
        assertEquals(List.of(
                new TrangThaiKhach.VanDangCo(1, "An", "Binh", "DANG_CHOI", 4),
                new TrangThaiKhach.VanDangCo(2, "Cuong", "Dung", "X_THANG", 9)), t.cacVan());

        t.nhan("HETDS 0");
        assertTrue(t.cacVan().isEmpty());
    }

    @Test
    void loiVaTinHienThanhThongBao() {
        TrangThaiKhach t = sauKhi("BATDAU 1 X Binh", "LOI SAI_LUOT chua toi luot cua ban");
        assertEquals("Chưa tới lượt của bạn", t.thongBao());
        assertTrue(t.thongBaoLaLoi());
        t.nhan("LOI MA_LA loi moi cua may chu");
        assertEquals("loi moi cua may chu", t.thongBao());
        t.nhan("TIN Binh da roi van");
        assertEquals("Binh da roi van", t.thongBao());
        assertFalse(t.thongBaoLaLoi());
    }

    @Test
    void dongLaHoacHongBiBoQua() {
        TrangThaiKhach t = sauKhi("BATDAU 1 X Binh", "LUOT X", "XYZ 1 2", "NUOC hong", "VAN 1 thieu", "");
        assertTrue(t.cacNuoc().isEmpty());
        assertTrue(t.toiLuotToi());
    }

    @Test
    void matKetNoiThiVeTrangThaiBanDau() {
        TrangThaiKhach t = sauKhi("BATDAU 1 X Binh", "LUOT X");
        t.matKetNoi();
        assertEquals(TrangThaiKhach.GiaiDoan.CHUA_VAO_VAN, t.giaiDoan());
        assertFalse(t.toiLuotToi());
    }
}
