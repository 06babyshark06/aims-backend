package com.group.four.aimsbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponseDTO extends ProductDTO {
    private String createdAt;
    private String updatedAt;
    private String createdBy;
    private String updatedBy;
}
