package vn.dau.caro.mang;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import vn.dau.caro.model.KetQua;
import vn.dau.caro.model.QuanCo;
import vn.dau.caro.nghiepvu.PhongGhepCap;

// F07, F09, F10: máy chủ socket đa luồng. Luồng chính chỉ lặp accept, mỗi khách chạy trên
// một luồng của bể luồng, một luồng riêng lấy từng cặp ra khỏi BlockingQueue để mở ván.
// Nhiều ván chạy đồng thời, giữ trong ConcurrentHashMap theo mã ván.
public class MayChu implements AutoCloseable {
    private static final int SO_KHACH_TOI_DA = 50;
    private static final int SUC_CHUA_HANG_CHO = 50;

    private final ServerSocket server;
    private final ExecutorService beLuong = Executors.newFixedThreadPool(SO_KHACH_TOI_DA);
    private final PhongGhepCap<XuLyKhach> phong =
            new PhongGhepCap<>(SUC_CHUA_HANG_CHO, XuLyKhach::conSong);
    private final ConcurrentHashMap<Integer, PhienVan> cacVan = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<XuLyKhach, Boolean> khachDangNoi = new ConcurrentHashMap<>();
    private final Thread luongGhepCap = new Thread(this::vongGhepCap, "ghep-cap");
    private volatile boolean dangChay = true;
    private int maVanCuoi = 0;
    private int soKhachDaDen = 0;

    public MayChu(int cong) throws IOException {
        this.server = new ServerSocket(cong);
    }

    /** Cổng thật đang nghe (khác tham số khi mở bằng cổng 0 trong kiểm thử). */
    public int cong() {
        return server.getLocalPort();
    }

    public int soVan() {
        return cacVan.size();
    }

    /** Chạy vòng accept trên luồng hiện tại cho tới khi close() được gọi. */
    public void chay() {
        luongGhepCap.start();
        while (dangChay) {
            try {
                Socket khach = server.accept();
                XuLyKhach xuLy = new XuLyKhach(khach, this, tenMacDinh());
                khachDangNoi.put(xuLy, Boolean.TRUE);
                beLuong.submit(xuLy);
            } catch (IOException e) {
                if (dangChay) System.err.println("Loi accept: " + e.getMessage());
            }
        }
    }

    @Override
    public void close() throws IOException {
        dangChay = false;
        server.close();
        luongGhepCap.interrupt();
        for (XuLyKhach k : List.copyOf(khachDangNoi.keySet())) {
            k.dong();
        }
        beLuong.shutdown();
    }

    private synchronized String tenMacDinh() {
        soKhachDaDen++;
        return "Khach" + soKhachDaDen;
    }

    private synchronized int maVanKeTiep() {
        maVanCuoi++;
        return maVanCuoi;
    }

    // ----- Ghép cặp -----

    KetQua<Integer> xepHang(XuLyKhach khach) {
        return phong.xepHang(khach);
    }

    private void vongGhepCap() {
        try {
            while (dangChay) {
                PhongGhepCap.Cap<XuLyKhach> cap = phong.layCap();
                moVan(cap.thuNhat(), cap.thuHai());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Người vào hàng trước cầm X và đi trước.
    private void moVan(XuLyKhach x, XuLyKhach o) {
        PhienVan p = new PhienVan(maVanKeTiep(), x.ten(), o.ten(), x, o);
        cacVan.put(p.ma(), p);
        boolean xVao = x.vaoVan(p, QuanCo.X);
        boolean oVao = o.vaoVan(p, QuanCo.O);
        if (xVao && oVao) {
            p.batDau();
            return;
        }
        // Một bên rớt mạng đúng lúc ghép: huỷ ván, đưa bên còn lại về hàng chờ.
        cacVan.remove(p.ma());
        if (xVao) choLai(x);
        if (oVao) choLai(o);
    }

    private void choLai(XuLyKhach khach) {
        khach.quayLaiCho();
        if (!phong.xepHang(khach).laThanhCong()) {
            khach.hetCho();
            khach.gui(GiaoThuc.tin("hang cho da day, go GHEP de thu lai"));
        }
    }

    // ----- Quản lý ván -----

    Optional<PhienVan> timVan(int ma) {
        return Optional.ofNullable(cacVan.get(ma));
    }

    void guiDanhSachVan(KenhGui kenh) {
        List<PhienVan> ds = cacVan.values().stream()
                .sorted(Comparator.comparingInt(PhienVan::ma))
                .collect(Collectors.toList());
        ds.stream().map(PhienVan::moTa).forEach(kenh::gui);
        kenh.gui(GiaoThuc.tin("co " + ds.size() + " van, go XEM <maVan> de xem"));
    }

    /** Khách rời một phiên: người xem thì bỏ khỏi danh sách xem, người chơi thì xử thua nếu ván đang dở. */
    void roiVan(XuLyKhach khach, PhienVan p, QuanCo quan) {
        if (p == null) return;
        if (quan == null) {
            p.boNguoiXem(khach);
        } else if (p.nguoiChoiRoi(quan)) {
            cacVan.remove(p.ma());
        }
    }

    void khachNgat(XuLyKhach khach, PhienVan p, QuanCo quan) {
        khachDangNoi.remove(khach);
        phong.roiHang(khach);
        roiVan(khach, p, quan);
    }

    public static void main(String[] args) {
        int cong = args.length > 0
                ? GiaoThuc.soNguyen(args[0]).orElse(GiaoThuc.CONG_MAC_DINH)
                : GiaoThuc.CONG_MAC_DINH;
        try (MayChu mayChu = new MayChu(cong)) {
            System.out.println("May chu co caro dang nghe o cong " + mayChu.cong() + " (Ctrl+C de dung)");
            mayChu.chay();
        } catch (IOException e) {
            System.err.println("Khong mo duoc may chu o cong " + cong + ": " + e.getMessage());
        }
    }
}
