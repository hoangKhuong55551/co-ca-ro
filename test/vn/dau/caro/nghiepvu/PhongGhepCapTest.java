package vn.dau.caro.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.junit.jupiter.api.Test;

import vn.dau.caro.model.KetQua;
import vn.dau.caro.model.MaLoi;

// F07: ghép cặp bằng BlockingQueue.
class PhongGhepCapTest {

    @Test
    void haiNguoiVaoHangThiThanhMotCapTheoThuTuDen() throws InterruptedException {
        PhongGhepCap<String> phong = new PhongGhepCap<>(10, s -> true);
        phong.xepHang("An");
        phong.xepHang("Binh");
        PhongGhepCap.Cap<String> cap = phong.layCap();
        assertEquals("An", cap.thuNhat());
        assertEquals("Binh", cap.thuHai());
        assertEquals(0, phong.soNguoiCho());
    }

    @Test
    void xepHangTraVeSoNguoiDangCho() {
        PhongGhepCap<String> phong = new PhongGhepCap<>(10, s -> true);
        assertEquals(KetQua.thanhCong(1), phong.xepHang("An"));
        assertEquals(KetQua.thanhCong(2), phong.xepHang("Binh"));
    }

    @Test
    void hangDayThiTuChoiKhongChan() {
        PhongGhepCap<String> phong = new PhongGhepCap<>(2, s -> true);
        phong.xepHang("An");
        phong.xepHang("Binh");
        assertEquals(KetQua.thatBai(MaLoi.HANG_CHO_DAY), phong.xepHang("Cuong"));
        assertEquals(2, phong.soNguoiCho());
    }

    @Test
    void motNguoiThiChuaGhepLayCapPhaiCho() throws Exception {
        PhongGhepCap<String> phong = new PhongGhepCap<>(10, s -> true);
        phong.xepHang("An");
        ExecutorService pool = Executors.newFixedThreadPool(1);
        try {
            Future<PhongGhepCap.Cap<String>> f = pool.submit(phong::layCap);
            boolean hetGio = false;
            try {
                f.get(200, TimeUnit.MILLISECONDS);
            } catch (TimeoutException e) {
                hetGio = true;
            }
            assertTrue(hetGio, "chi co mot nguoi thi layCap phai con cho");

            phong.xepHang("Binh");
            PhongGhepCap.Cap<String> cap = f.get(2, TimeUnit.SECONDS);
            assertEquals(new PhongGhepCap.Cap<>("An", "Binh"), cap);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void nguoiDaNgatKetNoiBiBoQua() throws InterruptedException {
        Set<String> daNgat = Set.of("Binh", "Dung");
        PhongGhepCap<String> phong = new PhongGhepCap<>(10, s -> !daNgat.contains(s));
        for (String ten : new String[] {"An", "Binh", "Cuong", "Dung", "Em", "Giang"}) {
            phong.xepHang(ten);
        }
        assertEquals(new PhongGhepCap.Cap<>("An", "Cuong"), phong.layCap());
        assertEquals(new PhongGhepCap.Cap<>("Em", "Giang"), phong.layCap());
    }

    @Test
    void nguoiDauHangNgatKetNoiThiNguoiSauLenThay() throws InterruptedException {
        PhongGhepCap<String> phong = new PhongGhepCap<>(10, s -> !s.equals("An"));
        phong.xepHang("An");
        phong.xepHang("Binh");
        phong.xepHang("Cuong");
        assertEquals(new PhongGhepCap.Cap<>("Binh", "Cuong"), phong.layCap());
    }

    @Test
    void roiHangKhiDangCho() {
        PhongGhepCap<String> phong = new PhongGhepCap<>(10, s -> true);
        phong.xepHang("An");
        assertTrue(phong.roiHang("An"));
        assertFalse(phong.roiHang("An"));
        assertEquals(0, phong.soNguoiCho());
    }

    @Test
    void nhieuLuongCungXepHangKhongMatVaKhongTrungNguoi() throws Exception {
        int soNguoi = 40;
        PhongGhepCap<Integer> phong = new PhongGhepCap<>(soNguoi, s -> true);
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            for (int i = 0; i < soNguoi; i++) {
                int ma = i;
                pool.submit(() -> phong.xepHang(ma));
            }
            Future<Set<Integer>> f = pool.submit(() -> {
                Set<Integer> daGhep = new HashSet<>();
                for (int i = 0; i < soNguoi / 2; i++) {
                    PhongGhepCap.Cap<Integer> cap = phong.layCap();
                    daGhep.add(cap.thuNhat());
                    daGhep.add(cap.thuHai());
                }
                return daGhep;
            });
            Set<Integer> daGhep = f.get(5, TimeUnit.SECONDS);
            assertEquals(soNguoi, daGhep.size());
            assertEquals(0, phong.soNguoiCho());
        } finally {
            pool.shutdownNow();
        }
    }
}
