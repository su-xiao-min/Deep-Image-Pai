package com.suxiaomin.deepimagepai.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.suxiaomin.deepimagepai.enums.ResourceStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 元数据提交响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetadataResponse {
    /**
     * 图片 ID
     */
    @JsonProperty("image_id")
    private String imageId;

    /**
     * 资源状态
     */
    @JsonProperty("resource_status")
    private ResourceStatus resourceStatus;
}
