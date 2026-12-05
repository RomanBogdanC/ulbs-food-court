package com.ulbs.foodcourt.ejb;

import com.ulbs.foodcourt.common.AcademicMemberDto;
import com.ulbs.foodcourt.entities.AcademicMember;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@Stateless
public class DiscountBean {

    private static final double STUDENT_DISCOUNT_RATE = 0.10;
    private static final double PROFESSOR_DISCOUNT_RATE = 0.15;

    @PersistenceContext
    private EntityManager entityManager;

    public Double computeDiscountAmount(double subtotal, String memberType) {
        if (subtotal <= 0 || memberType == null) {
            return 0.0;
        }

        double rate;
        String normalizedType = memberType.trim().toUpperCase();
        if ("STUDENT".equals(normalizedType)) {
            rate = STUDENT_DISCOUNT_RATE;
        } else if ("PROFESSOR".equals(normalizedType)) {
            rate = PROFESSOR_DISCOUNT_RATE;
        } else {
            rate = 0.0;
        }

        return Math.round(subtotal * rate * 100.0) / 100.0;
    }

    public AcademicMemberDto findMemberByBadgeCode(String badgeCode) {
        if (badgeCode == null || badgeCode.isBlank()) {
            return null;
        }

        List<AcademicMember> members = entityManager.createQuery(
                        "SELECT m FROM AcademicMember m WHERE m.badgeCode = :badgeCode",
                        AcademicMember.class)
                .setParameter("badgeCode", badgeCode.trim())
                .getResultList();

        if (members.isEmpty()) {
            return null;
        }

        AcademicMember member = members.get(0);
        return new AcademicMemberDto(
                member.getId(),
                member.getBadgeCode(),
                member.getFullName(),
                member.getMemberType()
        );
    }

    public Double calculateDiscountForBadge(double subtotal, String badgeCode) {
        AcademicMemberDto member = findMemberByBadgeCode(badgeCode);
        if (member == null) {
            return 0.0;
        }
        return computeDiscountAmount(subtotal, member.getMemberType());
    }
}
