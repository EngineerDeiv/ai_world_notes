class CPU:

    def start(self):
        print("Starting CPU...")


class Network:

    def connect(self):
        print("Connecting to network...")


class Storage:

    def mount(self):
        print("Mounting storage...")


class Server:

    def __init__(self, hostname):
        self.hostname = hostname
        self.cpu = CPU()
        self.network = Network()
        self.storage = Storage()

    def start(self):
        self.cpu.start()
        self.network.connect()
        self.storage.mount()
        print(f"{self.hostname} is online")
        
        
server1 = Server("linux-prod")

server1.start()