package vn.dau.caro.model;

// Dùng chung cho mọi chức năng: mã của từng kiểu thất bại, đi kèm KetQua.ThatBai.
public enum MaLoi {
    SAI_CU_PHAP("lenh sai cu phap"),
    TEN_KHONG_HOP_LE("ten chi gom chu, so, gach duoi, dai 1-20 ky tu"),
    SAI_LUOT("chua toi luot cua ban"),
    NGOAI_BAN("o nam ngoai ban 15x15 (hang, cot tu 0 den 14)"),
    O_DA_CO_QUAN("o nay da co quan"),
    VAN_DA_KET_THUC("van da ket thuc"),
    VAN_CHUA_KET_THUC("van chua ket thuc"),
    CHUA_VAO_VAN("ban chua o trong van nao"),
    DANG_TRONG_VAN("ban dang choi mot van chua ket thuc"),
    DANG_CHO_GHEP("ban dang cho ghep cap"),
    HANG_CHO_DAY("hang cho ghep cap da day"),
    KHONG_TIM_THAY_VAN("khong tim thay van"),
    DOI_THU_DA_ROI("doi thu da roi van");

    private final String moTa;

    MaLoi(String moTa) {
        this.moTa = moTa;
    }

    public String moTa() {
        return moTa;
    }
}
