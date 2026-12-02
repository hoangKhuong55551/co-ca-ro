package vn.dau.caro.giaodien;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import vn.dau.caro.mang.GiaoThuc;

// F13: máy khách dòng lệnh. Luồng chính đọc bàn phím và gửi lệnh; một luồng phụ đọc
// dòng máy chủ gửi về để nước đi của đối thủ hiện ra ngay, không phải chờ mình gõ.
public class MayKhach {

    public static void main(String[] args) {
        String may = args.length > 0 ? args[0] : "localhost";
        int cong = args.length > 1
                ? GiaoThuc.soNguyen(args[1]).orElse(GiaoThuc.CONG_MAC_DINH)
                : GiaoThuc.CONG_MAC_DINH;

        try (Socket socket = new Socket(may, cong);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader banPhim = new BufferedReader(new InputStreamReader(System.in))) {

            ManHinh manHinh = new ManHinh();
            Thread luongDoc = new Thread(() -> docMayChu(in, manHinh), "doc-may-chu");
            luongDoc.setDaemon(true);
            luongDoc.start();

            String dong;
            while (luongDoc.isAlive() && (dong = banPhim.readLine()) != null) {
                if (dong.isBlank()) continue;
                out.println(dong);
                if (dong.strip().equalsIgnoreCase("THOAT")) break;
            }
            luongDoc.join(1000);
        } catch (IOException e) {
            System.err.println("Khong ket noi duoc toi " + may + ":" + cong + ": " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void docMayChu(BufferedReader in, ManHinh manHinh) {
        try {
            String dong;
            while ((dong = in.readLine()) != null) {
                String hien = manHinh.xuLyDong(dong);
                if (!hien.isEmpty()) System.out.println(hien);
            }
            System.out.println("May chu da dong ket noi. Nhan Enter de thoat.");
        } catch (IOException e) {
            System.out.println("Mat ket noi voi may chu: " + e.getMessage() + ". Nhan Enter de thoat.");
        }
    }
}
