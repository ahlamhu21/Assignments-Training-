//Four Callback functions:

function add(a, b) {
    return a + b;
}

function multi(a, b) {
    return a * b;
}

function subtract(a, b) {
    return a - b;
}

function divide(a, b) {
    return a / b;
}

function calculator(a, b, callback) {
    return callback(a, b);
}

console.log(calculator(3, 5, add));
console.log(calculator(25, 4, multi));
console.log(calculator(7, 9, subtract));
console.log(calculator(8, 4, divide));
