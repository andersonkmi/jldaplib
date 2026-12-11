package org.codecraftlabs.ldap.services.openldap;

import org.codecraftlabs.ldap.User;
import org.codecraftlabs.ldap.services.ILDAPAdminService;
import org.codecraftlabs.ldap.services.InMemoryLdapServer;
import org.codecraftlabs.ldap.services.LDAPAdminServiceProviderFactory;
import org.codecraftlabs.ldap.services.LDAPServiceProviderType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class AdminServiceImplTest {
    private static final String NEW_USER_DN = "uid=user003,ou=users,dc=sharpsw,dc=org";

    private InMemoryLdapServer ldap;
    private ILDAPAdminService service;

    @BeforeEach
    void setUp() throws Exception {
        ldap = new InMemoryLdapServer("dc=sharpsw,dc=org", "cn=administrator,dc=sharpsw,dc=org", "password",
                "/openldap.ldif", "/rfc2307-schema.ldif");
        service = new LDAPAdminServiceProviderFactory(ldap.connectionProperties(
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
    void addCreatesUser() throws Exception {
        service.add(new User("user003", "User 003", NEW_USER_DN, "User 003"));

        assertNotNull(ldap.directory().getEntry(NEW_USER_DN));
    }

    @Test
    void removeDeletesUser() throws Exception {
        String dn = "uid=user002,ou=users,dc=sharpsw,dc=org";
        service.remove(new User("user002", "User 002", dn, "User 002"));

        assertNull(ldap.directory().getEntry(dn));
    }
}
