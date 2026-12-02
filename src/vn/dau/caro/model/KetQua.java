package vn.dau.caro.model;

// Kiểu kết quả dùng chung của cả hệ: mọi phép nghiệp vụ trả về ThanhCong hoặc ThatBai,
// không ném ngoại lệ cho lỗi do người chơi gây ra.
public sealed interface KetQua<T> permits KetQua.ThanhCong, KetQua.ThatBai {

    record ThanhCong<T>(T giaTri) implements KetQua<T> { }

    record ThatBai<T>(MaLoi ma, String lyDo) implements KetQua<T> { }

    static <T> KetQua<T> thanhCong(T giaTri) {
        return new ThanhCong<>(giaTri);
    }

    static <T> KetQua<T> thatBai(MaLoi ma) {
        return new ThatBai<>(ma, ma.moTa());
    }

    static <T> KetQua<T> thatBai(MaLoi ma, String lyDo) {
        return new ThatBai<>(ma, lyDo);
    }

    default boolean laThanhCong() {
        return this instanceof ThanhCong<T>;
    }
}
