import {Component,inject} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {StudentService} from './student.service';
import {Student,StudentInput} from './student';
const empty=():StudentInput=>({studentName:'',department:'',email:'',marks:0});
@Component({selector:'wtn-root',imports:[FormsModule],templateUrl:'./directory.html'})
export class AppComponent {
  private readonly service=inject(StudentService);
  readonly records=this.service.getStudents();
  form=empty();editing:number|null=null;
  edit(student:Student){const record=this.service.getStudentById(student.studentId);if(record){this.editing=record.studentId;this.form={...record};}}
  submit(){if(this.editing===null)this.service.addStudent(this.form);else this.service.updateStudent(this.editing,this.form);this.reset();}
  remove(id:number){this.service.deleteStudent(id);if(this.editing===id)this.reset();}
  reset(){this.editing=null;this.form=empty();}
}
