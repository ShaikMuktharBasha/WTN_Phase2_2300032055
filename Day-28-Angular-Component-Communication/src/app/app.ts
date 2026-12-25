import {Component,Input,Output,EventEmitter} from '@angular/core';
import {Student} from './student';
import {students} from './fixtures';
@Component({selector:'wtn-card',template:'<article><strong>{{student.studentName}}</strong><p>{{student.department}} · {{student.marks}}</p><button (click)="selected.emit(student)">Select</button></article>'})
export class StudentCardComponent {
  @Input({required:true}) student!:Student;
  @Output() selected=new EventEmitter<Student>();
}
@Component({
  selector:'wtn-root',imports:[StudentCardComponent],
  template:'<h1>Student directory</h1>@for(student of students;track student.studentId){<wtn-card [student]="student" (selected)="selection=$event"/>}@if(selection){<p role="status">Selected {{selection.studentName}}</p>}'
})
export class ParentComponent {
  readonly students=students;
  selection?:Student;
}
export {ParentComponent as AppComponent};
