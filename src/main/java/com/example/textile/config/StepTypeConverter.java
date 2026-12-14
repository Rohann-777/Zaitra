package com.example.textile.config;

import com.example.textile.entity.StepType;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class StepTypeConverter implements Converter<String, StepType> {

    @Override
    public StepType convert(String source) {
        return StepType.valueOf(source.trim().toUpperCase());
    }
}