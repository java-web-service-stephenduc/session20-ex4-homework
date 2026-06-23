package com.re.ex.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CertificateResponse {
    private String id;
    private String studentName;
    private String courseTitle;
    private String certificateUrl;
}
