Namespaces:

 - variables
 - types (including classes)
 - methods

Variable usages:
```
print x;
```

Type usages:
```
int x = 5;
MyClass myObj;
```

Class references:
```
myObj = new MyClass();
```

Method references:
```
myObj.doSomething();
```



Bindings:
 - declaration -> variable slot
 - variable use -> variable slot
 - type use -> type instance
 - class name -> class definition
 - method name -> method definition
 - method definition -> local variables in the method

A variable slot is a unique identifier referring to what a variable name refers to *in a particular scope*.
A type instance refers to information about what a type name *in a particular scope* refers to.
A class definition refers to information about a defined class *in a particular scope*.
A method definition refers to information about a defined method *in a particular scope*.

Scopes during name resolution:
 - variable scope
 - type scope
 - method scope
 - class scope

