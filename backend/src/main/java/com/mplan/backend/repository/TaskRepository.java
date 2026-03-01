package com.mplan.backend.repository;

import com.mplan.backend.model.TaskItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class TaskRepository {
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<TaskItem> mapper = (rs, rowNum) -> {
        TaskItem task = new TaskItem();
        task.setId(rs.getLong("id"));
        task.setTitle(rs.getString("title"));
        task.setDescription(rs.getString("description"));
        task.setPoints(rs.getInt("points"));
        task.setStatus(rs.getInt("status"));
        task.setStageKey(rs.getString("stage_key"));
        task.setStageName(rs.getString("stage_name"));
        task.setCreatedAt(rs.getString("created_at"));
        task.setCompletedAt(rs.getString("completed_at"));
        return task;
    };

    public TaskRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<TaskItem> findAllOrderByIdDesc() {
        return jdbcTemplate.query("SELECT * FROM task ORDER BY id DESC", mapper);
    }

    public List<TaskItem> findAll() {
        return jdbcTemplate.query("SELECT * FROM task", mapper);
    }

    public TaskItem findById(long id) {
        List<TaskItem> rows = jdbcTemplate.query("SELECT * FROM task WHERE id = ?", mapper, id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public TaskItem insert(TaskItem task) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO task(title, description, points, status, stage_key, stage_name, created_at, completed_at) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, task.getTitle());
            ps.setString(2, task.getDescription());
            ps.setInt(3, task.getPoints());
            ps.setInt(4, task.getStatus());
            ps.setString(5, task.getStageKey());
            ps.setString(6, task.getStageName());
            ps.setString(7, task.getCreatedAt());
            ps.setString(8, task.getCompletedAt());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            task.setId(key.longValue());
        }
        return task;
    }

    public void markCompleted(long id, String completedAt) {
        jdbcTemplate.update(
                "UPDATE task SET status = 1, completed_at = ? WHERE id = ?",
                completedAt, id
        );
    }

    public void deleteById(long id) {
        jdbcTemplate.update("DELETE FROM task WHERE id = ?", id);
    }
}
