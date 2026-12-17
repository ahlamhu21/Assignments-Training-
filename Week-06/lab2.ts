//lab(2)
export {};

interface Product {
    id: number;
    name: string;
    price: number;
    category: string;
}

//ProductKeys using keyof
type ProductKeys = keyof Product; 
// ProductKeys = "id" | "name" | "price" | "category"

// product object
const laptop: Product = {
    id: 1,
    name: "Laptop",
    price: 55000,
    category: "Electronics"
};

// displayProductProperty() function
function displayProductProperty(product: Product, key: ProductKeys): void {
    console.log(`Product Property: ${key}`);
    console.log(`Value: ${product[key]}`);
}

// Call function
displayProductProperty(laptop, "name");
console.log(); 
displayProductProperty(laptop, "price");


// Error, type '"brand"' is not assigned to parameter of type ProductKeys