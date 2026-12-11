const product = {
    id: 1,
    name: "Pen",
    price: 20,
    inStock: true,
    tags: ["stationery", "school"],
    createdOn: new Date(),
    discount: undefined,
    getLabel() {
        return this.name + " - " + this.price;
    }
};

const json = JSON.stringify(product);
console.log(json);
const parsed = JSON.parse(json);
console.log(parsed);

