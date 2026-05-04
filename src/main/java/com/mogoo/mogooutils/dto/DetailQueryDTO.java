package com.mogoo.mogooutils.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class DetailQueryDTO {

    private Integer page = 1;
    private Integer size = 20;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate deliveryDate;

    private String canteenName;
    private String productName;
    private String channel;
}