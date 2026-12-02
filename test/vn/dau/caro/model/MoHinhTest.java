package vn.dau.caro.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

// F01, F04, F05 và kiểu KetQua dùng chung.
class MoHinhTest {

    @Test
    void quanCoDoiThuVaKyHieu() {
        assertEquals(QuanCo.O, QuanCo.X.doiThu());
        assertEquals(QuanCo.X, QuanCo.O.doiThu());
        assertEquals('X', QuanCo.X.kyHieu());
    }

    @Test
    void docQuanCoTuChu() {
        assertEquals(Optional.of(QuanCo.X), QuanCo.tu("x"));
        assertEquals(Optional.of(QuanCo.O), QuanCo.tu("O"));
        assertEquals(Optional.empty(), QuanCo.tu("Z"));
        assertEquals(Optional.empty(), QuanCo.tu(null));
    }

    @Test
    void trangThaiVanBietDaKetThucHayChua() {
        assertFalse(TrangThaiVan.DANG_CHOI.daKetThuc());
        assertTrue(TrangThaiVan.X_THANG.daKetThuc());
        assertTrue(TrangThaiVan.O_THANG.daKetThuc());
        assertTrue(TrangThaiVan.HOA.daKetThuc());
        assertEquals(TrangThaiVan.X_THANG, TrangThaiVan.thangCua(QuanCo.X));
        assertEquals(TrangThaiVan.O_THANG, TrangThaiVan.thangCua(QuanCo.O));
    }

    @Test
    void nuocDiTuChoiDuLieuSai() {
        assertThrows(IllegalArgumentException.class, () -> new NuocDi(0, QuanCo.X, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new NuocDi(1, null, 1, 1));
        assertEquals(new NuocDi(1, QuanCo.X, 2, 3), new NuocDi(1, QuanCo.X, 2, 3));
    }

    @Test
    void ketQuaThanhCongVaThatBai() {
        KetQua<Integer> tot = KetQua.thanhCong(5);
        KetQua<Integer> hong = KetQua.thatBai(MaLoi.SAI_LUOT);
        assertTrue(tot.laThanhCong());
        assertFalse(hong.laThanhCong());
        String moTa = switch (hong) {
            case KetQua.ThanhCong<Integer> t -> "ok " + t.giaTri();
            case KetQua.ThatBai<Integer> f -> f.ma() + ":" + f.lyDo();
        };
        assertEquals("SAI_LUOT:" + MaLoi.SAI_LUOT.moTa(), moTa);
    }
}
