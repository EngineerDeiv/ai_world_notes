
In PostgreSQL, these terms are often used interchangeably. However, _privilege_ is the formal term used for an authorized operation.

|Concept|Meaning|Example|
|---|---|---|
|Permission|General authorization to access or modify a resource.|Permission to read a table|
|Privilege|Specific authorization recognized by the database engine.|`SELECT`|
|Role attribute|Capability associated with a role.|`LOGIN`, `CREATEDB`|
|Grant|Assignment of a privilege or role membership.|`GRANT SELECT`|

For example:

```sql
GRANT SELECT ON TABLE customers TO n8n_prd;
```

- **Role:** `n8n_prd`
- **Resource:** `customers`
- **Privilege:** `SELECT`
- **Action:** `GRANT`
- **Result:** The user has permission to read the table.

In short, **a privilege is the specific capability that provides permission to perform an operation.**

- **Permission:** General authorization to perform an action.
- **Privilege:** A specific capability assigned to a role, such as `SELECT`, `INSERT` or `UPDATE`.

PostgreSQL generally uses both terms interchangeably, with _privilege_ being the formal SQL terminology.

### **Official references — PostgreSQL 18**

- [OFFICIAL] [Role Attributes](https://www.postgresql.org/docs/18/role-attributes.html?utm_source=chatgpt.com)
- [OFFICIAL] [Privileges](https://www.postgresql.org/docs/18/ddl-priv.html?utm_source=chatgpt.com)
- [OFFICIAL] [Client Authentication](https://www.postgresql.org/docs/18/client-authentication.html?utm_source=chatgpt.com)

