package com.example.photo_system.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;



@Component
public class FileByMe {
    @Value("${file.upload-root}")
    private String uploadRoot;
    
    public String getUploadRoot() {
        return uploadRoot;
    }
}