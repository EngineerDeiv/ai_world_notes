**Data** is information represented in a form that can be stored, sent, or processed. It can be a number, a word, an image, or a measurement.

## Types of data in computing

| **Data type**  | **Description**                                                       | **Storage location**      |
| -------------- | --------------------------------------------------------------------- | ------------------------- |
| Persistent     | Survives application termination and system restarts.                 | SSD, HDD, databases       |
| Volatile       | Normally disappears when power is lost.                               | RAM, CPU cache            |
| Temporary      | Created for a limited period or operation.                            | `/tmp`, RAM, disk         |
| Register data  | Data being directly processed by the CPU.                             | CPU registers             |
| Cached         | Copies of data used to accelerate future access.                      | CPU cache, RAM, SSD       |
| Buffered       | Data temporarily held during a transfer or operation.                 | RAM, device buffers       |
| Virtual memory | Memory managed through virtual addresses, potentially backed by disk. | RAM, swap, mapped files   |
| Archived       | Data retained for long-term preservation.                             | Object storage, HDD, tape |


![[Pasted image 20261205002323.png]]

If the computer shuts down, the saved CSV and results survive, but the ordinary RAM, cache and register contents are lost.

**Important:** Temporary and volatile are not synonymous. A temporary file can exist on persistent storage, and cached data can also survive a restart.

---

| Source                                                                                                                                      | Scope                                        | Publication date |
| ------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------- | ---------------- |
| [OFFICIAL] [IBM – Primary vs. secondary storage](https://www.ibm.com/think/topics/primary-vs-secondary-storage?utm_source=chatgpt.com)      | Registers, cache, RAM and persistent storage | Date not stated  |
| [OFFICIAL] [Filesystem Hierarchy Standard – /tmp](https://specifications.freedesktop.org/fhs/latest/tmp.html?utm_source=chatgpt.com)        | Temporary files                              | Date not stated  |
| [OFFICIAL] [Filesystem Hierarchy Standard – /var/tmp](https://specifications.freedesktop.org/fhs/latest/varTmp.html?utm_source=chatgpt.com) | Temporary files preserved across reboots     | Date not stated  |


**Official reference:** [GNU Bash — Redirections](https://www.gnu.org/software/bash/manual/html_node/Redirections.html?utm_source=chatgpt.com).