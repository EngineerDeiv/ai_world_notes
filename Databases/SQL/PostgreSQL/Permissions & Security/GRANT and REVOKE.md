 
These commands manage privileges and role memberships.

| Command       | Function                                                 |
| ------------- | -------------------------------------------------------- |
| `GRANT`       | Assign permissions or role membership.                   |
| `REVOKE`      | Remove permissions or role membership.                   |
| `ALTER ROLE`  | Modify role attributes.                                  |
| `CREATE ROLE` | Create a role.                                           |
| `DROP ROLE`   | Delete a role.                                           |
| `SET ROLE`    | Switch the effective role of a session, when authorized. |

There are more commands for these kind of permissions but these are the main used.

---

### **Assign permissions directly**

Here it is an example of how assign at a user the permission of read, create and update, not delete data in the table customers.

``` SQL
GRANT SELECT, INSERT, UPDATE
ON TABLE public.customers
TO n8n_prd;
```

### **Remove permissions**

Here it is an example of revoking permissions of  DELETE or TRUNCATE in the table customers

``` SQL
REVOKE DELETE, TRUNCATE
ON TABLE public.customers
FROM n8n_prd;
```

