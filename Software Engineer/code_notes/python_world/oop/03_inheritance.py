class Server:                         # Parent class

    def __init__(self, hostname, ip):
        self.hostname = hostname
        self.ip = ip

    def start(self):
        print(f"{self.hostname} started")

    def shutdown(self):
        print(f"{self.hostname} stopped")
        
    def info(self):
        print(f"Information: {self.hostname} and the own IP:{self.ip}")


class WebServer(Server):              # Child class

    def restart_nginx(self):
        print("Restarting Nginx...")


class DatabaseServer(Server):         # Child class

    def backup(self):
        print("Executing database backup...")
        
        
web1 = WebServer("web-prod", "192.168.1.10")
db1 = DatabaseServer("db-prod", "192.168.1.20")

#web1.start()            # Inherited method
#web1.restart_nginx()    # Own method
web1.info()
print("\n")

db1.start()             # Inherited method
db1.backup()            # Own method
db1.shutdown()          # Inherited method