package com.example.automazier_coursach.repository;

import com.example.automazier_coursach.entity.ScriptExecutionEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA Repository для роботи з таблицею script_executions
 */
@Repository
public interface ScriptExecutionRepository extends JpaRepository<ScriptExecutionEntity, Long> {

    /**
     * Підрахунок записів по статусу (SUCCESS/ERROR)
     */
    Long countByStatus(String status);

    /**
     * Отримання останніх 10 записів (сортування по timestamp DESC)
     */
    List<ScriptExecutionEntity> findTop10ByOrderByTimestampDesc();

    /**
     * Пошук найчастіше виконуваного скрипта
     * Групування по scriptId і scriptName з підрахунком кількості
     */
    @Query("SELECT e.scriptId, e.scriptName, COUNT(e) as cnt " +
           "FROM ScriptExecutionEntity e " +
           "GROUP BY e.scriptId, e.scriptName " +
           "ORDER BY cnt DESC")
    List<Object[]> findMostExecutedScript(Pageable pageable);
}
