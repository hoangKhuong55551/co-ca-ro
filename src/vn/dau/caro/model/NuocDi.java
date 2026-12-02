package vn.dau.caro.model;

// F05: một dòng trong lịch sử nước đi; record bất biến nên chia sẻ giữa các luồng an toàn.
public record NuocDi(int stt, QuanCo quan, int hang, int cot) {
    public NuocDi {
        if (stt < 1) throw new IllegalArgumentException("stt phai >= 1: " + stt);
        if (quan == null) throw new IllegalArgumentException("thieu quan co");
    }
}
