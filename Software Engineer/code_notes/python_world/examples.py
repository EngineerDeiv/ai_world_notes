users = {'Hans': 'active', 'Éléonore': 'inactive', '景太郎': 'active'}

act = {}
for u, s in users.items():
    if s == 'active':
        act[u] = s
        print(f"active users: {u}")
        
        
y = [1,2,3,4,5,6,778,21323,1223, 2322323, 10099922]

for x in y:
    print(x/2)
    
    
y.reverse()
print(y)
    
y.sort()
print(y)

print("\n")
 
val = 1
while val <= 10:
    print(val)
    val +=2