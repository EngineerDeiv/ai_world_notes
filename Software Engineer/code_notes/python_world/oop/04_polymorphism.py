class Server:

    def start(self):
        print("Starting server...")


class WebServer(Server):

    def start(self):
        print("Starting Nginx...")


class DatabaseServer(Server):

    def start(self):
        print("Starting PostgreSQL...")


class ApplicationServer(Server):

    def start(self):
        print("Starting Tomcat...")
        
web = WebServer()
database = DatabaseServer()
application = ApplicationServer()

servers = [web, database, application]

for server in servers:
    server.start()