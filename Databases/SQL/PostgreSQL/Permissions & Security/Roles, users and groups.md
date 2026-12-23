
In PostgreSQL, **everything is a role**. The distinction between a user and a group depends on how the role is configured.

|Concept|Description|Linux equivalent|
|---|---|---|
|Role|Identity that holds privileges or memberships.|User or group|
|User|Role with `LOGIN` capability.|Linux user|
|Group|Role typically configured with `NOLOGIN`, used to organize privileges.|Linux group|
|Privilege|Permission to perform an operation.|File permissions|
|Membership|Relationship between roles.|Group membership|
|Owner|Role that owns a database object.|File owner|
|Superuser|Role that bypasses database permission checks.|`root`|

![[mermaid-diagram (4).png]]