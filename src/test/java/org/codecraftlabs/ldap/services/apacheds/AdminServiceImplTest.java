package org.codecraftlabs.ldap.services.apacheds;

import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import org.codecraftlabs.ldap.User;
import org.codecraftlabs.ldap.services.ILDAPAdminService;
import org.codecraftlabs.ldap.services.InMemoryLdapServer;
import org.codecraftlabs.ldap.services.LDAPAdminServiceProviderFactory;
import org.codecraftlabs.ldap.services.LDAPServiceProviderType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AdminServiceImplTest {
    private static final String EXISTING_USER_DN = "uid=user001,ou=users,ou=system";
    private static final String NEW_USER_DN = "uid=teste,ou=users,ou=system";

    private InMemoryLdapServer ldap;
    private ILDAPAdminService service;

    @BeforeEach
    void setUp() throws Exception {
        ldap = new InMemoryLdapServer("ou=system", "uid=admin,ou=system", "secret", "/apacheds.ldif");
        service = new LDAPAdminServiceProviderFactory(ldap.connectionProperties(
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
    void addCreatesUser() throws Exception {
        service.add(new User("teste", "Teste", NEW_USER_DN, "Teste"));

        assertNotNull(ldap.directory().getEntry(NEW_USER_DN));
    }

    @Test
    void removeDeletesUser() throws Exception {
        service.remove(new User("user001", "User 001", EXISTING_USER_DN, "User 001"));

        assertNull(ldap.directory().getEntry(EXISTING_USER_DN));
    }

    @Test
    void removeIsNoOpForUnknownUser() {
        assertDoesNotThrow(() -> service.remove(new User("teste", "Teste", NEW_USER_DN, "Teste")));
    }

    @Test
    void changePasswordAllowsBindingWithNewPassword() throws Exception {
        service.changePassword(new User("user001", "User 001", EXISTING_USER_DN, "User 001"), "12345678");

        try (LDAPConnection connection = ldap.directory().getConnection()) {
            assertEquals(ResultCode.SUCCESS, connection.bind(EXISTING_USER_DN, "12345678").getResultCode());
            assertThrows(LDAPException.class, () -> connection.bind(EXISTING_USER_DN, "oldPassword"));
        }
    }
}
