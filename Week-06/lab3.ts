//lab (3)
export {};

interface Book {
    id: number;
    title: string;
    author: string;
    price: number;
}

// Partial utility type
type UpdateBook = Partial<Book>;

// original book object
const book: Book = {
    id: 1,
    title: "The Alchemist",
    author: "Paulo Coelho",
    price: 500
};

// update object 
const priceUpdate: UpdateBook = {
    price: 600
};

// original price
console.log(`Original Book Price: ${book.price}`);

// Merge objects 
const updatedBook: Book = { ...book, ...priceUpdate };

// updated price
console.log(`Updated Book Price: ${updatedBook.price}`);



// Error, '{ price: number; }' is missing the following properties from type 'Book': id, title, author.