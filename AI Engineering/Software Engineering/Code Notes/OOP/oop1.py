class plane:
    def __init__(self, name, passangerN, country):
        self.name = name
        self.passangerN = passangerN
        self.country = country
        
    def greeting(self):
        print("This is the information of "+ self.name)
        
    def numberofpassegers(self):
        print("The number is" + self.passangerN)
        
        
        
avianca = plane("soo massive", 231, "Colombia")
print(avianca.name)
print(avianca.passangerN)
print(avianca.country)

print(avianca.greeting)
print(avianca.numberofpassegers)