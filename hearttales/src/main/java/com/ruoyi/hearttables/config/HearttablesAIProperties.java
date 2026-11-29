package com.ruoyi.hearttables.config;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "hearttales.ai")
public class HearttablesAIProperties {
    private String provider;
    private String baseUrl;
    private String apiKey;
    private String endpointId;
    private String model;
    private Double temperature = 0.7;
    private Integer maxTokens = 1024;
    private Boolean stream = Boolean.FALSE;
    private Integer connectTimeoutMs = 10000;
    private Integer readTimeoutMs = 60000;

    public String resolveModel(){
        if (model != null && !model.isBlank()){
            return model;
        }
        return endpointId;
    }
}
