package com.re.ex.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgressSummaryDTO {
    private int total_lessons_completed;
    private List<String> graduated_courses;
}
