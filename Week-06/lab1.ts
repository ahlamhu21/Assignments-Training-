//Lab (1)
export {};

// Declare a tuple
let student: [number, string, number] = [101, "Amit", 85];

// Display student details
console.log(`Student ID: ${student[0]}`);
console.log(`Student Name: ${student[1]}`);
console.log(`Marks: ${student[2]}`);

// Use destructuring to extract the values
const [id, name, marks] = student;

// Display name in uppercase
console.log(`Student Name in Uppercase: ${name.toUpperCase()}`);



// Error, Type 'string' is not assignable to type 'number' at index 0, order matters
