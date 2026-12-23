
Instead of assigning permissions individually to every user, you can centralize permissions in group roles.

```SQL 
CREATE ROLE db_developers NOLOGIN;

GRANT SELECT, INSERT, UPDATE
ON ALL TABLES IN SCHEMA public
TO db_developers;

GRANT db_developers TO n8n_prd;
```

