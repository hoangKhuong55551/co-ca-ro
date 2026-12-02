package vn.dau.caro.model;

import java.util.Optional;

// F02, F03: bàn 15x15 bằng mảng hai chiều và phép kiểm năm quân liên tiếp.
// Lớp này không tự đồng bộ; VanCo giữ khoá khi dùng nó.
public class BanCo {
    public static final int KICH_THUOC = 15;
    public static final int SO_QUAN_THANG = 5;

    // Bốn hướng cần kiểm: ngang, dọc, chéo xuôi, chéo ngược.
    private static final int[][] HUONG = { {0, 1}, {1, 0}, {1, 1}, {1, -1} };

    private final QuanCo[][] o = new QuanCo[KICH_THUOC][KICH_THUOC];
    private int soQuan = 0;

    public boolean trongBan(int hang, int cot) {
        return hang >= 0 && hang < KICH_THUOC && cot >= 0 && cot < KICH_THUOC;
    }

    public Optional<QuanCo> quanTai(int hang, int cot) {
        return trongBan(hang, cot) ? Optional.ofNullable(o[hang][cot]) : Optional.empty();
    }

    public boolean oTrong(int hang, int cot) {
        return trongBan(hang, cot) && o[hang][cot] == null;
    }

    /** Đặt quân vào ô trống. Gọi sai (ngoài bàn, ô đã có quân) là lỗi của người lập trình. */
    public void dat(int hang, int cot, QuanCo quan) {
        if (quan == null || !oTrong(hang, cot)) {
            throw new IllegalArgumentException("khong dat duoc quan tai (" + hang + "," + cot + ")");
        }
        o[hang][cot] = quan;
        soQuan++;
    }

    public boolean day() {
        return soQuan == KICH_THUOC * KICH_THUOC;
    }

    public int soQuan() {
        return soQuan;
    }

    /** Quân tại (hang, cot) có nằm trong một dãy từ năm quân cùng loại trở lên hay không. */
    public boolean coNamLienTiep(int hang, int cot) {
        if (!trongBan(hang, cot) || o[hang][cot] == null) return false;
        for (int[] h : HUONG) {
            int dai = 1 + dem(hang, cot, h[0], h[1]) + dem(hang, cot, -h[0], -h[1]);
            if (dai >= SO_QUAN_THANG) return true;
        }
        return false;
    }

    // Đếm số quân cùng loại nối tiếp từ ô kế bên theo một chiều.
    private int dem(int hang, int cot, int dHang, int dCot) {
        QuanCo quan = o[hang][cot];
        int n = 0;
        int h = hang + dHang, c = cot + dCot;
        while (trongBan(h, c) && o[h][c] == quan) {
            n++;
            h += dHang;
            c += dCot;
        }
        return n;
    }

    public void xoa() {
        for (QuanCo[] hang : o) {
            java.util.Arrays.fill(hang, null);
        }
        soQuan = 0;
    }

    /** Vẽ bàn cờ dạng văn bản, có số hàng và số cột. */
    public String ve() {
        StringBuilder sb = new StringBuilder("   ");
        for (int c = 0; c < KICH_THUOC; c++) {
            sb.append(String.format("%2d ", c));
        }
        sb.append('\n');
        for (int h = 0; h < KICH_THUOC; h++) {
            sb.append(String.format("%2d ", h));
            for (int c = 0; c < KICH_THUOC; c++) {
                sb.append(' ').append(o[h][c] == null ? '.' : o[h][c].kyHieu()).append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
