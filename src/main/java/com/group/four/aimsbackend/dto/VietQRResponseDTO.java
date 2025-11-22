package com.group.four.aimsbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VietQRResponseDTO {
    private String code;
    private String desc;
    private VietQRData data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VietQRData {
        private String qrCode;
        private String qrDataURL;
    }
}
