package com.todo.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class TrendVO {
    private List<LocalDate> dates;
    private List<Integer> totalCounts;
    private List<Integer> completedCounts;
    private List<Double> completionRates;
}
