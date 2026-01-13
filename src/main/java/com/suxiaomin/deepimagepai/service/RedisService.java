package com.suxiaomin.deepimagepai.service;

import com.suxiaomin.deepimagepai.enums.IndexState;

/**
 * Redis 服务接口
 */
public interface RedisService {

    /**
     * 设置索引状态
     */
    void setIndexState(String imageId, IndexState state);

    /**
     * 获取索引状态
     */
    IndexState getIndexState(String imageId);

    /**
     * 删除索引状态
     */
    void deleteIndexState(String imageId);

    /**
     * 检查状态是否超时
     */
    boolean isStateExpired(String imageId, long timeoutSeconds);
}
