package org.codecraftlabs.ldap;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GroupTest {
    private static final String GROUP_DN = "cn=developers,ou=groups,dc=sharpsw,dc=org";
    private static final User USER = new User("user001", "User 001", "uid=user001,ou=users,dc=sharpsw,dc=org", "User 001");

    @Test
    void addingUserDoesNotDuplicateMemberIds() {
        Group group = new Group("developers", GROUP_DN);
        group.add("user001");
        group.add(USER);

        assertEquals(List.of("user001"), group.getMembers());
        assertEquals(List.of(USER), group.getUserMembers());
    }

    @Test
    void groupCreatedWithGidAcceptsUserMembers() {
        Group group = new Group("developers", GROUP_DN, "1000");
        group.add(USER);

        assertEquals("1000", group.getGroupId());
        assertEquals(List.of(USER), group.getUserMembers());
    }
}
