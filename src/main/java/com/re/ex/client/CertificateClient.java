package com.re.ex.client;

import com.re.ex.dto.CertificateRequest;
import com.re.ex.dto.CertificateResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "certificateClient", url = "${app.mock.api-url}")
public interface CertificateClient {

    @PostMapping("/certificates")
    CertificateResponse issueCertificate(@RequestBody CertificateRequest request);
}
