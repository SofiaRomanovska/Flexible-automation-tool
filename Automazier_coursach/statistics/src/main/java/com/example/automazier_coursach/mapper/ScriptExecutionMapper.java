package com.example.automazier_coursach.mapper;

import com.example.automazier_coursach.dto.ScriptExecutionDTO;
import com.example.automazier_coursach.entity.ScriptExecutionEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Ручний маппер для конвертації між Entity та DTO
 * Не використовує MapStruct для простоти та наочності
 */
@Component
public class ScriptExecutionMapper {

    /**
     * Конвертує DTO у Entity
     */
    public ScriptExecutionEntity toEntity(ScriptExecutionDTO dto) {
        if (dto == null) return null;

        return ScriptExecutionEntity.builder()
            .id(dto.getId())
            .scriptId(dto.getScriptId())
            .scriptName(dto.getScriptName())
            .timestamp(dto.getTimestamp())
            .status(dto.getStatus())
            .comment(dto.getComment())
            .build();
    }

    /**
     * Конвертує Entity у DTO
     */
    public ScriptExecutionDTO toDTO(ScriptExecutionEntity entity) {
        if (entity == null) return null;

        return ScriptExecutionDTO.builder()
            .id(entity.getId())
            .scriptId(entity.getScriptId())
            .scriptName(entity.getScriptName())
            .timestamp(entity.getTimestamp())
            .status(entity.getStatus())
            .comment(entity.getComment())
            .build();
    }

    /**
     * Конвертує список Entity у список DTO
     */
    public List<ScriptExecutionDTO> toDTOList(List<ScriptExecutionEntity> entities) {
        return entities.stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }
}
