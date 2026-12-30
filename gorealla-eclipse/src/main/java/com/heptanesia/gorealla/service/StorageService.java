package com.heptanesia.gorealla.service;

import org.springframework.core.io.Resource;

public interface StorageService {
    Resource loadFileAsResource(String filePath);
}