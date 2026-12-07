package com.dam.ai.modelgateway.service;

import com.dam.ai.modelgateway.config.ModelConfigProperties;
import com.dam.platform.common.security.CredentialCipher;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class ModelProviderRegistry {

    private final ObjectProvider<JdbcTemplate> jdbcProvider;
    private final ObjectProvider<CredentialCipher> cipherProvider;

    public ModelProviderRegistry(ObjectProvider<JdbcTemplate> jdbcProvider,
                                 ObjectProvider<CredentialCipher> cipherProvider) {
        this.jdbcProvider = jdbcProvider;
        this.cipherProvider = cipherProvider;
    }

    /** 按 agentType 读取启用的供应商路由；不可用时返回 null 回退静态配置。 */
    public ModelConfigProperties resolve(String agentType) {
        JdbcTemplate jdbc = jdbcProvider.getIfAvailable();
        if (jdbc == null) return null;
        try {
            List<Map<String, Object>> rows = jdbc.queryForList("""
                    SELECT p.base_url,p.default_model,p.api_key_cipher,r.model
                    FROM dam_ai.model_route r JOIN dam_ai.model_provider p ON p.id=r.provider_id
                    WHERE r.agent_type=? AND r.status='ACTIVE' AND p.status='ACTIVE' AND (p.health_status IS NULL OR p.health_status='UP') ORDER BY p.weight DESC LIMIT 1
                    """, agentType == null ? "chat" : agentType);
            if (rows.isEmpty()) return null;
            Map<String, Object> row = rows.get(0);
            ModelConfigProperties config = new ModelConfigProperties();
            config.setBaseUrl(String.valueOf(row.get("base_url")));
            config.setModel(row.get("model") == null ? String.valueOf(row.get("default_model")) : String.valueOf(row.get("model")));
            Object cipher = row.get("api_key_cipher");
            if (cipher != null) {
                CredentialCipher bean = cipherProvider.getIfAvailable();
                config.setApiKey(bean == null ? String.valueOf(cipher) : bean.decrypt(String.valueOf(cipher)));
            }
            return config;
        } catch (Exception e) {
            return null;
        }
    }
}
