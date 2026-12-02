package vn.dau.caro.mang;

// F09: nơi nhận một dòng thông điệp. PhienVan chỉ biết giao tiếp này, nên kiểm thử
// điều phối ván được bằng kênh giả, không cần mở socket.
@FunctionalInterface
public interface KenhGui {
    void gui(String dong);
}
