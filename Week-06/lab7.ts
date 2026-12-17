//lab (7)
export {};

interface LibraryItem {
    id: number;
    title: string;
    author: string;
    copies: number;
    isbn?: string;
}

// types: NewItem, ItemUpdate, ItemSummary, CatalogRecord
type NewItem = Omit<LibraryItem, "id">;
type ItemUpdate = Partial<NewItem>;
type ItemSummary = Pick<LibraryItem, "title" | "author">;
type CatalogRecord = Readonly<Required<LibraryItem>>;

// tuple type
type Loan = [itemId: number, borrower: string, days: number];

const inventory: LibraryItem[] = [];
let nextId = 1;


function addItem(item: NewItem): LibraryItem {
    const newItem: LibraryItem = { id: nextId++, ...item };
    inventory.push(newItem);
    return newItem;
}

function updateItem(id: number, changes: ItemUpdate): LibraryItem | undefined {
    const item = inventory.find((i) => i.id === id);
    if (!item) return undefined;
    Object.assign(item, changes);
    return item;
}

function getField<K extends keyof LibraryItem>(
    item: LibraryItem,
    key: K
): LibraryItem[K] {
    return item[key];
}

// Add & print inventory
addItem({ title: "Clean Code", author: "Robert C. Martin", copies: 3 });
addItem({ title: "Refactoring", author: "Martin Fowler", copies: 2 });

console.log("Inventory:");
inventory.forEach((item) => {
    console.log(`${item.id}. ${item.title} by ${item.author} (${item.copies} copies)`);
});

console.log();

// Update 
updateItem(2, { copies: 5 });
const updatedItem = inventory.find((i) => i.id === 2)!;
console.log(`Updated copies of "${updatedItem.title}": ${updatedItem.copies}`);

console.log();


const loans: Loan[] = [
    [1, "Amit", 14],
    [2, "Priya", 7]
];

console.log("Loans:");
for (const [itemId, borrower, days] of loans) {
    const item = inventory.find((i) => i.id === itemId)!;
    console.log(`${borrower} borrowed "${item.title}" for ${days} days`);
}

console.log();

const catalogRecord: CatalogRecord = {
    id: 2,
    title: "Refactoring",
    author: "Martin Fowler",
    copies: 5,
    isbn: updatedItem.isbn ?? "N/A"
};

console.log(
    `Catalog Record: ${catalogRecord.id} | ${catalogRecord.title} | ISBN: ${catalogRecord.isbn}`
);