package vn.dau.caro.mang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import vn.dau.caro.model.QuanCo;

// F09, F11, F12: điều phối ván, kiểm bằng kênh giả (không mở socket).
class PhienVanTest {

    // Kênh giả: gom mọi dòng nhận được vào danh sách.
    private static class KenhGia implements KenhGui {
        final List<String> dong = new ArrayList<>();

        @Override
        public void gui(String d) {
            dong.add(d);
        }

        String cuoi() {
            return dong.get(dong.size() - 1);
        }
    }

    private KenhGia x;
    private KenhGia o;
    private PhienVan phien;

    @BeforeEach
    void taoPhien() {
        x = new KenhGia();
        o = new KenhGia();
        phien = new PhienVan(1, "An", "Binh", x, o);
        phien.batDau();
    }

    // X thắng bằng hàng 0, O đánh hàng 1.
    private void choiToiKhiXThang() {
        for (int c = 0; c < 4; c++) {
            phien.danh(QuanCo.X, 0, c, x);
            phien.danh(QuanCo.O, 1, c, o);
        }
        phien.danh(QuanCo.X, 0, 4, x);
    }

    @Test
    void batDauBaoQuanCuaTungBenVaLuotDauTien() {
        assertEquals(List.of("BATDAU 1 X Binh", "LUOT X"), x.dong);
        assertEquals(List.of("BATDAU 1 O An", "LUOT X"), o.dong);
    }

    @Test
    void nuocHopLeDuocPhatChoCaHaiBenKemLuotKe() {
        phien.danh(QuanCo.X, 7, 7, x);
        assertEquals(List.of("NUOC 1 X 7 7", "LUOT O"), x.dong.subList(2, 4));
        assertEquals(List.of("NUOC 1 X 7 7", "LUOT O"), o.dong.subList(2, 4));
    }

    @Test
    void nuocSaiChiNguoiGuiNhanLoi() {
        phien.danh(QuanCo.O, 7, 7, o);
        assertTrue(o.cuoi().startsWith("LOI SAI_LUOT"));
        assertEquals(2, x.dong.size());

        phien.danh(QuanCo.X, 20, 20, x);
        assertTrue(x.cuoi().startsWith("LOI NGOAI_BAN"));

        phien.danh(QuanCo.X, 7, 7, x);
        int truoc = x.dong.size();
        phien.danh(QuanCo.O, 7, 7, o);
        assertTrue(o.cuoi().startsWith("LOI O_DA_CO_QUAN"));
        assertEquals(truoc, x.dong.size());
    }

    @Test
    void hetVanBaoChoCaHaiBen() {
        choiToiKhiXThang();
        assertEquals("KETTHUC X_THANG", x.cuoi());
        assertEquals("KETTHUC X_THANG", o.cuoi());
        assertTrue(phien.daKetThuc());

        phien.danh(QuanCo.O, 9, 9, o);
        assertTrue(o.cuoi().startsWith("LOI VAN_DA_KET_THUC"));
    }

    @Test
    void nguoiXemVaoGiuaChungNhanLichSuRoiNhanNuocMoi() {
        phien.danh(QuanCo.X, 7, 7, x);
        phien.danh(QuanCo.O, 7, 8, o);
        KenhGia xem = new KenhGia();
        phien.themNguoiXem(xem);
        assertEquals(List.of("XEMVAN 1 An Binh", "LS 1 X 7 7", "LS 2 O 7 8", "HETLS 2", "LUOT X"), xem.dong);

        phien.danh(QuanCo.X, 6, 6, x);
        assertEquals(List.of("NUOC 3 X 6 6", "LUOT O"), xem.dong.subList(5, 7));
    }

    @Test
    void nguoiXemRoiDiKhongNhanNuaVaVanVanTiepTuc() {
        KenhGia xem = new KenhGia();
        phien.themNguoiXem(xem);
        phien.boNguoiXem(xem);
        int truoc = xem.dong.size();
        phien.danh(QuanCo.X, 7, 7, x);
        assertEquals(truoc, xem.dong.size());
        assertEquals("LUOT O", o.cuoi());
    }

    @Test
    void nguoiXemVaoVanDaHetNhanKetQua() {
        choiToiKhiXThang();
        KenhGia xem = new KenhGia();
        phien.themNguoiXem(xem);
        assertEquals("HETLS 9", xem.dong.get(xem.dong.size() - 2));
        assertEquals("KETTHUC X_THANG", xem.cuoi());
    }

    @Test
    void xemLichSuGuiDuCacNuocTheoThuTu() {
        phien.danh(QuanCo.X, 7, 7, x);
        phien.danh(QuanCo.O, 7, 8, o);
        int truoc = o.dong.size();
        phien.guiLichSu(o);
        assertEquals(List.of("LS 1 X 7 7", "LS 2 O 7 8", "HETLS 2"), o.dong.subList(truoc, o.dong.size()));
    }

    @Test
    void choiLaiKhiVanChuaHetBiTuChoi() {
        phien.yeuCauChoiLai(QuanCo.X, x);
        assertTrue(x.cuoi().startsWith("LOI VAN_CHUA_KET_THUC"));
    }

    @Test
    void choiLaiCanCaHaiBenDongY() {
        choiToiKhiXThang();
        phien.yeuCauChoiLai(QuanCo.X, x);
        assertTrue(o.cuoi().startsWith("TIN An muon choi lai"));
        assertTrue(phien.daKetThuc());

        // Cùng một bên gõ hai lần vẫn chưa đủ.
        phien.yeuCauChoiLai(QuanCo.X, x);
        assertTrue(phien.daKetThuc());

        phien.yeuCauChoiLai(QuanCo.O, o);
        assertFalse(phien.daKetThuc());
        assertEquals(List.of("VANMOI", "LUOT X"), x.dong.subList(x.dong.size() - 2, x.dong.size()));
        assertEquals(List.of("VANMOI", "LUOT X"), o.dong.subList(o.dong.size() - 2, o.dong.size()));

        phien.danh(QuanCo.X, 0, 0, x);
        assertEquals("LUOT O", x.cuoi());
    }

    @Test
    void doiThuRoiGiuaVanThiBenConLaiThang() {
        phien.danh(QuanCo.X, 7, 7, x);
        int truocCuaX = x.dong.size();
        assertFalse(phien.nguoiChoiRoi(QuanCo.X));
        assertEquals(List.of("TIN An da roi van", "KETTHUC O_THANG"), o.dong.subList(o.dong.size() - 2, o.dong.size()));
        assertEquals(truocCuaX, x.dong.size(), "nguoi da roi khong nhan them dong nao");
        assertTrue(phien.daKetThuc());
    }

    @Test
    void doiThuDaRoiThiKhongChoiLaiDuoc() {
        choiToiKhiXThang();
        phien.nguoiChoiRoi(QuanCo.O);
        assertEquals("TIN Binh da roi van", x.cuoi());
        phien.yeuCauChoiLai(QuanCo.X, x);
        assertTrue(x.cuoi().startsWith("LOI DOI_THU_DA_ROI"));
    }

    @Test
    void caHaiRoiThiPhienCoTheXoa() {
        assertFalse(phien.nguoiChoiRoi(QuanCo.X));
        assertTrue(phien.nguoiChoiRoi(QuanCo.O));
    }

    @Test
    void moTaVanChoLenhDsvan() {
        phien.danh(QuanCo.X, 7, 7, x);
        assertEquals("VAN 1 An Binh DANG_CHOI 1", phien.moTa());
    }

    @Test
    void doiThuRotMangTruocKhiBatDauThiBaoHetVanNgay() {
        KenhGia a = new KenhGia();
        KenhGia b = new KenhGia();
        PhienVan p = new PhienVan(2, "An", "Binh", a, b);
        p.nguoiChoiRoi(QuanCo.O);
        assertTrue(a.dong.isEmpty());
        p.batDau();
        assertEquals(List.of("BATDAU 2 X Binh", "TIN doi thu da roi van", "KETTHUC X_THANG"), a.dong);
    }
}
