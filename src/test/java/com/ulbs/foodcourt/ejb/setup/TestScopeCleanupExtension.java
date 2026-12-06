package com.ulbs.foodcourt.ejb.setup;

import com.ulbs.foodcourt.ejb.CartBean;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.spi.Extension;
import jakarta.enterprise.inject.spi.ProcessAnnotatedType;

/**
 * cdi-test-jee adds @ApplicationScoped to @Stateful EJBs, which conflicts with
 * CartBean's existing @SessionScoped annotation in Weld SE.
 */
public class TestScopeCleanupExtension implements Extension {

    void removeDuplicateScope(@Observes @Priority(10000) ProcessAnnotatedType<CartBean> event) {
        event.configureAnnotatedType()
                .remove(annotation -> annotation.annotationType().equals(ApplicationScoped.class));
    }
}
