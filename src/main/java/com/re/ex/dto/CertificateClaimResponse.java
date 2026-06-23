package com.re.ex.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CertificateClaimResponse {
    private String message;
    private String certificateUrl;
}
