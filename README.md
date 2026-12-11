# jldaplib

A small Java library that wraps the JNDI LDAP API behind a simple, vendor-neutral set of services.

## Objective

Working directly with JNDI means dealing with contexts, search controls, naming enumerations and
vendor-specific schemas. jldaplib hides those details so an application can talk to an LDAP
directory through a few plain interfaces:

- **Authentication** (`ILDAPAuthenticationService`): validate a user's credentials.
- **Retrieval** (`ILDAPRetrievalService`): look up users and groups, including group members.
- **Administration** (`ILDAPAdminService`): add and remove users, change passwords.
- **Server info** (`ILDAPServerInfoService`): read the server's root attributes.

You pick the target server with a single configuration setting (`sharpsw.ldap.server_vendor`),
and a factory returns the matching implementation.

## Supported servers

| Server                     | Authentication | Retrieval | Administration | Server info |
|----------------------------|:--------------:|:---------:|:--------------:|:-----------:|
| Apache Directory Server    | Yes            | Yes       | Yes            | Yes         |
| OpenLDAP                   | Yes            | Yes       | Yes            | Yes         |
| Microsoft Active Directory 2003 | No        | Yes       | No             | No          |

Active Directory support is partial: only the retrieval service is implemented.

## Building

Requires JDK 21. Build and run the tests with:

```shell
./gradlew build
```
