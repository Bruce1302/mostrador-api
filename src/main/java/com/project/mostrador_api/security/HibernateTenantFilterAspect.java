package com.project.mostrador_api.security;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.hibernate.Session;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Aspect
@Component
public class HibernateTenantFilterAspect {

    @PersistenceContext
    private EntityManager entityManager;

    @Before("within(com.project.mostrador_api.service..*) || within(com.project.mostrador_api.repository..*)")
    public void enableTenantFilter() {
        UUID tenantId = TenantContext.getCurrentTenant();
        if (tenantId != null && entityManager != null) {
            Session session = entityManager.unwrap(Session.class);
            if (session != null && session.isOpen()) {
                session.enableFilter("tenantFilter").setParameter("tenantId", tenantId);
            }
        }
    }
}
