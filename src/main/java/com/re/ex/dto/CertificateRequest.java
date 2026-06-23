package com.re.ex.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CertificateRequest {
    private String studentName;
    private String courseTitle;
}
