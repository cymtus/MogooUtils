package com.mogoo.mogooutils.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ImportResultDTO {

    private String fileName;
    private int totalRows;
    private int inserted;
    private int updated;
    private int failed;
    private String status;
    private List<RowErrorDTO> errors = new ArrayList<>();

    @Data
    public static class RowErrorDTO {
        private int row;
        private String message;

        public RowErrorDTO(int row, String message) {
            this.row = row;
            this.message = message;
        }
    }
}