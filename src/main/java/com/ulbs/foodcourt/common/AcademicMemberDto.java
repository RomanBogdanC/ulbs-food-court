package com.ulbs.foodcourt.common;

import java.io.Serializable;

public class AcademicMemberDto implements Serializable {

    private final Long id;
    private final String badgeCode;
    private final String fullName;
    private final String memberType;

    public AcademicMemberDto(Long id, String badgeCode, String fullName, String memberType) {
        this.id = id;
        this.badgeCode = badgeCode;
        this.fullName = fullName;
        this.memberType = memberType;
    }

    public Long getId() {
        return id;
    }

    public String getBadgeCode() {
        return badgeCode;
    }

    public String getFullName() {
        return fullName;
    }

    public String getMemberType() {
        return memberType;
    }
}
