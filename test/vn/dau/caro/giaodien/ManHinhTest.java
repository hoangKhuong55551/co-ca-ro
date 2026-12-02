package vn.dau.caro.giaodien;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// F13: hiển thị ở máy khách.
class ManHinhTest {

    @Test
    void batDauVanHienQuanVaDoiThu() {
        ManHinh m = new ManHinh();
        String hien = m.xuLyDong("BATDAU 3 X Binh");
        assertTrue(hien.contains("Van #3"));
        assertTrue(hien.contains("quan X"));
        assertTrue(hien.contains("Binh"));
    }

    @Test
    void nuocDiDuocVeLenBan() {
        ManHinh m = new ManHinh();
        m.xuLyDong("BATDAU 1 X Binh");
        String hien = m.xuLyDong("NUOC 1 X 0 0");
        assertTrue(hien.contains("Nuoc 1: X danh (0,0)"));
        assertTrue(hien.split("\n")[1].contains("X"));
    }

    @Test
    void luotCuaMinhCoNhacGoLenh() {
        ManHinh m = new ManHinh();
        m.xuLyDong("BATDAU 1 O An");
        assertFalse(m.xuLyDong("LUOT X").contains("toi ban"));
        assertTrue(m.xuLyDong("LUOT O").contains("toi ban"));
    }

    @Test
    void lichSuGomLaiRoiInMotLan() {
        ManHinh m = new ManHinh();
        m.xuLyDong("XEMVAN 1 An Binh");
        assertEquals("", m.xuLyDong("LS 1 X 7 7"));
        assertEquals("", m.xuLyDong("LS 2 O 7 8"));
        String hien = m.xuLyDong("HETLS 2");
        assertTrue(hien.contains("Lich su (2 nuoc)"));
        assertTrue(hien.contains("Nuoc 2: O danh (7,8)"));
    }

    @Test
    void xemLaiLichSuKhiDangChoiKhongLamHongBan() {
        ManHinh m = new ManHinh();
        m.xuLyDong("BATDAU 1 X Binh");
        m.xuLyDong("NUOC 1 X 7 7");
        m.xuLyDong("LS 1 X 7 7");
        assertTrue(m.xuLyDong("HETLS 1").contains("Lich su (1 nuoc)"));
    }

    @Test
    void vanMoiXoaBan() {
        ManHinh m = new ManHinh();
        m.xuLyDong("BATDAU 1 X Binh");
        m.xuLyDong("NUOC 1 X 0 0");
        String hien = m.xuLyDong("VANMOI");
        assertFalse(hien.split("\n")[2].contains("X"));
    }

    @Test
    void loiTinVaKetThucDocDuoc() {
        ManHinh m = new ManHinh();
        assertEquals("[LOI] chua toi luot cua ban", m.xuLyDong("LOI SAI_LUOT chua toi luot cua ban"));
        assertEquals("* An da roi van", m.xuLyDong("TIN An da roi van"));
        assertEquals("Het van: X thang", m.xuLyDong("KETTHUC X_THANG"));
    }

    @Test
    void dongLaHoacHongDuocInNguyenVan() {
        ManHinh m = new ManHinh();
        assertEquals("XYZ 1 2", m.xuLyDong("XYZ 1 2"));
        assertEquals("NUOC hong", m.xuLyDong("NUOC hong"));
    }
}
