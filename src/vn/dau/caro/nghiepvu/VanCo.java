package vn.dau.caro.nghiepvu;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import vn.dau.caro.model.BanCo;
import vn.dau.caro.model.KetQua;
import vn.dau.caro.model.MaLoi;
import vn.dau.caro.model.NuocDi;
import vn.dau.caro.model.QuanCo;
import vn.dau.caro.model.TrangThaiVan;

// F03-F06, F11: luật của một ván cờ (luân phiên, thắng, hoà, lịch sử, bỏ cuộc, chơi lại).
// Không biết gì về mạng hay giao diện. Mọi phương thức đều synchronized vì hai luồng
// của hai người chơi cùng gọi vào một ván.
public class VanCo {
    private final BanCo ban = new BanCo();
    private final List<NuocDi> lichSu = new ArrayList<>();
    private QuanCo luot = QuanCo.X;
    private TrangThaiVan trangThai = TrangThaiVan.DANG_CHOI;

    public synchronized KetQua<NuocDi> danhNuoc(QuanCo quan, int hang, int cot) {
        if (trangThai.daKetThuc()) return KetQua.thatBai(MaLoi.VAN_DA_KET_THUC);
        if (quan != luot) return KetQua.thatBai(MaLoi.SAI_LUOT);
        if (!ban.trongBan(hang, cot)) return KetQua.thatBai(MaLoi.NGOAI_BAN);
        if (!ban.oTrong(hang, cot)) return KetQua.thatBai(MaLoi.O_DA_CO_QUAN);

        ban.dat(hang, cot, quan);
        NuocDi nuoc = new NuocDi(lichSu.size() + 1, quan, hang, cot);
        lichSu.add(nuoc);

        if (ban.coNamLienTiep(hang, cot)) {
            trangThai = TrangThaiVan.thangCua(quan);
        } else if (ban.day()) {
            trangThai = TrangThaiVan.HOA;
        } else {
            luot = luot.doiThu();
        }
        return KetQua.thanhCong(nuoc);
    }

    /** Một bên rời ván giữa chừng: bên còn lại thắng. */
    public synchronized KetQua<TrangThaiVan> boCuoc(QuanCo quan) {
        if (trangThai.daKetThuc()) return KetQua.thatBai(MaLoi.VAN_DA_KET_THUC);
        trangThai = TrangThaiVan.thangCua(quan.doiThu());
        return KetQua.thanhCong(trangThai);
    }

    /** Xoá bàn để chơi ván mới, chỉ được khi ván hiện tại đã kết thúc. X đi trước. */
    public synchronized KetQua<TrangThaiVan> choiLai() {
        if (!trangThai.daKetThuc()) return KetQua.thatBai(MaLoi.VAN_CHUA_KET_THUC);
        ban.xoa();
        lichSu.clear();
        luot = QuanCo.X;
        trangThai = TrangThaiVan.DANG_CHOI;
        return KetQua.thanhCong(trangThai);
    }

    public synchronized TrangThaiVan trangThai() {
        return trangThai;
    }

    public synchronized QuanCo luot() {
        return luot;
    }

    /** Bản sao bất biến của lịch sử, theo đúng thứ tự đã đánh. */
    public synchronized List<NuocDi> lichSu() {
        return List.copyOf(lichSu);
    }

    public synchronized Optional<NuocDi> nuocCuoi() {
        return lichSu.isEmpty() ? Optional.empty() : Optional.of(lichSu.get(lichSu.size() - 1));
    }

    /** Thống kê số nước đã đi của mỗi bên. */
    public synchronized Map<QuanCo, Long> demNuocTheoQuan() {
        return lichSu.stream()
                .collect(Collectors.groupingBy(NuocDi::quan, Collectors.counting()));
    }

    public synchronized String veBan() {
        return ban.ve();
    }
}
