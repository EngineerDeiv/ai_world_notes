class Job:

    def __init__(self, name):
        self.name = name

    def _validate(self):
        print("Validating job...")

    def _connect_server(self):
        print("Connecting to server...")

    def _run_script(self):
        print("Running script...")

    def execute(self):
        self._validate()
        self._connect_server()
        self._run_script()
        print("Job completed")


job1 = Job("Database Backup")

job1.execute()