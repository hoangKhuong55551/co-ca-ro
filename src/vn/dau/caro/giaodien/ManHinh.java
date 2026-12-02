package vn.dau.caro.giaodien;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import vn.dau.caro.mang.GiaoThuc;
import vn.dau.caro.model.BanCo;
import vn.dau.caro.model.NuocDi;
import vn.dau.caro.model.QuanCo;
import vn.dau.caro.model.TrangThaiVan;

// F13: đổi từng dòng giao thức máy chủ gửi về thành chữ cho người chơi đọc, và giữ một
// bản bàn cờ ở máy khách để vẽ lại sau mỗi nước. Không đụng tới socket nên kiểm thử được riêng.
public class ManHinh {
    public static final String HUONG_DAN = """
            Cac lenh:
              TEN <ten>          dat ten (chu, so, gach duoi)
              GHEP               vao hang cho ghep cap
              DANH <hang> <cot>  danh mot nuoc, hang va cot tu 0 den 14 (viet tat: D 7 7)
              LICHSU             xem lich su nuoc di cua van
              CHOILAI            de nghi choi lai khi van da ket thuc
              DSVAN              liet ke cac van dang co
              XEM <maVan>        xem mot van theo thoi gian thuc
              THOAT              ngat ket noi
            """;

    private final BanCo ban = new BanCo();
    private final List<NuocDi> lichSuDangNhan = new ArrayList<>();
    private QuanCo quanCuaToi;   // null khi chưa vào ván hoặc chỉ xem

    /** Nhận một dòng từ máy chủ, trả về đoạn văn bản cần in ra màn hình. */
    public synchronized String xuLyDong(String dong) {
        String[] p = dong.strip().split("\\s+");
        return switch (p[0]) {
            case GiaoThuc.CHAO -> "Da ket noi may chu, ten tam cua ban: " + phan(p, 1) + "\n" + HUONG_DAN;
            case GiaoThuc.CHO -> "Dang cho doi thu...";
            case GiaoThuc.BATDAU -> {
                ban.xoa();
                quanCuaToi = QuanCo.tu(phan(p, 2)).orElse(null);
                yield "Van #" + phan(p, 1) + " bat dau. Ban cam quan " + phan(p, 2)
                        + ", doi thu: " + phan(p, 3) + "\n" + ban.ve();
            }
            case GiaoThuc.XEMVAN -> {
                ban.xoa();
                quanCuaToi = null;
                yield "Dang xem van #" + phan(p, 1) + ": " + phan(p, 2) + " (X) dau voi " + phan(p, 3) + " (O)";
            }
            case GiaoThuc.NUOC -> {
                Optional<NuocDi> n = GiaoThuc.docNuoc(p);
                n.ifPresent(this::datLenBan);
                yield n.map(x -> ban.ve() + moTaNuoc(x)).orElse(dong);
            }
            case GiaoThuc.LS -> {
                Optional<NuocDi> n = GiaoThuc.docNuoc(p);
                n.ifPresent(x -> {
                    datLenBan(x);
                    lichSuDangNhan.add(x);
                });
                yield "";
            }
            case GiaoThuc.HETLS -> {
                StringBuilder sb = new StringBuilder("Lich su (" + lichSuDangNhan.size() + " nuoc):\n");
                lichSuDangNhan.stream().map(ManHinh::moTaNuoc).forEach(s -> sb.append("  ").append(s).append('\n'));
                lichSuDangNhan.clear();
                yield sb + ban.ve();
            }
            case GiaoThuc.LUOT -> {
                boolean cuaToi = quanCuaToi != null && quanCuaToi.name().equals(phan(p, 1));
                yield "Luot cua " + phan(p, 1) + (cuaToi ? " (toi ban, go DANH <hang> <cot>)" : "");
            }
            case GiaoThuc.KETTHUC -> "Het van: " + moTaTrangThai(phan(p, 1));
            case GiaoThuc.VANMOI -> {
                ban.xoa();
                yield "Van moi bat dau, X di truoc.\n" + ban.ve();
            }
            case GiaoThuc.LOI -> "[LOI] " + phanConLai(dong, 2);
            case GiaoThuc.HETDS -> "Co " + phan(p, 1) + " van, go XEM <maVan> de xem";
            case GiaoThuc.TIN -> "* " + phanConLai(dong, 1);
            case GiaoThuc.TAMBIET -> "Tam biet.";
            default -> dong;
        };
    }

    private void datLenBan(NuocDi n) {
        if (ban.oTrong(n.hang(), n.cot())) {
            ban.dat(n.hang(), n.cot(), n.quan());
        }
    }

    private static String moTaNuoc(NuocDi n) {
        return "Nuoc " + n.stt() + ": " + n.quan() + " danh (" + n.hang() + "," + n.cot() + ")";
    }

    private static String moTaTrangThai(String ten) {
        for (TrangThaiVan t : TrangThaiVan.values()) {
            if (t.name().equals(ten)) return t.moTa();
        }
        return ten;
    }

    private static String phan(String[] p, int i) {
        return i < p.length ? p[i] : "?";
    }

    // Bỏ qua n từ đầu của dòng, giữ nguyên phần còn lại.
    private static String phanConLai(String dong, int n) {
        String[] p = dong.strip().split("\\s+", n + 1);
        return p.length > n ? p[n] : "";
    }
}
