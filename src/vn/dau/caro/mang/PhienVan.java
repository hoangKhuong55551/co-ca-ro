package vn.dau.caro.mang;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import vn.dau.caro.model.KetQua;
import vn.dau.caro.model.MaLoi;
import vn.dau.caro.model.NuocDi;
import vn.dau.caro.model.QuanCo;
import vn.dau.caro.model.TrangThaiVan;
import vn.dau.caro.nghiepvu.VanCo;

// F09, F11, F12: điều phối một ván giữa hai người chơi và những người xem:
// chuyển lệnh thành nước đi, phát kết quả cho mọi bên, báo hết ván, chơi lại.
// Mọi phương thức synchronized trên phiên, nên thứ tự dòng phát đi đúng thứ tự nước đi.
// Thứ tự giành khoá luôn là PhienVan rồi mới tới kênh gửi, không bao giờ ngược lại.
public class PhienVan {
    private final int ma;
    private final String tenX;
    private final String tenO;
    private final KenhGui kenhX;
    private final KenhGui kenhO;
    private final VanCo van = new VanCo();
    private final List<KenhGui> nguoiXem = new ArrayList<>();
    private final Set<QuanCo> dongYChoiLai = new HashSet<>();
    private final Set<QuanCo> daRoi = new HashSet<>();
    private boolean daBatDau = false;

    public PhienVan(int ma, String tenX, String tenO, KenhGui kenhX, KenhGui kenhO) {
        this.ma = ma;
        this.tenX = tenX;
        this.tenO = tenO;
        this.kenhX = kenhX;
        this.kenhO = kenhO;
    }

    public int ma() {
        return ma;
    }

    public synchronized boolean daKetThuc() {
        return van.trangThai().daKetThuc();
    }

    /** Báo cho hai bên biết ván bắt đầu và ai đi trước. */
    public synchronized void batDau() {
        daBatDau = true;
        kenhX.gui(GiaoThuc.batDau(ma, QuanCo.X, tenO));
        kenhO.gui(GiaoThuc.batDau(ma, QuanCo.O, tenX));
        if (van.trangThai().daKetThuc()) {
            // Một bên rớt mạng ngay trong lúc ghép cặp.
            phat(GiaoThuc.tin("doi thu da roi van"));
            phat(GiaoThuc.ketThuc(van.trangThai()));
        } else {
            phat(GiaoThuc.luot(van.luot()));
        }
    }

    public synchronized void danh(QuanCo quan, int hang, int cot, KenhGui nguoiGui) {
        switch (van.danhNuoc(quan, hang, cot)) {
            case KetQua.ThatBai<NuocDi> loi -> nguoiGui.gui(GiaoThuc.loi(loi.ma(), loi.lyDo()));
            case KetQua.ThanhCong<NuocDi> ok -> {
                phat(GiaoThuc.nuoc(ok.giaTri()));
                TrangThaiVan tt = van.trangThai();
                phat(tt.daKetThuc() ? GiaoThuc.ketThuc(tt) : GiaoThuc.luot(van.luot()));
            }
        }
    }

    /** Chơi lại chỉ bắt đầu khi cả hai bên cùng đồng ý sau khi ván kết thúc. */
    public synchronized void yeuCauChoiLai(QuanCo quan, KenhGui nguoiGui) {
        if (!van.trangThai().daKetThuc()) {
            nguoiGui.gui(GiaoThuc.loi(MaLoi.VAN_CHUA_KET_THUC, MaLoi.VAN_CHUA_KET_THUC.moTa()));
            return;
        }
        if (!daRoi.isEmpty()) {
            nguoiGui.gui(GiaoThuc.loi(MaLoi.DOI_THU_DA_ROI, MaLoi.DOI_THU_DA_ROI.moTa()));
            return;
        }
        dongYChoiLai.add(quan);
        if (dongYChoiLai.size() < 2) {
            phat(GiaoThuc.tin(ten(quan) + " muon choi lai, doi thu go CHOILAI de dong y"));
            return;
        }
        dongYChoiLai.clear();
        van.choiLai();
        phat(GiaoThuc.VANMOI);
        phat(GiaoThuc.luot(van.luot()));
    }

    /** Người xem vào giữa chừng nhận lại toàn bộ nước đã đi, sau đó nhận nước mới theo thời gian thực. */
    public synchronized void themNguoiXem(KenhGui kenh) {
        nguoiXem.add(kenh);
        kenh.gui(GiaoThuc.xemVan(ma, tenX, tenO));
        guiLichSu(kenh);
        TrangThaiVan tt = van.trangThai();
        kenh.gui(tt.daKetThuc() ? GiaoThuc.ketThuc(tt) : GiaoThuc.luot(van.luot()));
    }

    public synchronized void boNguoiXem(KenhGui kenh) {
        nguoiXem.remove(kenh);
    }

    public synchronized void guiLichSu(KenhGui kenh) {
        List<NuocDi> ls = van.lichSu();
        ls.stream().map(GiaoThuc::lichSu).forEach(kenh::gui);
        kenh.gui(GiaoThuc.hetLichSu(ls.size()));
    }

    /**
     * Một người chơi rời ván (ngắt kết nối hoặc đi ghép ván khác). Nếu ván đang chơi thì bên còn lại thắng.
     * @return true khi cả hai người chơi đã rời, phiên có thể bỏ khỏi danh sách ván
     */
    public synchronized boolean nguoiChoiRoi(QuanCo quan) {
        daRoi.add(quan);
        dongYChoiLai.clear();
        boolean dangChoi = van.boCuoc(quan).laThanhCong();
        if (daBatDau) {
            phat(GiaoThuc.tin(ten(quan) + " da roi van"));
            if (dangChoi) phat(GiaoThuc.ketThuc(van.trangThai()));
        }
        return daRoi.size() == 2;
    }

    /** Một dòng tóm tắt cho lệnh DSVAN. */
    public synchronized String moTa() {
        return GiaoThuc.VAN + " " + ma + " " + tenX + " " + tenO + " "
                + van.trangThai() + " " + van.lichSu().size();
    }

    private String ten(QuanCo quan) {
        return quan == QuanCo.X ? tenX : tenO;
    }

    // Phát một dòng cho hai người chơi còn ở lại và mọi người xem.
    private void phat(String dong) {
        if (!daRoi.contains(QuanCo.X)) kenhX.gui(dong);
        if (!daRoi.contains(QuanCo.O)) kenhO.gui(dong);
        for (KenhGui k : nguoiXem) {
            k.gui(dong);
        }
    }
}
