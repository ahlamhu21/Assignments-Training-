
// Task 10: Employee and PermanentEmployee

class Employee {
    constructor(name, id, salary) {
    this.name = name;
    this.id = id;
    this.salary = salary;
    }
    
    displayDetails() {
    console.log("Name:", this.name);
    console.log("ID:", this.id);
    console.log("Salary:", this.salary);
    }
    }
    
    class PermanentEmployee extends Employee {
    constructor(name, id, salary, bonus) {
    super(name, id, salary);
    this.bonus = bonus;
    }
    
    displayDetails() {
    super.displayDetails();
    console.log("Bonus:", this.bonus);
    console.log("Total Salary:", this.salary + this.bonus);
    }
    }
    
    const emp = new Employee("John", 101, 30000);
    const permanentEmp = new PermanentEmployee("David", 102, 40000, 5000);
    
    emp.displayDetails();
    permanentEmp.displayDetails();