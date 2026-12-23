
| Command                      | Description                                              |
| ---------------------------- | -------------------------------------------------------- |
| `\l+`                        | List all databases.                                      |
| `SELECT current_database();` | List databases with additional details, including sizes. |
| `\conninfo`                  | Check which database you are currently connected to.     |
| `\c database_name`           | Check your current database, user, host and port.        |
| `\dn`                        | List schemas.                                            |
| `\dn+`                       | List schemas, owners and access privileges.              |
| `\dt`                        | List visible tables.                                     |
| `\dt+`                       | List tables with storage details.                        |
| `\dt *.*`                    | List tables across all schemas.                          |
| `\dt public.*`               | List tables in the public schema.                        |
| `\d table_name`              | Describe table structure.                                |
| `\d+ table_name`             | Describe table with additional details.                  |
| `\di`                        | List indexes.                                            |
| `\dv`                        | List views.                                              |
| `\dm`                        | List materialized views.                                 |
| `\df`                        | List functions.                                          |
| `\dfp`                       | List procedures.                                         |
| `\ds`                        | List sequences.                                          |
| `\dT`                        | List data types.                                         |
| `\dx`                        | List installed extensions.                               |
| `\db`                        | List tablespaces.                                        |
