package org.codecraftlabs.ldap.services.apacheds;

import org.codecraftlabs.ldap.User;
import org.codecraftlabs.ldap.services.ILDAPRetrievalService;
import org.codecraftlabs.ldap.services.InMemoryLdapServer;
import org.codecraftlabs.ldap.services.LDAPRetrievalServiceFactory;
import org.codecraftlabs.ldap.services.LDAPServiceProviderType;
import org.codecraftlabs.ldap.services.exception.LDAPFindException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RetrievalServiceImplTest {
    private InMemoryLdapServer ldap;
    private ILDAPRetrievalService service;

    @BeforeEach
    void setUp() throws Exception {
        ldap = new InMemoryLdapServer("ou=system", "uid=admin,ou=system", "secret", "/apacheds.ldif");
        service = new LDAPRetrievalServiceFactory(ldap.connectionProperties(
                LDAPServiceProviderType.APACHEDS_SERVICE_PROVIDER, "ou=users,ou=system", "ou=groups,ou=system")).buildService();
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
        assertEquals("uid=user001,ou=users,ou=system", user.getDn());
    }

    @Test
    void getUserFailsForUnknownUid() {
        assertThrows(LDAPFindException.class, () -> service.getUser("unknown"));
    }
}
