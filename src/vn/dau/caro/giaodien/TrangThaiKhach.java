package vn.dau.caro.giaodien;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import vn.dau.caro.mang.GiaoThuc;
import vn.dau.caro.model.BanCo;
import vn.dau.caro.model.NuocDi;
import vn.dau.caro.model.QuanCo;
import vn.dau.caro.model.TrangThaiVan;

// F15: trạng thái phía máy khách đồ hoạ, dựng lại từ các dòng giao thức máy chủ gửi về.
// Không đụng tới Swing hay socket nên kiểm thử được riêng. Chỉ luồng giao diện gọi vào lớp này.
public class TrangThaiKhach {

    public enum GiaiDoan { CHUA_VAO_VAN, DANG_CHO, TRONG_VAN, HET_VAN }

    /** Một dòng VAN trong danh sách ván của máy chủ. */
    public record VanDangCo(int ma, String tenX, String tenO, String trangThai, int soNuoc) {
        @Override
        public String toString() {
            return "#" + ma + "  " + tenX + " (X) - " + tenO + " (O)  ·  " + soNuoc + " nước";
        }
    }

    private final BanCo ban = new BanCo();
    private final List<NuocDi> cacNuoc = new ArrayList<>();
    private final List<VanDangCo> cacVan = new ArrayList<>();
    private final List<VanDangCo> cacVanDangNhan = new ArrayList<>();
    private GiaiDoan giaiDoan = GiaiDoan.CHUA_VAO_VAN;
    private QuanCo quanCuaToi;        // null khi chưa vào ván hoặc đang xem
    private QuanCo luot;              // null khi không ai được đánh
    private TrangThaiVan ketQua;      // null khi ván chưa kết thúc
    private boolean dangXem;
    private int maVan;
    private String tenX = "";
    private String tenO = "";
    private String tenToi = "";
    private String thongBao = "";
    private boolean thongBaoLaLoi;

    /** Nhận một dòng từ máy chủ và cập nhật trạng thái. Dòng lạ hoặc hỏng bị bỏ qua. */
    public void nhan(String dong) {
        String[] p = dong.strip().split("\\s+");
        switch (p[0]) {
            case GiaoThuc.CHAO -> {
                // Tên tạm của máy chủ chỉ dùng khi người chơi chưa tự đặt tên.
                if (tenToi.isEmpty()) tenToi = phan(p, 1);
            }
            case GiaoThuc.CHO -> {
                giaiDoan = GiaiDoan.DANG_CHO;
                vanMoi();
                quanCuaToi = null;
                dangXem = false;
                datThongBao("", false);
            }
            case GiaoThuc.BATDAU -> {
                vanMoi();
                maVan = GiaoThuc.soNguyen(phan(p, 1)).orElse(0);
                quanCuaToi = QuanCo.tu(phan(p, 2)).orElse(null);
                dangXem = false;
                tenX = quanCuaToi == QuanCo.X ? tenToi : phan(p, 3);
                tenO = quanCuaToi == QuanCo.O ? tenToi : phan(p, 3);
                giaiDoan = GiaiDoan.TRONG_VAN;
                datThongBao("", false);
            }
            case GiaoThuc.XEMVAN -> {
                vanMoi();
                maVan = GiaoThuc.soNguyen(phan(p, 1)).orElse(0);
                quanCuaToi = null;
                dangXem = true;
                tenX = phan(p, 2);
                tenO = phan(p, 3);
                giaiDoan = GiaiDoan.TRONG_VAN;
                datThongBao("", false);
            }
            case GiaoThuc.NUOC, GiaoThuc.LS -> GiaoThuc.docNuoc(p).ifPresent(this::themNuoc);
            case GiaoThuc.LUOT -> luot = QuanCo.tu(phan(p, 1)).orElse(null);
            case GiaoThuc.KETTHUC -> {
                ketQua = docTrangThai(phan(p, 1)).orElse(null);
                luot = null;
                giaiDoan = GiaiDoan.HET_VAN;
            }
            case GiaoThuc.VANMOI -> {
                vanMoi();
                giaiDoan = GiaiDoan.TRONG_VAN;
                datThongBao("", false);
            }
            case GiaoThuc.VAN -> docVan(p).ifPresent(cacVanDangNhan::add);
            case GiaoThuc.HETDS -> {
                // Đủ danh sách rồi mới thay danh sách cũ, để màn hình không bị nháy.
                cacVan.clear();
                cacVan.addAll(cacVanDangNhan);
                cacVanDangNhan.clear();
            }
            case GiaoThuc.LOI -> datThongBao(moTaLoi(phan(p, 1), phanConLai(dong, 2)), true);
            case GiaoThuc.TIN -> datThongBao(phanConLai(dong, 1), false);
            default -> { }
        }
    }

    private void vanMoi() {
        ban.xoa();
        cacNuoc.clear();
        luot = null;
        ketQua = null;
    }

    // Dòng LS lặp lại nước đã có (khi người chơi xem lịch sử) thì bỏ qua.
    private void themNuoc(NuocDi n) {
        if (ban.oTrong(n.hang(), n.cot())) {
            ban.dat(n.hang(), n.cot(), n.quan());
            cacNuoc.add(n);
        }
    }

    private void datThongBao(String noiDung, boolean laLoi) {
        thongBao = noiDung;
        thongBaoLaLoi = laLoi;
    }

    // Đổi mã lỗi của máy chủ thành câu có dấu; mã lạ thì giữ nguyên lời máy chủ gửi.
    private static String moTaLoi(String ma, String loiMayChu) {
        return switch (ma) {
            case "SAI_LUOT" -> "Chưa tới lượt của bạn";
            case "O_DA_CO_QUAN" -> "Ô này đã có quân";
            case "NGOAI_BAN" -> "Ô nằm ngoài bàn cờ";
            case "VAN_DA_KET_THUC" -> "Ván đã kết thúc";
            case "VAN_CHUA_KET_THUC" -> "Ván chưa kết thúc";
            case "CHUA_VAO_VAN" -> "Bạn chưa ở trong ván nào";
            case "DANG_TRONG_VAN" -> "Bạn đang chơi một ván chưa kết thúc";
            case "DANG_CHO_GHEP" -> "Bạn đang chờ ghép cặp";
            case "HANG_CHO_DAY" -> "Hàng chờ ghép cặp đã đầy";
            case "KHONG_TIM_THAY_VAN" -> "Không tìm thấy ván này";
            case "DOI_THU_DA_ROI" -> "Đối thủ đã rời ván";
            default -> loiMayChu;
        };
    }

    private static Optional<TrangThaiVan> docTrangThai(String ten) {
        for (TrangThaiVan t : TrangThaiVan.values()) {
            if (t.name().equals(ten)) return Optional.of(t);
        }
        return Optional.empty();
    }

    private static Optional<VanDangCo> docVan(String[] p) {
        if (p.length != 6) return Optional.empty();
        Optional<Integer> ma = GiaoThuc.soNguyen(p[1]);
        Optional<Integer> soNuoc = GiaoThuc.soNguyen(p[5]);
        if (ma.isEmpty() || soNuoc.isEmpty()) return Optional.empty();
        return Optional.of(new VanDangCo(ma.get(), p[2], p[3], p[4], soNuoc.get()));
    }

    private static String phan(String[] p, int i) {
        return i < p.length ? p[i] : "?";
    }

    private static String phanConLai(String dong, int n) {
        String[] p = dong.strip().split("\\s+", n + 1);
        return p.length > n ? p[n] : "";
    }

    /** Mất kết nối: quay về trạng thái ban đầu, giữ lại bàn cờ để người chơi còn nhìn thấy. */
    public void matKetNoi() {
        giaiDoan = GiaiDoan.CHUA_VAO_VAN;
        luot = null;
        quanCuaToi = null;
        dangXem = false;
        cacVan.clear();
        cacVanDangNhan.clear();
    }

    public boolean toiLuotToi() {
        return giaiDoan == GiaiDoan.TRONG_VAN && quanCuaToi != null && quanCuaToi == luot;
    }

    /** Một câu mô tả tình hình hiện tại để hiện ở đầu cửa sổ. */
    public String moTa() {
        return switch (giaiDoan) {
            case CHUA_VAO_VAN -> "Bấm \"Ghép cặp\" để tìm đối thủ";
            case DANG_CHO -> "Đang chờ đối thủ...";
            case TRONG_VAN -> {
                if (luot == null) yield "Ván #" + maVan;
                if (dangXem) yield "Đang xem ván #" + maVan + " · lượt của " + luot + " (" + ten(luot) + ")";
                yield toiLuotToi()
                        ? "Tới lượt bạn (" + quanCuaToi + ")"
                        : "Chờ " + ten(luot) + " đánh (" + luot + ")";
            }
            case HET_VAN -> {
                if (ketQua == null) yield "Ván đã kết thúc";
                if (ketQua == TrangThaiVan.HOA) yield "Hoà: bàn đã đầy";
                QuanCo thang = ketQua == TrangThaiVan.X_THANG ? QuanCo.X : QuanCo.O;
                if (dangXem || quanCuaToi == null) yield thang + " (" + ten(thang) + ") thắng";
                yield thang == quanCuaToi ? "Bạn thắng!" : "Bạn thua";
            }
        };
    }

    private String ten(QuanCo quan) {
        return quan == QuanCo.X ? tenX : tenO;
    }

    public BanCo ban() {
        return ban;
    }

    public List<NuocDi> cacNuoc() {
        return List.copyOf(cacNuoc);
    }

    public Optional<NuocDi> nuocCuoi() {
        return cacNuoc.isEmpty() ? Optional.empty() : Optional.of(cacNuoc.get(cacNuoc.size() - 1));
    }

    public List<VanDangCo> cacVan() {
        return List.copyOf(cacVan);
    }

    public GiaiDoan giaiDoan() {
        return giaiDoan;
    }

    public Optional<QuanCo> quanCuaToi() {
        return Optional.ofNullable(quanCuaToi);
    }

    public Optional<QuanCo> luot() {
        return Optional.ofNullable(luot);
    }

    public Optional<TrangThaiVan> ketQua() {
        return Optional.ofNullable(ketQua);
    }

    public boolean dangXem() {
        return dangXem;
    }

    public String tenX() {
        return tenX;
    }

    public String tenO() {
        return tenO;
    }

    public void datTen(String ten) {
        tenToi = ten;
    }

    public String thongBao() {
        return thongBao;
    }

    public boolean thongBaoLaLoi() {
        return thongBaoLaLoi;
    }
}
