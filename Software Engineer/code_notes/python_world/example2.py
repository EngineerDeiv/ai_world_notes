list1 = [12, 34, 4556, 6767,  "apple", "candys"]

def my_any(items):
    for item in items:
        if item:
            return True
    return False
    
print(my_any(list1))