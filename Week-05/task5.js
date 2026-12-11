function login(username) {
    return new Promise((resolve, reject) => {
        setTimeout(() => {
            if (!username.trim()) reject(new Error("Username is empty"));
            else resolve({ id: 1, name: username });
        }, 500);
    });
}
function getCart(user) {
    return new Promise(resolve => {
        setTimeout(() => {
            console.log("Loading cart for", user.name);
            resolve([{ name: "Pen", price: 20, qty: 2 }, { name: "Book", price: 350, qty: 1 }]);
        }, 500);
    });
}
function placeOrder(cart) {
    return new Promise(resolve => {
        setTimeout(() => {
            const count = cart.reduce((sum, item) => sum + item.qty, 0);
            const total = cart.reduce((sum, item) => sum + item.price * item.qty, 0);
            resolve(`Receipt: ${count} items, total ₹${total}`);
        }, 500);
    });
}

function checkout(username) {
    return login(username)
        .then(user => { console.log("Logged in:", user.name); return getCart(user); })
        .then(cart => placeOrder(cart))
        .then(receipt => console.log(receipt))
        .catch(error => console.log("Checkout failed:", error.message));
}
checkout("Asha").then(() => checkout(""));

