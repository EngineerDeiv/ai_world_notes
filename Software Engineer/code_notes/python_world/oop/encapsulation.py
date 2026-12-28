class Job: # class 
    def __init__(self, name): # inizialize method
        self.__name = name # definiting attributes
        self.__status = "Pending" # atributesby defailt
        self.listStatus = ["Pending", "Running", "Failed", "Completed"] # atributes

    @property
    def name(self, name):
        return self.name

    @property
    def status(self):
        return self.__status

    @status.setter # method
    def vstatus(self, value):
        try: # try of expection``
            if value in self.listStatus: 
                self.__status = value
            else:
                raise ValueError("Invalid status")
        except ValueError as error:
            print(error)       
        

job1 = Job("backup") # create the class
print(job1.status)          # Calls getter
job1.vstatus = "Running"     # Calls setter
print(job1.status)          # Calls getter

job2 = Job("AWS")
job2.vstatus = "Active"
print(job2.status)