//lab (4)
export {};

interface Customer {
    id: number;
    name: string;
    email: string;
    password: string;
}

// Pick to keep only name and email
type CustomerContact = Pick<Customer, "name" | "email">;

// Omit to exclude password ..keeps id, name, email
type CustomerPublic = Omit<Customer, "password">;

// objects using both types
const contactInfo: CustomerContact = {
    name: "Priya",
    email: "priya@gmail.com"
};

const publicInfo: CustomerPublic = {
    id: 101,
    name: "Priya",
    email: "priya@gmail.com"
};

// Display 
console.log("Customer Contact Information:");
console.log(`Name: ${contactInfo.name}`);
console.log(`Email: ${contactInfo.email}`);

console.log(); 

console.log("Customer Public Information:");
console.log(`ID: ${publicInfo.id}`);
console.log(`Name: ${publicInfo.name}`);
console.log(`Email: ${publicInfo.email}`);

// Error, Object literal specify known properties, and password does not exist in type CustomerPublic