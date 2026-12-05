package vn.dau.caro.mang;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import vn.dau.caro.model.KetQua;
import vn.dau.caro.model.MaLoi;
import vn.dau.caro.model.QuanCo;

// F09: phục vụ một kết nối trên một luồng của bể luồng (thread-per-connection).
// Đọc từng dòng lệnh, phân tích, rồi gọi sang PhienVan hoặc MayChu.
//
// Hai khoá tách riêng: khoaGui chỉ bảo vệ việc ghi ra socket (luồng của đối thủ cũng ghi
// vào socket này khi phát nước đi); khoá this bảo vệ trạng thái phien/quan/dangCho.
class XuLyKhach implements Runnable, KenhGui {
    private final Socket socket;
    private final MayChu mayChu;
    private final Object khoaGui = new Object();
    private PrintWriter out;
    private volatile String ten;
    private volatile boolean dangKetNoi = true;
    private PhienVan phien;
    private QuanCo quan;          // null khi chỉ là người xem
    private boolean dangCho;

    XuLyKhach(Socket socket, MayChu mayChu, String tenMacDinh) {
        this.socket = socket;
        this.mayChu = mayChu;
        this.ten = tenMacDinh;
    }

    @Override
    public void run() {
        try (Socket s = socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter w = new PrintWriter(
                     new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {
            synchronized (khoaGui) {
                out = w;
            }
            gui(GiaoThuc.chao(ten));
            String dong;
            while ((dong = in.readLine()) != null) {
                if (!xuLy(dong)) break;
            }
        } catch (IOException e) {
            System.err.println("Loi ket noi voi " + ten + ": " + e.getMessage());
        } finally {
            donDep();
        }
    }

    @Override
    public void gui(String dong) {
        synchronized (khoaGui) {
            if (out != null) out.println(dong);
        }
    }

    String ten() {
        return ten;
    }

    boolean conSong() {
        return dangKetNoi;
    }

    /** Máy chủ dừng: đóng socket để luồng đang chờ readLine thoát ra. */
    void dong() {
        try {
            socket.close();
        } catch (IOException e) {
            System.err.println("Khong dong duoc socket cua " + ten + ": " + e.getMessage());
        }
    }

    /** Luồng ghép cặp đưa khách vào ván. False nếu khách đã ngắt kết nối trong lúc chờ. */
    synchronized boolean vaoVan(PhienVan p, QuanCo q) {
        if (!dangKetNoi) return false;
        phien = p;
        quan = q;
        dangCho = false;
        return true;
    }

    /** Ghép hỏng vì đối thủ vừa rớt mạng: quay lại trạng thái chờ. */
    synchronized void quayLaiCho() {
        phien = null;
        quan = null;
        dangCho = true;
    }

    synchronized void hetCho() {
        dangCho = false;
    }

    // Trả false khi khách muốn thoát.
    private boolean xuLy(String dong) {
        switch (GiaoThuc.phanTich(dong)) {
            case KetQua.ThatBai<Lenh> loi -> gui(GiaoThuc.loi(loi.ma(), loi.lyDo()));
            case KetQua.ThanhCong<Lenh> ok -> {
                return thucHien(ok.giaTri());
            }
        }
        return true;
    }

    private boolean thucHien(Lenh lenh) {
        switch (lenh) {
            case Lenh.DatTen l -> {
                ten = l.ten();
                gui(GiaoThuc.tin("ten cua ban la " + ten));
            }
            case Lenh.Ghep l -> ghep();
            case Lenh.Danh l -> {
                PhienVan p;
                QuanCo q;
                synchronized (this) {
                    p = phien;
                    q = quan;
                }
                if (p == null || q == null) guiLoi(MaLoi.CHUA_VAO_VAN);
                else p.danh(q, l.hang(), l.cot(), this);
            }
            case Lenh.ChoiLai l -> {
                PhienVan p;
                QuanCo q;
                synchronized (this) {
                    p = phien;
                    q = quan;
                }
                if (p == null || q == null) guiLoi(MaLoi.CHUA_VAO_VAN);
                else p.yeuCauChoiLai(q, this);
            }
            case Lenh.XemLichSu l -> {
                PhienVan p;
                synchronized (this) {
                    p = phien;
                }
                if (p == null) guiLoi(MaLoi.CHUA_VAO_VAN);
                else p.guiLichSu(this);
            }
            case Lenh.DanhSachVan l -> mayChu.guiDanhSachVan(this);
            case Lenh.XemVan l -> xem(l.maVan());
            case Lenh.Thoat l -> {
                gui(GiaoThuc.TAMBIET);
                return false;
            }
        }
        return true;
    }

    private void ghep() {
        PhienVan cu;
        QuanCo quanCu;
        synchronized (this) {
            Optional<MaLoi> loi = loiKhiDoiVan();
            if (loi.isPresent()) {
                guiLoi(loi.get());
                return;
            }
            cu = phien;
            quanCu = quan;
            phien = null;
            quan = null;
            dangCho = true;
        }
        mayChu.roiVan(this, cu, quanCu);
        // Vào hàng rồi mới gửi CHO, cả hai trong khoaGui: khách thấy CHO là chắc chắn đã đứng trong hàng
        // (ai thấy CHO trước thì cầm X), và BATDAU do luồng ghép cặp gửi cũng cần khoaGui nên luôn tới sau CHO.
        boolean daVaoHang;
        synchronized (khoaGui) {
            daVaoHang = mayChu.xepHang(this).laThanhCong();
            if (daVaoHang) gui(GiaoThuc.CHO);
        }
        if (!daVaoHang) {
            hetCho();
            guiLoi(MaLoi.HANG_CHO_DAY);
        }
    }

    private void xem(int maVan) {
        Optional<PhienVan> moi = mayChu.timVan(maVan);
        PhienVan cu;
        QuanCo quanCu;
        synchronized (this) {
            Optional<MaLoi> loi = loiKhiDoiVan();
            if (loi.isEmpty() && moi.isEmpty()) loi = Optional.of(MaLoi.KHONG_TIM_THAY_VAN);
            if (loi.isPresent()) {
                guiLoi(loi.get());
                return;
            }
            cu = phien;
            quanCu = quan;
            phien = moi.get();
            quan = null;
        }
        mayChu.roiVan(this, cu, quanCu);
        moi.get().themNguoiXem(this);
    }

    // Không cho ghép ván khác hay đi xem khi đang chờ ghép hoặc đang chơi dở. Gọi khi đã giữ khoá this.
    private Optional<MaLoi> loiKhiDoiVan() {
        if (dangCho) return Optional.of(MaLoi.DANG_CHO_GHEP);
        if (phien != null && quan != null && !phien.daKetThuc()) return Optional.of(MaLoi.DANG_TRONG_VAN);
        return Optional.empty();
    }

    private void guiLoi(MaLoi ma) {
        gui(GiaoThuc.loi(ma, ma.moTa()));
    }

    // Khách ngắt kết nối (chủ động hoặc rớt mạng): rời hàng chờ, rời ván, báo đối thủ.
    private void donDep() {
        PhienVan p;
        QuanCo q;
        synchronized (this) {
            dangKetNoi = false;
            p = phien;
            q = quan;
            phien = null;
            quan = null;
            dangCho = false;
        }
        mayChu.khachNgat(this, p, q);
    }
}
