package org.codecraftlabs.ldap.services.openldap;

import org.codecraftlabs.ldap.Group;
import org.codecraftlabs.ldap.User;
import org.codecraftlabs.ldap.services.ILDAPRetrievalService;
import org.codecraftlabs.ldap.services.InMemoryLdapServer;
import org.codecraftlabs.ldap.services.LDAPRetrievalServiceFactory;
import org.codecraftlabs.ldap.services.LDAPServiceProviderType;
import org.codecraftlabs.ldap.services.exception.LDAPFindException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RetrievalServiceImplTest {
    private InMemoryLdapServer ldap;
    private ILDAPRetrievalService service;

    @BeforeEach
    void setUp() throws Exception {
        ldap = new InMemoryLdapServer("dc=sharpsw,dc=org", "cn=administrator,dc=sharpsw,dc=org", "password",
                "/openldap.ldif", "/rfc2307-schema.ldif");
        service = new LDAPRetrievalServiceFactory(ldap.connectionProperties(
                LDAPServiceProviderType.OPEN_LDAP_SERVICE_PROVIDER, "ou=users,dc=sharpsw,dc=org", "ou=groups,dc=sharpsw,dc=org")).buildService();
    }

    @AfterEach
    void tearDown() {
        if (service != null) {
            service.terminate();
        }
        ldap.close();
    }

    @Test
    void getUserReturnsMatchingUser() throws Exception {
        User user = service.getUser("user001");

        assertEquals("user001", user.getId());
        assertEquals("User 001", user.getDisplayName());
        assertEquals("User 001", user.getCommonName());
        assertEquals("uid=user001,ou=users,dc=sharpsw,dc=org", user.getDn());
    }

    @Test
    void getUserFailsForUnknownUid() {
        assertThrows(LDAPFindException.class, () -> service.getUser("unknown"));
    }

    @Test
    void getAllUsersReturnsEveryUser() throws Exception {
        List<User> users = service.getAllUsers();

        assertEquals(List.of("user001", "user002"), users.stream().map(User::getId).sorted().toList());
    }

    @Test
    void getGroupReturnsGroupWithMembers() throws Exception {
        Group group = service.getGroup("developers");

        assertEquals("developers", group.getId());
        assertEquals("cn=developers,ou=groups,dc=sharpsw,dc=org", group.getDn());
        assertEquals(List.of("user001", "user002"), group.getMembers().stream().sorted().toList());
        assertEquals(List.of("user001", "user002"), group.getUserMembers().stream().map(User::getId).sorted().toList());
    }
}
