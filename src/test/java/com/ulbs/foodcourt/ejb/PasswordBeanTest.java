package com.ulbs.foodcourt.ejb;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class PasswordBeanTest {

    private static final String ADMIN_SHA256 =
            "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918";

    private PasswordBean passwordBean;

    @BeforeEach
    void setUp() {
        passwordBean = new PasswordBean();
    }

    @Test
    void convertToSha256_adminReturnsExpectedHexHash() {
        // Arrange
        String plainPassword = "admin";

        // Act
        String hash = passwordBean.convertToSha256(plainPassword);

        // Assert
        assertNotNull(hash);
        assertEquals(64, hash.length());
        assertEquals(ADMIN_SHA256, hash);
    }

    @Test
    void convertToSha256_isDeterministic() {
        // Arrange
        String plainPassword = "kitchen";

        // Act
        String firstHash = passwordBean.convertToSha256(plainPassword);
        String secondHash = passwordBean.convertToSha256(plainPassword);

        // Assert
        assertEquals(firstHash, secondHash);
    }

    @Test
    void convertToSha256_nullReturnsNull() {
        // Act
        String hash = passwordBean.convertToSha256(null);

        // Assert
        assertNull(hash);
    }
}
