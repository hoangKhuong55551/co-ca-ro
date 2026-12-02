package vn.dau.caro.mang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// F07, F09, F10, F12: máy chủ thật trên cổng tự chọn, khách là socket thật trong cùng máy.
class MayChuTest {

    // Máy khách thử: gửi một dòng, đọc tới khi gặp dòng bắt đầu bằng tiền tố mong đợi.
    private static class KhachThu implements AutoCloseable {
        private final Socket socket;
        private final BufferedReader in;
        private final PrintWriter out;

        KhachThu(int cong, String ten) throws IOException {
            socket = new Socket("localhost", cong);
            socket.setSoTimeout(5000);   // test không bao giờ treo vô hạn
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            docDen("CHAO");
            gui("TEN " + ten);
            docDen("TIN");
        }

        void gui(String dong) {
            out.println(dong);
        }

        String docDen(String tienTo) throws IOException {
            String dong;
            while ((dong = in.readLine()) != null) {
                if (dong.startsWith(tienTo)) return dong;
            }
            throw new IOException("may chu dong ket noi truoc khi gui " + tienTo);
        }

        String doc() throws IOException {
            return in.readLine();
        }

        @Override
        public void close() throws IOException {
            socket.close();
        }
    }

    private MayChu mayChu;
    private Thread luongMayChu;

    @BeforeEach
    void moMayChu() throws IOException {
        mayChu = new MayChu(0);
        luongMayChu = new Thread(mayChu::chay, "may-chu-thu");
        luongMayChu.start();
    }

    @AfterEach
    void dongMayChu() throws Exception {
        mayChu.close();
        luongMayChu.join(2000);
    }

    // Ghép a (X) với b (O) và đọc hết phần mở đầu của ván. Trả về mã ván.
    private static int ghep(KhachThu a, KhachThu b) throws IOException {
        a.gui("GHEP");
        a.docDen("CHO");
        b.gui("GHEP");
        String batDau = a.docDen("BATDAU");
        a.docDen("LUOT X");
        b.docDen("BATDAU");
        b.docDen("LUOT X");
        return Integer.parseInt(batDau.split(" ")[1]);
    }

    // X thắng bằng năm quân ở hàng `hang`, O đánh hàng kế bên.
    private static void choiToiKhiXThang(KhachThu x, KhachThu o, int hang) throws IOException {
        for (int c = 0; c < 4; c++) {
            x.gui("DANH " + hang + " " + c);
            o.docDen("LUOT O");
            o.gui("DANH " + (hang + 1) + " " + c);
            x.docDen("LUOT X");
        }
        x.gui("DANH " + hang + " 4");
    }

    @Test
    void haiKhachDuocGhepNguoiDenTruocCamX() throws Exception {
        try (KhachThu an = new KhachThu(mayChu.cong(), "An");
             KhachThu binh = new KhachThu(mayChu.cong(), "Binh")) {
            an.gui("GHEP");
            an.docDen("CHO");
            binh.gui("GHEP");
            assertEquals("BATDAU 1 X Binh", an.docDen("BATDAU"));
            assertEquals("BATDAU 1 O An", binh.docDen("BATDAU"));
            assertEquals("LUOT X", an.docDen("LUOT"));
            assertEquals("LUOT X", binh.docDen("LUOT"));
        }
    }

    @Test
    void choiTronMotVanQuaMangToiKhiCoNguoiThang() throws Exception {
        try (KhachThu an = new KhachThu(mayChu.cong(), "An");
             KhachThu binh = new KhachThu(mayChu.cong(), "Binh")) {
            ghep(an, binh);
            an.gui("DANH 7 7");
            assertEquals("NUOC 1 X 7 7", binh.docDen("NUOC"));
            assertEquals("LUOT O", binh.docDen("LUOT"));
            binh.gui("DANH 7 8");
            assertEquals("NUOC 2 O 7 8", an.docDen("NUOC 2"));
            an.docDen("LUOT X");

            choiToiKhiXThang(an, binh, 0);
            assertEquals("KETTHUC X_THANG", an.docDen("KETTHUC"));
            assertEquals("KETTHUC X_THANG", binh.docDen("KETTHUC"));
        }
    }

    @Test
    void nuocSaiBiTuChoiQuaMang() throws Exception {
        try (KhachThu an = new KhachThu(mayChu.cong(), "An");
             KhachThu binh = new KhachThu(mayChu.cong(), "Binh")) {
            an.gui("DANH 1 1");
            assertTrue(an.docDen("LOI").startsWith("LOI CHUA_VAO_VAN"));

            ghep(an, binh);
            binh.gui("DANH 1 1");
            assertTrue(binh.docDen("LOI").startsWith("LOI SAI_LUOT"));
            an.gui("DANH 15 0");
            assertTrue(an.docDen("LOI").startsWith("LOI NGOAI_BAN"));
            an.gui("DANH abc");
            assertTrue(an.docDen("LOI").startsWith("LOI SAI_CU_PHAP"));
            an.gui("GHEP");
            assertTrue(an.docDen("LOI").startsWith("LOI DANG_TRONG_VAN"));
            an.gui("DANH 7 7");
            binh.docDen("LUOT O");
            binh.gui("DANH 7 7");
            assertTrue(binh.docDen("LOI").startsWith("LOI O_DA_CO_QUAN"));
        }
    }

    @Test
    void ghepHaiLanKhiDangChoBiTuChoi() throws Exception {
        try (KhachThu an = new KhachThu(mayChu.cong(), "An")) {
            an.gui("GHEP");
            an.docDen("CHO");
            an.gui("GHEP");
            assertTrue(an.docDen("LOI").startsWith("LOI DANG_CHO_GHEP"));
        }
    }

    @Test
    void doiThuNgatKetNoiGiuaVanThiBenConLaiThang() throws Exception {
        try (KhachThu an = new KhachThu(mayChu.cong(), "An")) {
            try (KhachThu binh = new KhachThu(mayChu.cong(), "Binh")) {
                ghep(an, binh);
                an.gui("DANH 7 7");
                binh.docDen("LUOT O");
            }
            assertEquals("TIN Binh da roi van", an.docDen("TIN"));
            assertEquals("KETTHUC X_THANG", an.docDen("KETTHUC"));
            an.gui("CHOILAI");
            assertTrue(an.docDen("LOI").startsWith("LOI DOI_THU_DA_ROI"));
        }
    }

    @Test
    void khachNgatKhiDangChoThiKhongBiGhepVoiNguoiSau() throws Exception {
        try (KhachThu an = new KhachThu(mayChu.cong(), "An")) {
            an.gui("GHEP");
            an.docDen("CHO");
        }
        try (KhachThu binh = new KhachThu(mayChu.cong(), "Binh");
             KhachThu cuong = new KhachThu(mayChu.cong(), "Cuong")) {
            binh.gui("GHEP");
            binh.docDen("CHO");
            cuong.gui("GHEP");
            assertTrue(binh.docDen("BATDAU").endsWith("X Cuong"));
            assertTrue(cuong.docDen("BATDAU").endsWith("O Binh"));
        }
    }

    @Test
    void choiLaiSauKhiHetVan() throws Exception {
        try (KhachThu an = new KhachThu(mayChu.cong(), "An");
             KhachThu binh = new KhachThu(mayChu.cong(), "Binh")) {
            ghep(an, binh);
            choiToiKhiXThang(an, binh, 0);
            an.docDen("KETTHUC");
            binh.docDen("KETTHUC");

            an.gui("CHOILAI");
            assertTrue(binh.docDen("TIN").contains("muon choi lai"));
            binh.gui("CHOILAI");
            an.docDen("VANMOI");
            assertEquals("LUOT X", an.docDen("LUOT"));
            binh.docDen("VANMOI");

            an.gui("DANH 0 0");
            assertEquals("NUOC 1 X 0 0", binh.docDen("NUOC"));
        }
    }

    @Test
    void nguoiXemNhanNuocDiTheoThoiGianThuc() throws Exception {
        try (KhachThu an = new KhachThu(mayChu.cong(), "An");
             KhachThu binh = new KhachThu(mayChu.cong(), "Binh");
             KhachThu xem = new KhachThu(mayChu.cong(), "Xem")) {
            int ma = ghep(an, binh);
            an.gui("DANH 7 7");
            binh.docDen("LUOT O");

            xem.gui("DSVAN");
            assertEquals("VAN " + ma + " An Binh DANG_CHOI 1", xem.docDen("VAN"));
            xem.gui("XEM " + ma);
            assertEquals("XEMVAN " + ma + " An Binh", xem.docDen("XEMVAN"));
            assertEquals("LS 1 X 7 7", xem.doc());
            assertEquals("HETLS 1", xem.doc());
            assertEquals("LUOT O", xem.doc());

            binh.gui("DANH 8 8");
            assertEquals("NUOC 2 O 8 8", xem.doc());
            assertEquals("LUOT X", xem.doc());

            xem.gui("DANH 1 1");
            assertTrue(xem.docDen("LOI").startsWith("LOI CHUA_VAO_VAN"));
            xem.gui("XEM 999");
            assertTrue(xem.docDen("LOI").startsWith("LOI KHONG_TIM_THAY_VAN"));
        }
    }

    @Test
    void xemLichSuQuaMang() throws Exception {
        try (KhachThu an = new KhachThu(mayChu.cong(), "An");
             KhachThu binh = new KhachThu(mayChu.cong(), "Binh")) {
            ghep(an, binh);
            an.gui("DANH 7 7");
            binh.docDen("LUOT O");
            binh.gui("DANH 7 8");
            an.docDen("LUOT X");
            an.gui("LICHSU");
            assertEquals("LS 1 X 7 7", an.docDen("LS"));
            assertEquals("LS 2 O 7 8", an.doc());
            assertEquals("HETLS 2", an.doc());
        }
    }

    @Test
    void thoatNhanTamBietVaVanBiXoaKhiCaHaiRoi() throws Exception {
        try (KhachThu an = new KhachThu(mayChu.cong(), "An");
             KhachThu binh = new KhachThu(mayChu.cong(), "Binh");
             KhachThu xem = new KhachThu(mayChu.cong(), "Xem")) {
            ghep(an, binh);
            an.gui("THOAT");
            assertEquals("TAMBIET", an.docDen("TAMBIET"));
            binh.docDen("KETTHUC O_THANG");
            binh.gui("THOAT");
            binh.docDen("TAMBIET");
            // Chờ máy chủ dọn xong phiên rồi mới hỏi danh sách.
            String tin = "";
            for (int i = 0; i < 50 && !tin.equals("TIN co 0 van, go XEM <maVan> de xem"); i++) {
                Thread.sleep(20);
                xem.gui("DSVAN");
                tin = xem.docDen("TIN");
            }
            assertEquals("TIN co 0 van, go XEM <maVan> de xem", tin);
        }
    }

    @Test
    void nhieuCapChoiDongThoiMoiCapMotVanRieng() throws Exception {
        int soCap = 8;
        ExecutorService pool = Executors.newFixedThreadPool(soCap);
        try {
            // Ghép lần lượt để biết chắc ai gặp ai, rồi cho tất cả các cặp chơi cùng lúc.
            List<KhachThu> cacX = new ArrayList<>();
            List<KhachThu> cacO = new ArrayList<>();
            for (int i = 0; i < soCap; i++) {
                KhachThu x = new KhachThu(mayChu.cong(), "X" + i);
                KhachThu o = new KhachThu(mayChu.cong(), "O" + i);
                ghep(x, o);
                cacX.add(x);
                cacO.add(o);
            }
            assertEquals(soCap, mayChu.soVan());

            List<Future<String>> ketQua = new ArrayList<>();
            for (int i = 0; i < soCap; i++) {
                KhachThu x = cacX.get(i);
                KhachThu o = cacO.get(i);
                int hang = i;
                ketQua.add(pool.submit(() -> {
                    choiToiKhiXThang(x, o, hang);
                    return x.docDen("KETTHUC") + "|" + o.docDen("KETTHUC");
                }));
            }
            for (Future<String> f : ketQua) {
                assertEquals("KETTHUC X_THANG|KETTHUC X_THANG", f.get(10, TimeUnit.SECONDS));
            }
            for (KhachThu k : cacX) k.close();
            for (KhachThu k : cacO) k.close();
        } finally {
            pool.shutdownNow();
        }
    }
}
