#Row-level-security ( #RLS ) policies are database rules that control which specific rows a user or role can view or modify in a table.  Instead of relying on application code to filter data, the database automatically applies these rules to queries based on user identity, role, or session context. [[1](https://www.snowflake.com/en/data-security/row-level-security/), [2](https://meetbrackets.com/glossary/row-level-security), [3](https://www.coddykit.com/courses/learn_sql/row-level-security-policies-9141380), [4](https://www.yugabyte.com/key-concepts/what-is-row-level-security/)]

How They Work

- **Automatic filtering:** Policies act like built-in `WHERE` conditions or validation checks on a table for operations such as `SELECT`, `INSERT`, `UPDATE`, and `DELETE`.
- **Read vs. write controls:** Many systems separate rules that filter visible rows from rules that block unauthorized inserts, updates, or deletes.
- **Centralized enforcement:** Rules apply consistently across apps, APIs, dashboards, and direct database queries