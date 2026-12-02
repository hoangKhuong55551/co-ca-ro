package vn.dau.caro.nghiepvu;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.function.Predicate;

import vn.dau.caro.model.KetQua;
import vn.dau.caro.model.MaLoi;

// F07: ghép cặp bằng BlockingQueue (kỹ thuật bắt buộc của đề). Tổng quát theo T để
// kiểm thử được bằng String, không cần socket. Chỉ một luồng ghép cặp gọi layCap().
public class PhongGhepCap<T> {

    public record Cap<T>(T thuNhat, T thuHai) { }

    private final BlockingQueue<T> hangCho;
    private final Predicate<T> conSong;

    /**
     * @param sucChua số người chờ tối đa
     * @param conSong trả false cho người đã ngắt kết nối trong lúc chờ
     */
    public PhongGhepCap(int sucChua, Predicate<T> conSong) {
        this.hangCho = new ArrayBlockingQueue<>(sucChua);
        this.conSong = conSong;
    }

    /** Vào hàng chờ, không chặn. Trả về số người đang chờ sau khi vào. */
    public KetQua<Integer> xepHang(T nguoi) {
        if (!hangCho.offer(nguoi)) return KetQua.thatBai(MaLoi.HANG_CHO_DAY);
        return KetQua.thanhCong(hangCho.size());
    }

    /** Người chờ rời hàng (ngắt kết nối). False nếu người đó không còn trong hàng. */
    public boolean roiHang(T nguoi) {
        return hangCho.remove(nguoi);
    }

    /**
     * Chặn cho tới khi có hai người còn sống, theo thứ tự vào hàng.
     * Người đã ngắt kết nối trong lúc chờ bị bỏ qua.
     */
    public Cap<T> layCap() throws InterruptedException {
        T a = hangCho.take();
        while (true) {
            T b = hangCho.take();
            if (!conSong.test(a)) {
                a = b;
                continue;
            }
            if (!conSong.test(b)) continue;
            return new Cap<>(a, b);
        }
    }

    public int soNguoiCho() {
        return hangCho.size();
    }
}
