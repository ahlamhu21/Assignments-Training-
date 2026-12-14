//Task(1)
enum Direction{
    Up,
    Down,
    Left,
    Right,
}

console.log(Direction.Up);
console.log(Direction.Down);
console.log(Direction.Right);
console.log(Direction.Left);

// Task(2)
enum Priority {
    Low = 1,
    Medium,
    High
}
console.log(Priority.Low);
console.log(Priority.Medium);
console.log(Priority.High);

enum HttpStatus{
    OK = 200,
    NotFound = 404,
    ServerError = 500
}
console.log(HttpStatus.NotFound);

//Task (3)
console.log(Direction[2]);

let savedPriority = 3;
console.log("Saved value 3 means:", Priority[savedPriority]);


//Task (4)
function isUrgent(priority: Priority): boolean {
    return priority >= Priority.High;
}
console.log(isUrgent(Priority.Low), isUrgent(Priority.High));



//Task (5)
enum OrderStatus{
    Pending = "PENDING",
    Shipped = "SHIPPED",
    Delivered = "DELIVERED"
}
let status: OrderStatus = OrderStatus.Pending;
status = OrderStatus.Shipped;

console.log(status);

//Task (6)
function getMessage(s: OrderStatus): string {

    switch (s) {

        case OrderStatus.Pending:
            return "Your order is being prepared";

        case OrderStatus.Shipped:
            return "Your order is on the way";

        case OrderStatus.Delivered:
            return "Your order has arrived";
    }
}

console.log(getMessage(OrderStatus.Shipped));


//Task(7)
console.log(Object.values(OrderStatus));

console.log(Object.keys(Direction));

const directionNames = Object.keys(Direction).filter(
    key => isNaN(Number(key))
);

console.log(directionNames);


//Task(8)
function toOrderStatus(input: string): OrderStatus | undefined {

    if (Object.values(OrderStatus).includes(input as OrderStatus)) {
        return input as OrderStatus;
    }

    return undefined;
}

console.log(
    toOrderStatus("DELIVERED"),
    toOrderStatus("LOST"));


//Answer for the question : 
//I would choose a numeric enum when I need numbers
// to represent values.
// I would choose a string enum when I want readable
// values in JSON responses.