
Attributes define administrative capabilities at the PostgreSQL cluster level.

| Attribute          | Function                                                      |
| ------------------ | ------------------------------------------------------------- |
| `LOGIN`            | Allows authentication.                                        |
| `NOLOGIN`          | Prevents direct authentication.                               |
| `SUPERUSER`        | Bypasses database permission checks.                          |
| `CREATEDB`         | Creates databases.                                            |
| `CREATEROLE`       | Creates and manages permitted roles.                          |
| `REPLICATION`      | Allows replication connections.                               |
| `BYPASSRLS`        | Bypasses row-level security policies.                         |
| `INHERIT`          | Sets the default inheritance option for new role memberships. |
| `CONNECTION LIMIT` | Limits simultaneous connections.                              |
| `VALID UNTIL`      | Sets password expiration.                                     |
|                    |                                                               |

