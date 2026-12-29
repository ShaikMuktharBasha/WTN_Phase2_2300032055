import {Component,inject} from '@angular/core';
import {FormsModule,NgForm} from '@angular/forms';
import {StudentInput} from './student';
import {StudentService} from './student.service';

const empty=():StudentInput=>({studentName:'',department:'',email:'',marks:0});
@Component({selector:'wtn-forms',imports:[FormsModule],templateUrl:'./forms.html'})
export class StudentFormsComponent {
  private readonly service=inject(StudentService);
  model=empty();
  status='';error='';saving=false;
  saveTemplate(form:NgForm){
    if(form.valid)this.save(this.model,()=>form.resetForm(empty()));
  }

  private save(input:StudentInput, reset:()=>void){
    if(this.saving)return;
    this.saving=true;this.status='';this.error='';
    this.service.addStudent(input).subscribe({
      next:student=>{this.status='Registered '+student.studentName;reset();this.saving=false;},
      error:failure=>{this.error=failure.error?.message||'Registration failed';this.saving=false;}
    });
  }
}
