package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.service.StorageService;
import com.heptanesia.gorealla.exception.ResourceNotFoundException;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class StorageServiceImpl implements StorageService {
    
    @Override
    public Resource loadFileAsResource(String filePath) {
        try {
            Path path = Paths.get(filePath);
            Resource resource = new UrlResource(path.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("File", filePath);
            }
        } catch (MalformedURLException e) {
            throw new ResourceNotFoundException("File", filePath);
        }
    }
}