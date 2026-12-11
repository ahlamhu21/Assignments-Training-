function isValidJSON(text) {
    try {
        JSON.parse(text);
        return true;
    } catch (error) {
        console.log(error.message);
        return false;
    }
}
const tests = [
    '{"name": "Asha", "age": 25}',
    "{'name': 'Asha'}", 
    '{"name": "Asha", "age": 25,}', 
    '[1, 2, 3]',
    '{name: "Asha"}' 
];
for (const test of tests) {
    console.log(test, isValidJSON(test));
}
