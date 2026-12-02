package vn.dau.caro.giaodien;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import vn.dau.caro.mang.GiaoThuc;
import vn.dau.caro.model.BanCo;
import vn.dau.caro.model.NuocDi;
import vn.dau.caro.model.QuanCo;

// F15: máy khách đồ hoạ. Bấm chuột vào bàn để đánh, nước của đối thủ hiện ngay.
// Dùng đúng giao thức văn bản của máy khách dòng lệnh, nên hai loại máy khách chơi được với nhau.
// Một luồng phụ đọc socket; mọi thay đổi giao diện đều đưa về luồng giao diện bằng invokeLater.
public class MayKhachDoHoa extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final Color MAU_NEN_BAN = new Color(0xEBD3A0);
    private static final Color MAU_LUOI = new Color(0x7A5B32);
    private static final Color MAU_X = new Color(0x1D4E9E);
    private static final Color MAU_O = new Color(0xC0392B);
    private static final Color MAU_NUOC_CUOI = new Color(0xFFF176);
    private static final Color MAU_LOI = new Color(0xB3261E);
    private static final Color MAU_CHU = new Color(0x202124);

    private final TrangThaiKhach trangThai = new TrangThaiKhach();
    private final BangVe bangVe = new BangVe();

    private final JTextField oMay = new JTextField("localhost", 10);
    private final JTextField oCong = new JTextField(String.valueOf(GiaoThuc.CONG_MAC_DINH), 5);
    private final JTextField oTen = new JTextField(10);
    private final JButton nutKetNoi = new JButton("Kết nối");
    private final JButton nutGhep = new JButton("Ghép cặp");
    private final JButton nutChoiLai = new JButton("Chơi lại");
    private final JButton nutLamMoi = new JButton("Làm mới");
    private final JButton nutXem = new JButton("Xem ván đã chọn");
    private final JLabel nhanTrangThai = new JLabel("Chưa kết nối", JLabel.CENTER);
    private final JLabel nhanThongBao = new JLabel(" ", JLabel.CENTER);
    private final JLabel nhanNguoiChoi = new JLabel(" ");
    private final DefaultListModel<String> moHinhNuoc = new DefaultListModel<>();
    private final JList<String> dsNuoc = new JList<>(moHinhNuoc);
    private final DefaultListModel<TrangThaiKhach.VanDangCo> moHinhVan = new DefaultListModel<>();
    private final JList<TrangThaiKhach.VanDangCo> dsVan = new JList<>(moHinhVan);

    private volatile PrintWriter out;   // null khi chưa kết nối
    private volatile Socket socket;

    public MayKhachDoHoa(String may, int cong, String ten) {
        super("Cờ caro qua mạng");
        oMay.setText(may);
        oCong.setText(String.valueOf(cong));
        oTen.setText(ten);
        dungGiaoDien();
        ganSuKien();
        capNhat();
    }

    private void dungGiaoDien() {
        JPanel thanhKetNoi = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        thanhKetNoi.add(new JLabel("Máy chủ"));
        thanhKetNoi.add(oMay);
        thanhKetNoi.add(new JLabel("Cổng"));
        thanhKetNoi.add(oCong);
        thanhKetNoi.add(new JLabel("Tên"));
        thanhKetNoi.add(oTen);
        thanhKetNoi.add(nutKetNoi);
        thanhKetNoi.add(nutGhep);
        thanhKetNoi.add(nutChoiLai);

        nhanTrangThai.setFont(nhanTrangThai.getFont().deriveFont(Font.BOLD, 20f));
        nhanTrangThai.setForeground(MAU_CHU);
        nhanThongBao.setFont(nhanThongBao.getFont().deriveFont(13f));
        JPanel khungTrangThai = new JPanel(new GridLayout(2, 1));
        khungTrangThai.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        khungTrangThai.add(nhanTrangThai);
        khungTrangThai.add(nhanThongBao);

        JPanel phiaTren = new JPanel(new BorderLayout());
        phiaTren.add(thanhKetNoi, BorderLayout.NORTH);
        phiaTren.add(khungTrangThai, BorderLayout.SOUTH);

        dsNuoc.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JPanel khungNuoc = new JPanel(new BorderLayout(0, 4));
        khungNuoc.setBorder(BorderFactory.createTitledBorder("Lịch sử nước đi"));
        khungNuoc.add(nhanNguoiChoi, BorderLayout.NORTH);
        khungNuoc.add(new JScrollPane(dsNuoc), BorderLayout.CENTER);

        dsVan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel nutVan = new JPanel(new GridLayout(1, 2, 6, 0));
        nutVan.add(nutLamMoi);
        nutVan.add(nutXem);
        JPanel khungVan = new JPanel(new BorderLayout(0, 4));
        khungVan.setBorder(BorderFactory.createTitledBorder("Các ván đang có (để xem)"));
        khungVan.add(new JScrollPane(dsVan), BorderLayout.CENTER);
        khungVan.add(nutVan, BorderLayout.SOUTH);

        JPanel phiaPhai = new JPanel(new GridLayout(2, 1, 0, 6));
        phiaPhai.setPreferredSize(new Dimension(290, 0));
        phiaPhai.setBorder(BorderFactory.createEmptyBorder(0, 6, 6, 6));
        phiaPhai.add(khungNuoc);
        phiaPhai.add(khungVan);

        JPanel khungBan = new JPanel(new BorderLayout());
        khungBan.setBorder(BorderFactory.createEmptyBorder(0, 6, 6, 0));
        khungBan.add(bangVe, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(phiaTren, BorderLayout.NORTH);
        add(khungBan, BorderLayout.CENTER);
        add(phiaPhai, BorderLayout.EAST);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        setMinimumSize(getSize());
        setLocationByPlatform(true);
    }

    private void ganSuKien() {
        nutKetNoi.addActionListener(e -> {
            if (out == null) ketNoi();
            else ngat();
        });
        oTen.addActionListener(e -> {
            if (out == null) ketNoi();
        });
        nutGhep.addActionListener(e -> gui("GHEP"));
        nutChoiLai.addActionListener(e -> gui("CHOILAI"));
        nutLamMoi.addActionListener(e -> lamMoiDanhSachVan());
        nutXem.addActionListener(e -> {
            TrangThaiKhach.VanDangCo van = dsVan.getSelectedValue();
            if (van != null) gui("XEM " + van.ma());
        });
        dsVan.addListSelectionListener(e -> capNhatNut());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                ngat();
            }
        });
    }

    // ----- Mạng -----

    void ketNoi() {
        String may = oMay.getText().strip();
        String ten = oTen.getText().strip();
        Optional<Integer> cong = GiaoThuc.soNguyen(oCong.getText().strip());
        if (may.isEmpty() || cong.isEmpty()) {
            baoLoi("Nhập địa chỉ máy chủ và cổng (số nguyên)");
            return;
        }
        if (!ten.matches("[A-Za-z0-9_]{1,20}")) {
            baoLoi("Tên chỉ gồm chữ không dấu, số, gạch dưới, dài 1 đến 20 ký tự");
            return;
        }
        nutKetNoi.setEnabled(false);
        nhanTrangThai.setText("Đang kết nối...");
        nhanThongBao.setText(" ");
        Thread luong = new Thread(() -> docMayChu(may, cong.get(), ten), "doc-may-chu");
        luong.setDaemon(true);
        luong.start();
    }

    // Chạy trên luồng phụ: mở socket, gửi tên, rồi đọc từng dòng cho tới khi mất kết nối.
    private void docMayChu(String may, int cong, String ten) {
        String lyDo = "Máy chủ đã đóng kết nối";
        try (Socket s = new Socket(may, cong);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter w = new PrintWriter(
                     new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {
            socket = s;
            out = w;
            w.println("TEN " + ten);
            SwingUtilities.invokeLater(() -> {
                trangThai.datTen(ten);
                lamMoiDanhSachVan();
                capNhat();
            });
            String d;
            while ((d = in.readLine()) != null) {
                String dong = d;
                SwingUtilities.invokeLater(() -> nhanDong(dong));
            }
        } catch (IOException e) {
            lyDo = out == null
                    ? "Không kết nối được tới " + may + ":" + cong + " (" + e.getMessage() + ")"
                    : "Đã ngắt kết nối";
        } finally {
            out = null;
            socket = null;
            String thongBao = lyDo;
            SwingUtilities.invokeLater(() -> {
                trangThai.matKetNoi();
                capNhat();
                baoLoi(thongBao);
            });
        }
    }

    private void nhanDong(String dong) {
        trangThai.nhan(dong);
        // Ván vừa hết hoặc vừa bắt đầu thì danh sách ván của máy chủ đã đổi.
        if (dong.startsWith(GiaoThuc.KETTHUC) || dong.startsWith(GiaoThuc.BATDAU)) lamMoiDanhSachVan();
        capNhat();
    }

    void gui(String dong) {
        PrintWriter w = out;
        if (w != null) w.println(dong);
    }

    private void lamMoiDanhSachVan() {
        gui("DSVAN");
    }

    // Đóng socket làm luồng đọc thoát khỏi readLine; phần dọn dẹp nằm trong docMayChu.
    private void ngat() {
        gui("THOAT");
        Socket s = socket;
        if (s != null) {
            try {
                s.close();
            } catch (IOException e) {
                System.err.println("Khong dong duoc socket: " + e.getMessage());
            }
        }
    }

    // ----- Hiển thị -----

    private void baoLoi(String noiDung) {
        nhanThongBao.setForeground(MAU_LOI);
        nhanThongBao.setText(noiDung);
    }

    // Vẽ lại toàn bộ cửa sổ theo trạng thái hiện tại.
    private void capNhat() {
        boolean daNoi = out != null;
        nhanTrangThai.setText(daNoi ? trangThai.moTa() : "Chưa kết nối");
        nhanThongBao.setForeground(trangThai.thongBaoLaLoi() ? MAU_LOI : MAU_CHU);
        nhanThongBao.setText(trangThai.thongBao().isEmpty() ? " " : trangThai.thongBao());

        boolean coVan = trangThai.giaiDoan() == TrangThaiKhach.GiaiDoan.TRONG_VAN
                || trangThai.giaiDoan() == TrangThaiKhach.GiaiDoan.HET_VAN;
        nhanNguoiChoi.setText(coVan
                ? "<html><font color='#1D4E9E'><b>X</b></font> " + trangThai.tenX()
                        + " &nbsp;·&nbsp; <font color='#C0392B'><b>O</b></font> " + trangThai.tenO() + "</html>"
                : " ");

        moHinhNuoc.clear();
        for (NuocDi n : trangThai.cacNuoc()) {
            moHinhNuoc.addElement(String.format("%3d.  %s  (%d, %d)", n.stt(), n.quan(), n.hang(), n.cot()));
        }
        if (!moHinhNuoc.isEmpty()) dsNuoc.ensureIndexIsVisible(moHinhNuoc.size() - 1);

        TrangThaiKhach.VanDangCo dangChon = dsVan.getSelectedValue();
        moHinhVan.clear();
        for (TrangThaiKhach.VanDangCo v : trangThai.cacVan()) {
            moHinhVan.addElement(v);
        }
        if (dangChon != null) dsVan.setSelectedValue(dangChon, false);

        capNhatNut();
        bangVe.repaint();
    }

    private void capNhatNut() {
        boolean daNoi = out != null;
        TrangThaiKhach.GiaiDoan gd = trangThai.giaiDoan();
        boolean dangChoiDo = gd == TrangThaiKhach.GiaiDoan.TRONG_VAN && !trangThai.dangXem();
        nutKetNoi.setEnabled(true);
        nutKetNoi.setText(daNoi ? "Ngắt" : "Kết nối");
        oMay.setEnabled(!daNoi);
        oCong.setEnabled(!daNoi);
        oTen.setEnabled(!daNoi);
        nutGhep.setEnabled(daNoi && gd != TrangThaiKhach.GiaiDoan.DANG_CHO && !dangChoiDo);
        nutChoiLai.setEnabled(daNoi && gd == TrangThaiKhach.GiaiDoan.HET_VAN && !trangThai.dangXem());
        nutLamMoi.setEnabled(daNoi);
        nutXem.setEnabled(daNoi && dsVan.getSelectedValue() != null
                && gd != TrangThaiKhach.GiaiDoan.DANG_CHO && !dangChoiDo);
    }

    // Bàn cờ 15x15: tự vẽ lưới, quân cờ, ô vừa đánh; bấm chuột vào ô trống để đánh.
    private class BangVe extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final int LE = 28;       // chỗ cho số hàng, số cột
        private static final int O_TOI_THIEU = 34;

        private int hangDangTro = -1;
        private int cotDangTro = -1;

        BangVe() {
            int canh = LE + BanCo.KICH_THUOC * O_TOI_THIEU + 8;
            setPreferredSize(new Dimension(canh, canh));
            MouseAdapter chuot = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int h = hangTai(e.getY());
                    int c = cotTai(e.getX());
                    if (trangThai.toiLuotToi() && trangThai.ban().oTrong(h, c)) {
                        gui("DANH " + h + " " + c);
                    }
                }

                @Override
                public void mouseMoved(MouseEvent e) {
                    datOTro(hangTai(e.getY()), cotTai(e.getX()));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    datOTro(-1, -1);
                }
            };
            addMouseListener(chuot);
            addMouseMotionListener(chuot);
        }

        private int canhO() {
            return Math.max(8, (Math.min(getWidth(), getHeight()) - LE - 8) / BanCo.KICH_THUOC);
        }

        private int hangTai(int y) {
            return y < LE ? -1 : (y - LE) / canhO();
        }

        private int cotTai(int x) {
            return x < LE ? -1 : (x - LE) / canhO();
        }

        private void datOTro(int h, int c) {
            if (h != hangDangTro || c != cotDangTro) {
                hangDangTro = h;
                cotDangTro = c;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int o = canhO();
            int canh = o * BanCo.KICH_THUOC;
            BanCo ban = trangThai.ban();

            g.setColor(MAU_NEN_BAN);
            g.fillRect(LE, LE, canh, canh);

            trangThai.nuocCuoi().ifPresent(n -> {
                g.setColor(MAU_NUOC_CUOI);
                g.fillRect(LE + n.cot() * o, LE + n.hang() * o, o, o);
            });

            // Ô đang trỏ chuột, chỉ khi tới lượt mình và ô còn trống.
            if (trangThai.toiLuotToi() && ban.oTrong(hangDangTro, cotDangTro)) {
                Color mau = trangThai.quanCuaToi().orElse(QuanCo.X) == QuanCo.X ? MAU_X : MAU_O;
                g.setColor(new Color(mau.getRed(), mau.getGreen(), mau.getBlue(), 45));
                g.fillRect(LE + cotDangTro * o, LE + hangDangTro * o, o, o);
            }

            g.setColor(MAU_LUOI);
            g.setStroke(new BasicStroke(1f));
            for (int i = 0; i <= BanCo.KICH_THUOC; i++) {
                g.drawLine(LE + i * o, LE, LE + i * o, LE + canh);
                g.drawLine(LE, LE + i * o, LE + canh, LE + i * o);
            }

            g.setFont(getFont().deriveFont(11f));
            g.setColor(MAU_CHU);
            for (int i = 0; i < BanCo.KICH_THUOC; i++) {
                String so = String.valueOf(i);
                int rong = g.getFontMetrics().stringWidth(so);
                g.drawString(so, LE + i * o + (o - rong) / 2, LE - 8);
                g.drawString(so, LE - 8 - rong, LE + i * o + o / 2 + 4);
            }

            g.setStroke(new BasicStroke(Math.max(2.5f, o / 9f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int dem = Math.max(5, o / 5);
            for (int h = 0; h < BanCo.KICH_THUOC; h++) {
                for (int c = 0; c < BanCo.KICH_THUOC; c++) {
                    Optional<QuanCo> quan = ban.quanTai(h, c);
                    if (quan.isEmpty()) continue;
                    int x = LE + c * o + dem;
                    int y = LE + h * o + dem;
                    int d = o - 2 * dem;
                    if (quan.get() == QuanCo.X) {
                        g.setColor(MAU_X);
                        g.drawLine(x, y, x + d, y + d);
                        g.drawLine(x + d, y, x, y + d);
                    } else {
                        g.setColor(MAU_O);
                        g.drawOval(x, y, d, d);
                    }
                }
            }
            g.dispose();
        }
    }

    public static void main(String[] args) {
        String may = args.length > 0 ? args[0] : "localhost";
        int cong = args.length > 1
                ? GiaoThuc.soNguyen(args[1]).orElse(GiaoThuc.CONG_MAC_DINH)
                : GiaoThuc.CONG_MAC_DINH;
        String ten = args.length > 2 ? args[2] : "";
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
                System.err.println("Dung giao dien mac dinh: " + e.getMessage());
            }
            MayKhachDoHoa cuaSo = new MayKhachDoHoa(may, cong, ten);
            cuaSo.setVisible(true);
            if (!ten.isEmpty()) cuaSo.ketNoi();   // có tên sẵn thì kết nối luôn
        });
    }
}
