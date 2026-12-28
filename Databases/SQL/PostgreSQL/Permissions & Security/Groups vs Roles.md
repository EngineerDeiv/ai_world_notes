
**A group is a role used to manage shared privileges.**

![[Pasted image 20261206021537.png]]

```sql
CREATE ROLE metrics_manager NOLOGIN;

GRANT SELECT, UPDATE
ON TABLE metrics TO metrics_manager;

GRANT SELECT, INSERT, UPDATE
ON TABLE logs TO metrics_manager;

GRANT metrics_manager TO n8n_prd
WITH INHERIT TRUE;
```

**Important:** `NOLOGIN` prevents direct authentication, whereas `INHERIT` enables automatic privilege inheritance. They are independent capabilities.

This is the foundation of Role-Based Access Control (RBAC).

**Official reference:** [OFFICIAL] [PostgreSQL 18 — Role Membership](https://www.postgresql.org/docs/18/role-membership.html?utm_source=chatgpt.com).