import {Injectable,signal} from '@angular/core';
import {Student,StudentInput} from './student';
import {students} from './fixtures';

@Injectable({providedIn:'root'})
export class StudentService {
  private readonly records=signal<Student[]>(structuredClone(students));
  private nextId=Math.max(...students.map(student => student.studentId))+1;

  getStudents(){return this.records.asReadonly();}
  getStudentById(id:number){return this.records().find(student=>student.studentId===id);}
  addStudent(data:StudentInput){
    const student={...data,studentId:this.nextId++};
    this.records.update(records=>[...records,student]);
    return student;
  }
  updateStudent(id:number,data:StudentInput){
    if(!this.getStudentById(id)) throw new Error('Student not found');
    this.records.update(records=>records.map(student=>student.studentId===id?{...data,studentId:id}:student));
  }
  deleteStudent(id:number){this.records.update(records=>records.filter(student=>student.studentId!==id));}
}
