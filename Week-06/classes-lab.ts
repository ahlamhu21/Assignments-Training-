// Task(1):
class Book {
    title: string;
    author: string;

    constructor(title: string, author: string) {
        this.title = title;
        this.author = author;
    }

    getInfo(): string {
        return `${this.title} by ${this.author}`;
    }
}

const book = new Book("TypeScript Basics", "Asha");

console.log(book.getInfo());


//Task (2):
class LibraryMember {
    readonly memberId: string;
    private borrowedCount = 0;

    constructor(memberId: string) {
        this.memberId = memberId;
    }

    borrow(): void {
        if (this.borrowedCount >= 3) {
            console.log("Limit reached: you can borrow only 3 books");
        } else {
            this.borrowedCount++;
        }
    }

    getBorrowedCount(): number {
        return this.borrowedCount;
    }
}

const member = new LibraryMember("M-101");

member.borrow();
member.borrow();
member.borrow();
member.borrow();

console.log(member.memberId, "has borrowed", member.getBorrowedCount());

//Task(3)
class Laptop {
    constructor(
        public brand: string,
        private price: number

    ) 
    //empty constructor below
    {}
    priceAfterDiscount(percent: number): number {
        return this.price - (this.price * percent / 100);
    }
}

const laptop = new Laptop("Dell", 50000);

console.log(
    `${laptop.brand} after 10% discount: ${laptop.priceAfterDiscount(10)}`
);

//Task(4)
class Result {
    private _score = 0;

    set score(value: number) {
        if (value < 0 || value > 100) {
            console.log(`Invalid score: ${value}`);
        } else {
            this._score = value;
        }
    }

    get grade(): string {
        if (this._score >= 90) {
            return "A";
        } else if (this._score >= 75) {
            return "B";
        } else if (this._score >= 50) {
            return "C";
        } else {
            return "F";
        }
    }
}

const result = new Result();

result.score = 120;
result.score = 82;

console.log("Grade:", result.grade);



//Task(5)
class IdGenerator {
    static nextId = 1;

    static generate(): string {
        return `EMP-${this.nextId++}`;
    }
}

console.log(
    IdGenerator.generate(),
    IdGenerator.generate(),
    IdGenerator.generate()
);




//Task(6)
class Employee {
    constructor(
        public name: string,
        public salary: number
    ) {}

    describe(): string {
        return `${this.name} earns ₹${this.salary}`;
    }
}

class Manager extends Employee {
    constructor(
        name: string,
        salary: number,
        public teamSize: number
    ) {
        super(name, salary);
    }

    override describe(): string {
        return `${super.describe()} and manages ${this.teamSize} people`;
    }
}

const employee = new Employee("Ravi", 40000);
const manager = new Manager("Meera", 90000, 5);

console.log(employee.describe());
console.log(manager.describe());


//Task(7)
abstract class Vehicle {
    constructor(public name: string) {}

    abstract wheels(): number;

    info(): string {
        return `${this.name} has ${this.wheels()} wheels`;
    }
}

class Car extends Vehicle {
    wheels(): number {
        return 4;
    }
}

class Bike extends Vehicle {
    wheels(): number {
        return 2;
    }
}

const vehicles: Vehicle[] = [
    new Car("Swift"),
    new Bike("Pulsar")
];

vehicles.forEach(vehicle => {
    console.log(vehicle.info());
});



//Task(8)
interface Payable {
    pay(amount: number): string;
}

class UpiPayment implements Payable {
    constructor(public upiId: string) {}

    pay(amount: number): string {
        return `Paid ₹${amount} using UPI (${this.upiId})`;
    }
}

class CardPayment implements Payable {
    constructor(public lastFourDigits: string) {}

    pay(amount: number): string {
        return `Paid ₹${amount} using card ending ${this.lastFourDigits}`;
    }
}

const payments: Payable[] = [
    new UpiPayment("asha@okbank"),
    new CardPayment("4321")
];

payments.forEach(payment => {
    console.log(payment.pay(500));
});


//Answer:
// An abstract class can contain both implemented methods
// and abstract methods that subclasses must implement.
// A class can extend only one class, including an abstract class.
// An interface defines a structure or contract that a class
// must follow... A class can implement multiple interfaces.
