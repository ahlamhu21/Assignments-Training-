//Student Object

const student = {
    name: "John",
    rollNo: 101,
    marks: [80, 90, 85],
    getAverage() {
    let total = 0;
    
    for (let mark of this.marks) {
    total = total + mark;
    }
    
    return total / this.marks.length;
    }
};
    
    console.log("Student Name:", student.name);
    console.log("Roll No:", student.rollNo);
    console.log("Marks:", student.marks);
    console.log("Average:", student.getAverage());