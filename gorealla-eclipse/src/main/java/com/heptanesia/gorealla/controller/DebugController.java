package com.heptanesia.gorealla.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
public class DebugController {
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @GetMapping("/debug/jackson")
    public Map<String, Object> debugJackson() {
        Map<String, Object> debug = new HashMap<>();
        debug.put("modules", objectMapper.getRegisteredModuleIds());
        debug.put("currentTime", LocalDateTime.now());
        debug.put("mapperClass", objectMapper.getClass().getName());
        return debug;
    }
}