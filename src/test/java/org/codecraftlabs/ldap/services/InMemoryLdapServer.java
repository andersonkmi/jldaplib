package org.codecraftlabs.ldap.services;

import com.unboundid.ldap.listener.InMemoryDirectoryServer;
import com.unboundid.ldap.listener.InMemoryDirectoryServerConfig;
import com.unboundid.ldap.listener.InMemoryListenerConfig;
import com.unboundid.ldap.sdk.schema.Schema;
import com.unboundid.ldif.LDIFReader;

import java.io.InputStream;
import java.util.HashMap;

/**
 * Embedded LDAP server for tests, listening on a random free port.
 */
public final class InMemoryLdapServer implements AutoCloseable {
    private final InMemoryDirectoryServer server;
    private final String bindDn;
    private final String password;

    public InMemoryLdapServer(String baseDn, String bindDn, String password, String ldifResource,
                              String... extraSchemaResources) throws Exception {
        this.bindDn = bindDn;
        this.password = password;

        InMemoryDirectoryServerConfig config = new InMemoryDirectoryServerConfig(baseDn);
        config.addAdditionalBindCredentials(bindDn, password);
        config.setSchema(schema(extraSchemaResources));
        config.setListenerConfigs(InMemoryListenerConfig.createLDAPConfig("default", 0));

        server = new InMemoryDirectoryServer(config);
        server.importFromLDIF(true, new LDIFReader(resource(ldifResource)));
        server.startListening();
    }

    public InMemoryDirectoryServer directory() {
        return server;
    }

    public HashMap<String, String> connectionProperties(LDAPServiceProviderType vendor, String userBaseDn, String groupBaseDn) {
        HashMap<String, String> properties = new HashMap<>();
        properties.put(LDAPResource.SERVER, "localhost");
        properties.put(LDAPResource.PORT, String.valueOf(server.getListenPort()));
        properties.put(LDAPResource.CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
        properties.put(LDAPResource.BIND_USER, bindDn);
        properties.put(LDAPResource.PASSWORD, password);
        properties.put(LDAPResource.SEARCH_SCOPE, "subtree");
        properties.put(LDAPResource.SEARCH_TIMEOUT, "120");
        properties.put(LDAPResource.SECURITY_AUTH, "simple");
        properties.put(LDAPResource.ENCRYPTION, "none");
        properties.put(LDAPResource.SERVER_VENDOR, vendor.name());
        properties.put(LDAPResource.USER_BASE_DN, userBaseDn);
        properties.put(LDAPResource.GROUP_BASE_DN, groupBaseDn);
        return properties;
    }

    @Override
    public void close() {
        server.shutDown(true);
    }

    private Schema schema(String... resources) throws Exception {
        Schema schema = Schema.getDefaultStandardSchema();
        for (String resource : resources) {
            schema = Schema.mergeSchemas(schema, Schema.getSchema(resource(resource)));
        }
        return schema;
    }

    private InputStream resource(String name) {
        return InMemoryLdapServer.class.getResourceAsStream(name);
    }
}
