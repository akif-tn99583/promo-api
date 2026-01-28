package com.technonext.promo_engine.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.InputStream;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FileDownloadResponse {
    private InputStream inputStream;
    private String fileName;
}
