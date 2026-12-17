//Array Operations

const numbers = [12, 5, 8, 21, 3];

let sum = 0;
let largest = numbers[0];

for (let num of numbers) {
    sum = sum + num;
    if (num > largest) {
        largest = num;
    }
}
const evenNumbers = numbers.filter(num => num % 2 === 0);

console.log("Sum:", sum);
console.log("Largest:", largest);
console.log("Even Numbers:", evenNumbers);