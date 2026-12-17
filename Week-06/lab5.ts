//lab(5)
export {};

interface Vehicle {
    id?: number;
    brand?: string;
    model?: string;
}

// Required 
type RegisteredVehicle = Required<Vehicle>;

// Readonly on top of Required 
type ReadonlyVehicle = Readonly<RegisteredVehicle>;

// vehicle object
const vehicle: ReadonlyVehicle = {
    id: 101,
    brand: "Toyota",
    model: "Innova"
};

console.log(`Vehicle ID: ${vehicle.id}`);
console.log(`Vehicle Brand: ${vehicle.brand}`);
console.log(`Vehicle Model: ${vehicle.model}`);


// vehicle.brand = "Honda"; 
// Error, Cannot assign to brand because it is a read only property.
