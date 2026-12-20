#Concurrency is a process that executes steps one at a time, like a batch process.

For example, a chef has to prepare 3 dishes and works on them one by one. While the rice is cooking, he prepares the pasta. When he finishes preparing it, he goes back to the rice. If it is not finished, he starts the pea stew.

With 3 processes, such as 3 APIs or CPU processes, if one process is not needed, the application will start another process while the first or third is required instead of being in stuck.

#Parallelism is a process that executes multiple tasks at the same time, rather than starting or completing one task while another process is waiting. We use parallelism to work on multiple tasks.

It is different: we have 3 chefs, one preparing the rice, another preparing the pasta, and another making the pea stew. 

