package vn.dau.caro.model;

import java.util.Optional;

// F01: quân cờ của hai bên, X luôn đi trước.
public enum QuanCo {
    X('X'), O('O');

    private final char kyHieu;

    QuanCo(char kyHieu) {
        this.kyHieu = kyHieu;
    }

    public char kyHieu() {
        return kyHieu;
    }

    public QuanCo doiThu() {
        return this == X ? O : X;
    }

    /** Đọc quân cờ từ chữ trong giao thức; chữ lạ thì trả về rỗng. */
    public static Optional<QuanCo> tu(String chu) {
        if ("X".equalsIgnoreCase(chu)) return Optional.of(X);
        if ("O".equalsIgnoreCase(chu)) return Optional.of(O);
        return Optional.empty();
    }
}
