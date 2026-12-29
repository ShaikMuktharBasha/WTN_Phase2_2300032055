export interface AcademicRecord {
  id: number;
  name: string;
  marks: number[];
  average(): number;
}

export class Student implements AcademicRecord {
  constructor(public id: number, public name: string, public marks: number[]) {}

  average(): number {
    if (this.marks.length === 0) return 0;
    let total = 0;
    for (const mark of this.marks) total += mark;
    return total / this.marks.length;
  }

  describe(): string {
    const average: number = this.average();
    const passed: boolean = average >= 40;
    return this.id + ' ' + this.name + ' | ' + average.toFixed(2) + ' | ' + (passed ? 'Pass' : 'Fail');
  }
}

export class EnrolledStudent extends Student {
  constructor(id: number, name: string, marks: number[], public department: string) {
    super(id, name, marks);
  }

  override describe(): string {
    return super.describe() + ' | ' + this.department;
  }
}

function display(students: Student[]): void {
  for (const student of students) console.log(student.describe());
}

display([
  new EnrolledStudent(1, 'Diya Rao', [84, 90], 'Computing'),
  new EnrolledStudent(2, 'Ravi Singh', [31, 38], 'Mathematics'),
  new Student(3, 'Noor Ahmed', [72, 76, 80]),
]);
