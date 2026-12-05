package com.ulbs.foodcourt.ejb;

import com.ulbs.foodcourt.common.StaffUserDto;
import com.ulbs.foodcourt.entities.StaffUser;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@Stateless
public class AuthBean {

    @PersistenceContext
    private EntityManager entityManager;

    @Inject
    private PasswordBean passwordBean;

    public StaffUserDto authenticate(String username, String plainPassword) {
        if (username == null || username.isBlank() || plainPassword == null) {
            return null;
        }

        String hashedPassword = passwordBean.convertToSha256(plainPassword);
        if (hashedPassword == null) {
            return null;
        }

        List<StaffUser> users = entityManager.createQuery(
                        "SELECT u FROM StaffUser u WHERE u.username = :username AND u.password = :password",
                        StaffUser.class)
                .setParameter("username", username.trim())
                .setParameter("password", hashedPassword)
                .getResultList();

        if (users.isEmpty()) {
            return null;
        }

        StaffUser user = users.get(0);
        return new StaffUserDto(user.getId(), user.getUsername(), user.getRole());
    }
}
