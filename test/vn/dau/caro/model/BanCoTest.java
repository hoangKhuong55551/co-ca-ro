package vn.dau.caro.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

// F02, F03: bàn 15x15 và kiểm năm quân liên tiếp.
class BanCoTest {

    private static BanCo banVoi(QuanCo quan, int[][] cacO) {
        BanCo ban = new BanCo();
        for (int[] o : cacO) {
            ban.dat(o[0], o[1], quan);
        }
        return ban;
    }

    @Test
    void banMoiRongVaDungKichThuoc() {
        BanCo ban = new BanCo();
        assertEquals(15, BanCo.KICH_THUOC);
        assertEquals(0, ban.soQuan());
        assertTrue(ban.oTrong(0, 0));
        assertTrue(ban.oTrong(14, 14));
        assertFalse(ban.day());
    }

    @Test
    void oNgoaiBanKhongTrongVaKhongCoQuan() {
        BanCo ban = new BanCo();
        assertFalse(ban.trongBan(-1, 0));
        assertFalse(ban.trongBan(0, -1));
        assertFalse(ban.trongBan(15, 0));
        assertFalse(ban.trongBan(0, 15));
        assertFalse(ban.oTrong(15, 15));
        assertEquals(Optional.empty(), ban.quanTai(-1, -1));
    }

    @Test
    void datQuanRoiDocLaiDuoc() {
        BanCo ban = new BanCo();
        ban.dat(7, 8, QuanCo.X);
        assertEquals(Optional.of(QuanCo.X), ban.quanTai(7, 8));
        assertEquals(Optional.empty(), ban.quanTai(8, 7));
        assertEquals(1, ban.soQuan());
    }

    @Test
    void datVaoOCoQuanHoacNgoaiBanThiNemNgoaiLe() {
        BanCo ban = new BanCo();
        ban.dat(0, 0, QuanCo.X);
        assertThrows(IllegalArgumentException.class, () -> ban.dat(0, 0, QuanCo.O));
        assertThrows(IllegalArgumentException.class, () -> ban.dat(15, 0, QuanCo.O));
        assertThrows(IllegalArgumentException.class, () -> ban.dat(1, 1, null));
    }

    @Test
    void namQuanHangNgang() {
        BanCo ban = banVoi(QuanCo.X, new int[][] { {7, 3}, {7, 4}, {7, 5}, {7, 6}, {7, 7} });
        assertTrue(ban.coNamLienTiep(7, 5));
    }

    @Test
    void namQuanHangDoc() {
        BanCo ban = banVoi(QuanCo.O, new int[][] { {2, 9}, {3, 9}, {4, 9}, {5, 9}, {6, 9} });
        assertTrue(ban.coNamLienTiep(2, 9));
    }

    @Test
    void namQuanCheoXuoi() {
        BanCo ban = banVoi(QuanCo.X, new int[][] { {1, 1}, {2, 2}, {3, 3}, {4, 4}, {5, 5} });
        assertTrue(ban.coNamLienTiep(5, 5));
    }

    @Test
    void namQuanCheoNguoc() {
        BanCo ban = banVoi(QuanCo.X, new int[][] { {1, 9}, {2, 8}, {3, 7}, {4, 6}, {5, 5} });
        assertTrue(ban.coNamLienTiep(3, 7));
    }

    @Test
    void bonQuanChuaThang() {
        BanCo ban = banVoi(QuanCo.X, new int[][] { {7, 3}, {7, 4}, {7, 5}, {7, 6} });
        assertFalse(ban.coNamLienTiep(7, 4));
    }

    @Test
    void namQuanSatMepVaGocBan() {
        BanCo ngang = banVoi(QuanCo.X, new int[][] { {0, 10}, {0, 11}, {0, 12}, {0, 13}, {0, 14} });
        assertTrue(ngang.coNamLienTiep(0, 14));
        BanCo doc = banVoi(QuanCo.O, new int[][] { {10, 0}, {11, 0}, {12, 0}, {13, 0}, {14, 0} });
        assertTrue(doc.coNamLienTiep(14, 0));
        BanCo cheo = banVoi(QuanCo.X, new int[][] { {10, 10}, {11, 11}, {12, 12}, {13, 13}, {14, 14} });
        assertTrue(cheo.coNamLienTiep(14, 14));
    }

    @Test
    void sauQuanLienTiepVanTinhThang() {
        BanCo ban = banVoi(QuanCo.X, new int[][] { {7, 2}, {7, 3}, {7, 4}, {7, 5}, {7, 6}, {7, 7} });
        assertTrue(ban.coNamLienTiep(7, 2));
    }

    @Test
    void dayBiQuanDoiThuCatNgangKhongThang() {
        BanCo ban = banVoi(QuanCo.X, new int[][] { {7, 3}, {7, 4}, {7, 6}, {7, 7}, {7, 8} });
        ban.dat(7, 5, QuanCo.O);
        assertFalse(ban.coNamLienTiep(7, 4));
        assertFalse(ban.coNamLienTiep(7, 7));
        assertFalse(ban.coNamLienTiep(7, 5));
    }

    @Test
    void namQuanKhongThangHangNeuXuongDong() {
        // Cuối hàng 3 và đầu hàng 4 không được tính là liền nhau.
        BanCo ban = banVoi(QuanCo.X, new int[][] { {3, 12}, {3, 13}, {3, 14}, {4, 0}, {4, 1} });
        assertFalse(ban.coNamLienTiep(3, 14));
        assertFalse(ban.coNamLienTiep(4, 0));
    }

    @Test
    void kiemTraOTrongHoacNgoaiBanTraVeFalse() {
        BanCo ban = new BanCo();
        assertFalse(ban.coNamLienTiep(7, 7));
        assertFalse(ban.coNamLienTiep(-1, 20));
    }

    @Test
    void xoaBanDuaVeTrangThaiRong() {
        BanCo ban = banVoi(QuanCo.X, new int[][] { {0, 0}, {1, 1} });
        ban.xoa();
        assertEquals(0, ban.soQuan());
        assertTrue(ban.oTrong(0, 0));
    }

    @Test
    void veBanCoDu15HangVaKyHieuQuan() {
        BanCo ban = new BanCo();
        ban.dat(0, 0, QuanCo.X);
        ban.dat(14, 14, QuanCo.O);
        String[] dong = ban.ve().split("\n");
        assertEquals(16, dong.length);
        assertTrue(dong[1].contains("X"));
        assertTrue(dong[15].contains("O"));
    }
}
