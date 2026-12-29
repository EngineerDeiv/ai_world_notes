### OOP (Object-Oriented Programming) 

Is a programming paradigm that organizes software around objects containing data (attributes) and behavior (methods).

| Object-Oriented                    | Functional                               |
| ---------------------------------- | ---------------------------------------- |
| Organizes code around objects      | Organizes code around functions          |
| Objects contain state and behavior | Functions transform inputs into outputs  |
| Often modifies object state        | Favors immutable data and pure functions |
| Uses classes and methods           | Uses functions and composition           |
The key difference here is that OOP modifies the object's state, while FP produces a new value without modifying its input.
Python supports both paradigms. You could use OOP to represent jobs in Scheduler Hub and FP to filter, classify and transform their logs.

---
## What does a Class?

| Concept       | Meaning                                 |
| ------------- | --------------------------------------- |
| **Class**     | A blueprint for creating objects.       |
| **Object**    | An instance of a class.                 |
| **Attribute** | Data associated with an object.         |
| **Method**    | An operation associated with an object. |

```python
class Job:                            # Class

    def __init__(self, name):         # Initialization method
        self.name = name              # Attribute
        self.status = "Pending"       # Attribute

    def execute(self):                # Method
        self.status = "Running"

job1 = Job("Backup")                   # Object 1
job2 = Job("File Transfer")            # Object 2

job1.execute()                        # Method call

print(job1.status)                    # Running
print(job2.status)                    # Pending
```

Its four fundamental principles are:
- **Encapsulation**: group data and related behavior together, controlling access.
- **Abstraction**: expose essential functionality while hiding implementation details.
- **Inheritance**: reuse or extend behavior from another class.
- **Polymorphism**: use a common interface with different implementations.
- **Composition**: 

---
## What is Encapsulation?

**Encapsulation** is an OOP principle that groups attributes (data) and methods (behavior) within a class and manages how external code interacts with its internal state.

## What is Abstraction?

Abstraction is the principle of exposing essential functionality while hiding unnecessary implementation details.

## What is Inheritance?

Inheritance is an OOP principle that allows a class to reuse, extend or modify the attributes and methods of another class.

There are two main components:
- Parent class (Base class): Defines common attributes and methods.
- Child class (Derived class): Inherits and extends the parent class.

## What is Polymorphism?

Polymorphism is an OOP principle that allows different objects to respond differently to the same method call.

In simple terms: Same method, different behavior.

## What is Composition?




