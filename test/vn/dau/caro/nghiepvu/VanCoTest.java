package vn.dau.caro.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import vn.dau.caro.model.BanCo;
import vn.dau.caro.model.KetQua;
import vn.dau.caro.model.MaLoi;
import vn.dau.caro.model.NuocDi;
import vn.dau.caro.model.QuanCo;
import vn.dau.caro.model.TrangThaiVan;

// F03-F06, F11: luật của một ván.
class VanCoTest {

    private static <T> MaLoi maLoi(KetQua<T> kq) {
        return switch (kq) {
            case KetQua.ThatBai<T> f -> f.ma();
            case KetQua.ThanhCong<T> t -> throw new AssertionError("le ra phai that bai: " + t);
        };
    }

    // X đánh hàng 0, O đánh hàng 1, tới khi X đủ năm quân ở (0,0)..(0,4).
    private static VanCo vanXThang() {
        VanCo van = new VanCo();
        for (int c = 0; c < 4; c++) {
            van.danhNuoc(QuanCo.X, 0, c);
            van.danhNuoc(QuanCo.O, 1, c);
        }
        van.danhNuoc(QuanCo.X, 0, 4);
        return van;
    }

    @Test
    void vanMoiDangChoiVaXDiTruoc() {
        VanCo van = new VanCo();
        assertEquals(TrangThaiVan.DANG_CHOI, van.trangThai());
        assertEquals(QuanCo.X, van.luot());
        assertTrue(van.lichSu().isEmpty());
        assertEquals(Optional.empty(), van.nuocCuoi());
    }

    @Test
    void luanPhienNuocDi() {
        VanCo van = new VanCo();
        assertTrue(van.danhNuoc(QuanCo.X, 7, 7).laThanhCong());
        assertEquals(QuanCo.O, van.luot());
        assertTrue(van.danhNuoc(QuanCo.O, 7, 8).laThanhCong());
        assertEquals(QuanCo.X, van.luot());
    }

    @Test
    void danhSaiLuotBiTuChoiVaKhongDoiLuot() {
        VanCo van = new VanCo();
        assertEquals(MaLoi.SAI_LUOT, maLoi(van.danhNuoc(QuanCo.O, 7, 7)));
        van.danhNuoc(QuanCo.X, 7, 7);
        assertEquals(MaLoi.SAI_LUOT, maLoi(van.danhNuoc(QuanCo.X, 7, 8)));
        assertEquals(QuanCo.O, van.luot());
        assertEquals(1, van.lichSu().size());
    }

    @Test
    void danhNgoaiBanBiTuChoi() {
        VanCo van = new VanCo();
        assertEquals(MaLoi.NGOAI_BAN, maLoi(van.danhNuoc(QuanCo.X, -1, 0)));
        assertEquals(MaLoi.NGOAI_BAN, maLoi(van.danhNuoc(QuanCo.X, 0, 15)));
        assertEquals(MaLoi.NGOAI_BAN, maLoi(van.danhNuoc(QuanCo.X, 15, 15)));
        assertEquals(QuanCo.X, van.luot());
    }

    @Test
    void danhVaoOCoQuanBiTuChoi() {
        VanCo van = new VanCo();
        van.danhNuoc(QuanCo.X, 7, 7);
        assertEquals(MaLoi.O_DA_CO_QUAN, maLoi(van.danhNuoc(QuanCo.O, 7, 7)));
        assertEquals(QuanCo.O, van.luot());
    }

    @Test
    void namQuanLienTiepThiThangVaGiuNguyenLuot() {
        VanCo van = vanXThang();
        assertEquals(TrangThaiVan.X_THANG, van.trangThai());
        assertEquals(9, van.lichSu().size());
    }

    @Test
    void oCungThangDuoc() {
        VanCo van = new VanCo();
        van.danhNuoc(QuanCo.X, 14, 14);
        for (int h = 0; h < 4; h++) {
            van.danhNuoc(QuanCo.O, h, 5);
            van.danhNuoc(QuanCo.X, h, 6);
        }
        van.danhNuoc(QuanCo.O, 4, 5);
        assertEquals(TrangThaiVan.O_THANG, van.trangThai());
    }

    @Test
    void danhSauKhiHetVanBiTuChoi() {
        VanCo van = vanXThang();
        assertEquals(MaLoi.VAN_DA_KET_THUC, maLoi(van.danhNuoc(QuanCo.O, 10, 10)));
        assertEquals(MaLoi.VAN_DA_KET_THUC, maLoi(van.danhNuoc(QuanCo.X, 10, 10)));
        assertEquals(9, van.lichSu().size());
    }

    @Test
    void banDayKhongAiDuNamQuanThiHoa() {
        // Mẫu XXOO lệch nhau từng hàng: không hàng, cột, đường chéo nào quá hai quân liền.
        List<int[]> oCuaX = new ArrayList<>();
        List<int[]> oCuaO = new ArrayList<>();
        for (int h = 0; h < BanCo.KICH_THUOC; h++) {
            for (int c = 0; c < BanCo.KICH_THUOC; c++) {
                if ((c / 2 + h) % 2 == 0) oCuaX.add(new int[] {h, c});
                else oCuaO.add(new int[] {h, c});
            }
        }
        assertEquals(113, oCuaX.size());
        assertEquals(112, oCuaO.size());

        VanCo van = new VanCo();
        for (int i = 0; i < oCuaO.size(); i++) {
            assertTrue(van.danhNuoc(QuanCo.X, oCuaX.get(i)[0], oCuaX.get(i)[1]).laThanhCong());
            assertTrue(van.danhNuoc(QuanCo.O, oCuaO.get(i)[0], oCuaO.get(i)[1]).laThanhCong());
            assertEquals(TrangThaiVan.DANG_CHOI, van.trangThai());
        }
        assertTrue(van.danhNuoc(QuanCo.X, oCuaX.get(112)[0], oCuaX.get(112)[1]).laThanhCong());
        assertEquals(TrangThaiVan.HOA, van.trangThai());
        assertEquals(225, van.lichSu().size());
        assertEquals(MaLoi.VAN_DA_KET_THUC, maLoi(van.danhNuoc(QuanCo.O, 0, 0)));
    }

    @Test
    void lichSuGhiDungThuTuVaSoThuTu() {
        VanCo van = new VanCo();
        van.danhNuoc(QuanCo.X, 7, 7);
        van.danhNuoc(QuanCo.O, 7, 8);
        van.danhNuoc(QuanCo.X, 6, 6);
        assertEquals(List.of(
                new NuocDi(1, QuanCo.X, 7, 7),
                new NuocDi(2, QuanCo.O, 7, 8),
                new NuocDi(3, QuanCo.X, 6, 6)), van.lichSu());
        assertEquals(Optional.of(new NuocDi(3, QuanCo.X, 6, 6)), van.nuocCuoi());
    }

    @Test
    void nuocBiTuChoiKhongVaoLichSu() {
        VanCo van = new VanCo();
        van.danhNuoc(QuanCo.O, 7, 7);
        van.danhNuoc(QuanCo.X, 99, 99);
        assertTrue(van.lichSu().isEmpty());
    }

    @Test
    void lichSuTraVeLaBanSaoKhongSuaDuoc() {
        VanCo van = new VanCo();
        van.danhNuoc(QuanCo.X, 7, 7);
        List<NuocDi> ls = van.lichSu();
        assertThrows(UnsupportedOperationException.class, () -> ls.add(new NuocDi(2, QuanCo.O, 0, 0)));
        van.danhNuoc(QuanCo.O, 0, 0);
        assertEquals(1, ls.size());
    }

    @Test
    void demSoNuocCuaMoiBen() {
        VanCo van = vanXThang();
        assertEquals(Map.of(QuanCo.X, 5L, QuanCo.O, 4L), van.demNuocTheoQuan());
    }

    @Test
    void boCuocThiDoiThuThang() {
        VanCo van = new VanCo();
        van.danhNuoc(QuanCo.X, 7, 7);
        assertTrue(van.boCuoc(QuanCo.X).laThanhCong());
        assertEquals(TrangThaiVan.O_THANG, van.trangThai());
    }

    @Test
    void boCuocKhiVanDaHetBiTuChoi() {
        VanCo van = vanXThang();
        assertEquals(MaLoi.VAN_DA_KET_THUC, maLoi(van.boCuoc(QuanCo.X)));
        assertEquals(TrangThaiVan.X_THANG, van.trangThai());
    }

    @Test
    void choiLaiKhiVanChuaHetBiTuChoi() {
        VanCo van = new VanCo();
        van.danhNuoc(QuanCo.X, 7, 7);
        assertEquals(MaLoi.VAN_CHUA_KET_THUC, maLoi(van.choiLai()));
        assertEquals(1, van.lichSu().size());
    }

    @Test
    void choiLaiSauKhiHetVanXoaBanVaLichSu() {
        VanCo van = vanXThang();
        assertTrue(van.choiLai().laThanhCong());
        assertEquals(TrangThaiVan.DANG_CHOI, van.trangThai());
        assertEquals(QuanCo.X, van.luot());
        assertTrue(van.lichSu().isEmpty());
        assertTrue(van.danhNuoc(QuanCo.X, 0, 0).laThanhCong());
    }

    @Test
    void haiLuongCungDanhMotOChiMotNuocDuocNhan() throws InterruptedException {
        for (int lan = 0; lan < 200; lan++) {
            VanCo van = new VanCo();
            List<Boolean> ketQua = new ArrayList<>();
            Runnable viec = () -> {
                boolean ok = van.danhNuoc(QuanCo.X, 7, 7).laThanhCong();
                synchronized (ketQua) {
                    ketQua.add(ok);
                }
            };
            Thread a = new Thread(viec);
            Thread b = new Thread(viec);
            a.start();
            b.start();
            a.join();
            b.join();
            assertEquals(1, ketQua.stream().filter(x -> x).count());
            assertEquals(1, van.lichSu().size());
            assertFalse(van.trangThai().daKetThuc());
        }
    }
}
