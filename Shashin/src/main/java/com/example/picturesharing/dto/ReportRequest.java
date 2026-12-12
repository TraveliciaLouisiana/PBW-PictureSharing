package com.example.picturesharing.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReportRequest {
    private Integer idGambar;
    private String category;
    private String description;
}
