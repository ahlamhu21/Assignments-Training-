//Count Vowels

function countVowels(str) {
    let count = 0;
    const vowels = "aeiou";
    for (let ch of str.toLowerCase()) {
        if (vowels.includes(ch)) {
            count++;
        }
    }
    return count;
}
    
console.log("Vowel Count:", countVowels("hello"));