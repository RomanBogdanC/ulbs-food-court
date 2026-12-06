package com.ulbs.foodcourt.ejb;

import com.ulbs.foodcourt.common.StaffUserDto;
import com.ulbs.foodcourt.entities.StaffUser;
import de.hilling.junit.cdi.CdiTestJunitExtension;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(CdiTestJunitExtension.class)
@ExtendWith(MockitoExtension.class)
class AuthBeanTest {

    @Inject
    private AuthBean authBean;

    @Inject
    private EntityManager entityManager;

    @Mock
    private PasswordBean passwordBean;

    @BeforeEach
    void setUp() {
        entityManager.createQuery("DELETE FROM StaffUser").executeUpdate();

        StaffUser manager = new StaffUser();
        manager.setUsername("admin");
        manager.setPassword("hashed-admin-password");
        manager.setRole("MANAGER");
        entityManager.persist(manager);
        entityManager.flush();
    }

    @Test
    void authenticate_validCredentialsReturnStaffUserDto() {
        // Arrange
        when(passwordBean.convertToSha256("admin")).thenReturn("hashed-admin-password");

        // Act
        StaffUserDto result = authBean.authenticate("admin", "admin");

        // Assert
        assertNotNull(result);
        assertEquals("admin", result.getUsername());
        assertEquals("MANAGER", result.getRole());
        verify(passwordBean).convertToSha256("admin");
    }

    @Test
    void authenticate_invalidPasswordReturnsNull() {
        // Arrange
        when(passwordBean.convertToSha256("wrong")).thenReturn("wrong-hash");

        // Act
        StaffUserDto result = authBean.authenticate("admin", "wrong");

        // Assert
        assertNull(result);
    }

    @Test
    void authenticate_unknownUsernameReturnsNull() {
        // Arrange
        when(passwordBean.convertToSha256("admin")).thenReturn("hashed-admin-password");

        // Act
        StaffUserDto result = authBean.authenticate("ghost", "admin");

        // Assert
        assertNull(result);
    }
}
