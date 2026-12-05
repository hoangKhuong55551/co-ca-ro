package vn.dau.caro.sosanh;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import vn.dau.caro.mang.GiaoThuc;
import vn.dau.caro.mang.MayChu;
import vn.dau.caro.model.BanCo;
import vn.dau.caro.model.QuanCo;

// Plan bước 6 (TC2 mức 5): so sánh có số đo cho ba lựa chọn thiết kế của đề 36.
// Không phải phép thử JUnit; chạy bằng sosanh.bat, kết quả ghi ra docs/ket-qua-so-sanh.txt.
// Mỗi phép đo chạy nóng máy trước, rồi đo SO_LAN_DO lần và lấy trung vị để bớt nhiễu.
public class SoSanh {
    private static final int SO_LAN_DO = 7;
    private static final int SO_O = BanCo.KICH_THUOC * BanCo.KICH_THUOC;

    public static void main(String[] args) throws IOException, InterruptedException {
        System.out.println("=== So sanh co so do - de 36 Co caro hai nguoi qua mang ===");
        System.out.println("Java " + System.getProperty("java.version")
                + ", " + Runtime.getRuntime().availableProcessors() + " loi CPU"
                + ", moi so la trung vi cua " + SO_LAN_DO + " lan do");
        doKiemThang();
        doHangCho();
        doNhieuCap();
    }

    private static long trungVi(long[] a) {
        long[] b = a.clone();
        Arrays.sort(b);
        return b[b.length / 2];
    }

    // ----- 1. Kiểm năm quân: chỉ quanh ô vừa đánh, so với quét lại cả bàn -----

    private static void doKiemThang() {
        int soVan = 2000;
        // Thứ tự đánh ngẫu nhiên của từng ván, tạo sẵn để không tính vào thời gian đo.
        int[][] thuTu = new int[soVan][SO_O];
        Random ngauNhien = new Random(36);
        for (int[] van : thuTu) {
            for (int i = 0; i < SO_O; i++) van[i] = i;
            for (int i = SO_O - 1; i > 0; i--) {
                int j = ngauNhien.nextInt(i + 1);
                int tam = van[i];
                van[i] = van[j];
                van[j] = tam;
            }
        }
        long soNuocQuanhO = 0, soNuocCaBan = 0;
        for (int i = 0; i < 3; i++) {   // chạy nóng máy
            soNuocQuanhO = choiCacVan(thuTu, false);
            soNuocCaBan = choiCacVan(thuTu, true);
        }
        long[] tQuanhO = new long[SO_LAN_DO];
        long[] tCaBan = new long[SO_LAN_DO];
        for (int i = 0; i < SO_LAN_DO; i++) {
            long t0 = System.nanoTime();
            choiCacVan(thuTu, false);
            long t1 = System.nanoTime();
            choiCacVan(thuTu, true);
            tQuanhO[i] = t1 - t0;
            tCaBan[i] = System.nanoTime() - t1;
        }
        long a = trungVi(tQuanhO), b = trungVi(tCaBan);
        System.out.println();
        System.out.println("--- 1. Kiem nam quan lien tiep sau moi nuoc di ---");
        System.out.println(soVan + " van danh ngau nhien toi khi co nguoi thang, tong " + soNuocQuanhO + " nuoc");
        System.out.println("Hai cach cho cung ket qua: " + (soNuocQuanhO == soNuocCaBan ? "CO" : "KHONG"));
        System.out.println("| Cach kiem | Tong thoi gian (ms) | Moi nuoc (ns) |");
        System.out.println("| --- | --- | --- |");
        System.out.println(dongKiemThang("Chi quanh o vua danh (dang dung)", a, soNuocQuanhO));
        System.out.println(dongKiemThang("Quet lai ca ban 225 o", b, soNuocCaBan));
        System.out.println(String.format(Locale.US, "Quet ca ban cham hon %.1f lan", (double) b / a));
    }

    private static String dongKiemThang(String ten, long ns, long soNuoc) {
        return String.format(Locale.US, "| %s | %.1f | %d |", ten, ns / 1e6, ns / soNuoc);
    }

    // Đánh từng ván tới khi có người thắng, trả về tổng số nước đã đánh của mọi ván.
    private static long choiCacVan(int[][] thuTu, boolean quetCaBan) {
        long tongNuoc = 0;
        for (int[] van : thuTu) {
            BanCo ban = new BanCo();
            QuanCo quan = QuanCo.X;
            for (int o : van) {
                int hang = o / BanCo.KICH_THUOC, cot = o % BanCo.KICH_THUOC;
                ban.dat(hang, cot, quan);
                tongNuoc++;
                if (quetCaBan ? coNamQuetCaBan(ban) : ban.coNamLienTiep(hang, cot)) break;
                quan = quan.doiThu();
            }
        }
        return tongNuoc;
    }

    // Cách thay thế: không cần biết ô vừa đánh, hỏi lần lượt mọi ô trên bàn.
    private static boolean coNamQuetCaBan(BanCo ban) {
        for (int h = 0; h < BanCo.KICH_THUOC; h++) {
            for (int c = 0; c < BanCo.KICH_THUOC; c++) {
                if (ban.coNamLienTiep(h, c)) return true;
            }
        }
        return false;
    }

    // ----- 2. Hàng chờ ghép cặp: ArrayBlockingQueue so với LinkedBlockingQueue -----

    private static void doHangCho() throws InterruptedException {
        int soLuong = 8, moiLuong = 50_000, sucChua = 50;
        for (int i = 0; i < 3; i++) {
            ghepCap(new ArrayBlockingQueue<>(sucChua), soLuong, moiLuong);
            ghepCap(new LinkedBlockingQueue<>(sucChua), soLuong, moiLuong);
        }
        long[] tMang = new long[SO_LAN_DO];
        long[] tLienKet = new long[SO_LAN_DO];
        for (int i = 0; i < SO_LAN_DO; i++) {
            tMang[i] = ghepCap(new ArrayBlockingQueue<>(sucChua), soLuong, moiLuong);
            tLienKet[i] = ghepCap(new LinkedBlockingQueue<>(sucChua), soLuong, moiLuong);
        }
        int soCap = soLuong * moiLuong / 2;
        System.out.println();
        System.out.println("--- 2. Hang cho ghep cap bang BlockingQueue ---");
        System.out.println(soLuong + " luong cung xep hang, moi luong " + moiLuong
                + " nguoi; mot luong lay tung cap; suc chua " + sucChua + "; tong " + soCap + " cap");
        System.out.println("| Hang cho | Thoi gian (ms) | Cap moi giay |");
        System.out.println("| --- | --- | --- |");
        System.out.println(dongHangCho("ArrayBlockingQueue (dang dung)", trungVi(tMang), soCap));
        System.out.println(dongHangCho("LinkedBlockingQueue", trungVi(tLienKet), soCap));
    }

    private static String dongHangCho(String ten, long ns, int soCap) {
        return String.format(Locale.US, "| %s | %.1f | %d |", ten, ns / 1e6, (long) (soCap / (ns / 1e9)));
    }

    // Trả về thời gian (ns) để ghép hết mọi người thành cặp.
    private static long ghepCap(BlockingQueue<Integer> hangCho, int soLuong, int moiLuong)
            throws InterruptedException {
        Thread[] cacLuong = new Thread[soLuong];
        long t0 = System.nanoTime();
        for (int i = 0; i < soLuong; i++) {
            cacLuong[i] = new Thread(() -> {
                try {
                    for (int k = 0; k < moiLuong; k++) hangCho.put(k);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            cacLuong[i].start();
        }
        int soCap = soLuong * moiLuong / 2;
        for (int i = 0; i < soCap; i++) {
            hangCho.take();
            hangCho.take();
        }
        long t = System.nanoTime() - t0;
        for (Thread l : cacLuong) l.join();
        return t;
    }

    // ----- 3. Máy chủ thật: nhiều cặp chơi cùng lúc so với chơi lần lượt -----

    private static void doNhieuCap() throws IOException, InterruptedException {
        int[] cacMuc = {1, 8, 24};   // bể luồng của máy chủ có 50 luồng, tối đa 25 cặp
        try (MayChu mayChu = new MayChu(0)) {
            Thread luongChu = new Thread(mayChu::chay, "may-chu");
            luongChu.start();
            for (int i = 0; i < 5; i++) choiNhieuCap(mayChu.cong(), 8);   // chạy nóng máy

            System.out.println();
            System.out.println("--- 3. May chu that: nhieu cap choi dong thoi ---");
            System.out.println("Moi cap choi mot van 9 nuoc qua socket (X thang); "
                    + "'lan luot' = so cap x thoi gian cua mot cap");
            System.out.println("| So cap | Cung luc (ms) | Lan luot (ms) | Nhanh hon | Van moi giay |");
            System.out.println("| --- | --- | --- | --- | --- |");
            double motCap = 0;
            for (int soCap : cacMuc) {
                long[] t = new long[SO_LAN_DO];
                for (int i = 0; i < SO_LAN_DO; i++) t[i] = choiNhieuCap(mayChu.cong(), soCap);
                double ms = trungVi(t) / 1e6;
                if (soCap == 1) motCap = ms;
                double lanLuot = motCap * soCap;
                System.out.println(String.format(Locale.US, "| %d | %.1f | %.1f | %.1f lan | %d |",
                        soCap, ms, lanLuot, lanLuot / ms, (long) (soCap / (ms / 1000))));
            }
        }
    }

    // Mở 2 x soCap người máy cùng lúc, trả về thời gian (ns) tới khi mọi ván kết thúc.
    private static long choiNhieuCap(int cong, int soCap) throws InterruptedException {
        NguoiMay[] nguoi = new NguoiMay[soCap * 2];
        Thread[] cacLuong = new Thread[nguoi.length];
        long t0 = System.nanoTime();
        for (int i = 0; i < nguoi.length; i++) {
            nguoi[i] = new NguoiMay(cong, i);
            cacLuong[i] = new Thread(nguoi[i]);
            cacLuong[i].start();
        }
        for (Thread l : cacLuong) l.join();
        long t = System.nanoTime() - t0;
        for (NguoiMay n : nguoi) {
            if (!n.xong) throw new IllegalStateException("mot nguoi may khong choi xong van");
        }
        return t;
    }

    // Người chơi tự động: ghép cặp, tới lượt thì đánh ô kế tiếp trên hàng của mình.
    // X đánh hàng 0, O đánh hàng 1, nên X đủ năm quân ở nước thứ 9.
    private static class NguoiMay implements Runnable {
        private final int cong;
        private final int so;
        private boolean xong;   // đọc sau khi join nên không cần volatile

        NguoiMay(int cong, int so) {
            this.cong = cong;
            this.so = so;
        }

        @Override
        public void run() {
            try (Socket s = new Socket("localhost", cong);
                 BufferedReader in = new BufferedReader(
                         new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter out = new PrintWriter(
                         new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {
                s.setSoTimeout(10_000);   // không bao giờ treo vô hạn
                out.println("TEN may" + so);
                out.println("GHEP");
                QuanCo quan = null;
                int cot = 0;
                String dong;
                while ((dong = in.readLine()) != null) {
                    String[] p = dong.split(" ");
                    if (p[0].equals(GiaoThuc.BATDAU) && p.length > 2) {
                        quan = QuanCo.tu(p[2]).orElse(null);
                    } else if (p[0].equals(GiaoThuc.LUOT) && quan != null && quan.name().equals(p[1])) {
                        out.println("DANH " + (quan == QuanCo.X ? 0 : 1) + " " + cot);
                        cot++;
                    } else if (p[0].equals(GiaoThuc.KETTHUC)) {
                        xong = true;
                        out.println("THOAT");   // rồi đọc tiếp tới khi máy chủ đóng kết nối
                    }
                }
            } catch (IOException e) {
                System.err.println("Nguoi may " + so + " loi: " + e.getMessage());
            }
        }
    }
}
