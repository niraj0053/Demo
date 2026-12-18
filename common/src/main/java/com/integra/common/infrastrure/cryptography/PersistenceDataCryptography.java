package com.integra.common.infrastrure.cryptography;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * PersistenceDataCryptography
 */
@Aspect
@Component
@ConditionalOnProperty(
    value = "persistence.data.cryptography.enable",
    havingValue = "true",
    matchIfMissing = false
)
public class PersistenceDataCryptography {

    @Value("${persistence.data.encryption.key}")
    private String key;

    @Value("${persistence.data.encryption.salt}")
    private String salt;

    @Value("${persistence.data.search_keys.encoding.enabled}")
    private Boolean encodeSearchKey;

    @Value(
        "#{'${persistence.data.encryption.repository.include}'.toLowerCase().split(',')}"
    )
    private ArrayList<String> repositoryIncludeList;

    @Before(
        "execution(* com.integra.common.infrastrure.presistence.JDBCQueryExecutor.save(..)) && args(..,searchKeys, entity, repositoryName)"
    )
    public void save(
        Map<String, Object> searchKeys,
        Map<String, Object> entity,
        String repositoryName
    ) throws Throwable {
        if (repositoryIncludeList.contains(repositoryName.toLowerCase())) {
            Map.Entry<String, Object> entry = entity
                .entrySet()
                .iterator()
                .next();
            String entityName = entry.getKey();
            String entityValue = (String) entry.getValue();
            String encryptedEntityValue = Cryptography.encrypt(
                entityValue,
                key,
                salt
            );
            entity.put(entityName, encryptedEntityValue);

            if (encodeSearchKey == true) searchKeys = this.encodeSearchKeys(
                    searchKeys
                );
        }
    }

    @Around(
        "execution(* com.integra.common.infrastrure.presistence.JDBCQueryExecutor.find(..)) && args(.., searchKeys, repositoryName)"
    )
    public String find(
        ProceedingJoinPoint joinPoint,
        Map<String, Object> searchKeys,
        String repositoryName
    ) throws Throwable {
        if (
            repositoryIncludeList.contains(repositoryName.toLowerCase()) ==
            false
        ) {
            return (String) joinPoint.proceed();
        } else {
            if (encodeSearchKey == true) this.encodeSearchKeys(searchKeys);

            String entity = (String) joinPoint.proceed();
            entity = Cryptography.decrypt(entity, key, salt);
            return entity;
        }
    }

    @SuppressWarnings("unchecked")
    @Around(
        "execution(* com.integra.common.infrastrure.presistence.JDBCQueryExecutor.findAll(..)) && args(.., searchKeys, repositoryName)"
    )
    public List<String> findAll(
        ProceedingJoinPoint joinPoint,
        Map<String, Object> searchKeys,
        String repositoryName
    ) throws Throwable {
        if (
            repositoryIncludeList.contains(repositoryName.toLowerCase()) ==
            false
        ) {
            return (List<String>) joinPoint.proceed();
        } else {
            if (encodeSearchKey == true) this.encodeSearchKeys(searchKeys);

            List<String> decryptedEntities = new ArrayList<>();
            List<String> entities = (List<String>) joinPoint.proceed();
            for (String entity : entities) decryptedEntities.add(
                Cryptography.decrypt(entity, key, salt)
            );

            return decryptedEntities;
        }
    }

    @Around(
        "execution(* com.integra.common.infrastrure.presistence.JDBCQueryExecutor.exists(..)) && args(.., searchKeys, repositoryName)"
    )
    public Boolean exists(
        ProceedingJoinPoint joinPoint,
        Map<String, Object> searchKeys,
        String repositoryName
    ) throws Throwable {
        if (
            repositoryIncludeList.contains(repositoryName.toLowerCase()) ==
                true &&
            encodeSearchKey == true
        ) this.encodeSearchKeys(searchKeys);

        return (Boolean) joinPoint.proceed();
    }

    private Map<String, Object> encodeSearchKeys(
        Map<String, Object> searchKeys
    ) {
        for (Map.Entry<String, Object> entry : searchKeys.entrySet()) {
            searchKeys.put(
                entry.getKey(),
                Cryptography.base64Encode(entry.getValue().toString())
            );
        }
        return searchKeys;
    }
}
