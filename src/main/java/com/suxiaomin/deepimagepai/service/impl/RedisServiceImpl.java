package com.suxiaomin.deepimagepai.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suxiaomin.deepimagepai.enums.IndexState;
import com.suxiaomin.deepimagepai.service.RedisService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Redis 服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisServiceImpl implements RedisService {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    private static final String INDEX_KEY_PREFIX = "image:index:";
    private static final long DEFAULT_TTL_DAYS = 7;

    @Override
    public void setIndexState(String imageId, IndexState state) {
        try {
            IndexData data = new IndexData(imageId, state, System.currentTimeMillis() / 1000);
            String key = INDEX_KEY_PREFIX + imageId;
            String json = objectMapper.writeValueAsString(data);
            redisTemplate.opsForValue().set(key, json, DEFAULT_TTL_DAYS, TimeUnit.DAYS);
            log.info("Set index state for imageId: {}, state: {}", imageId, state);
        } catch (Exception e) {
            log.error("Error setting index state for imageId: {}", imageId, e);
            throw new RuntimeException("Failed to set index state", e);
        }
    }

    @Override
    public IndexState getIndexState(String imageId) {
        try {
            String key = INDEX_KEY_PREFIX + imageId;
            String json = redisTemplate.opsForValue().get(key);
            if (json == null) {
                return null;
            }
            IndexData data = objectMapper.readValue(json, IndexData.class);
            return data.getIndexState();
        } catch (Exception e) {
            log.error("Error getting index state for imageId: {}", imageId, e);
            return null;
        }
    }

    @Override
    public void deleteIndexState(String imageId) {
        try {
            String key = INDEX_KEY_PREFIX + imageId;
            redisTemplate.delete(key);
            log.info("Deleted index state for imageId: {}", imageId);
        } catch (Exception e) {
            log.error("Error deleting index state for imageId: {}", imageId, e);
        }
    }

    @Override
    public boolean isStateExpired(String imageId, long timeoutSeconds) {
        try {
            String key = INDEX_KEY_PREFIX + imageId;
            String json = redisTemplate.opsForValue().get(key);
            if (json == null) {
                return true;
            }
            IndexData data = objectMapper.readValue(json, IndexData.class);
            long elapsed = (System.currentTimeMillis() / 1000) - data.getUpdatedAt();
            return elapsed > timeoutSeconds;
        } catch (Exception e) {
            log.error("Error checking state expiration for imageId: {}", imageId, e);
            return true;
        }
    }

    @Data
    private static class IndexData {
        private String imageId;
        private IndexState indexState;
        private long updatedAt;

        public IndexData() {}

        public IndexData(String imageId, IndexState indexState, long updatedAt) {
            this.imageId = imageId;
            this.indexState = indexState;
            this.updatedAt = updatedAt;
        }
    }
}
