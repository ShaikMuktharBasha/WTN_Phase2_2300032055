import {Component,inject} from '@angular/core';
import {FormsModule,NgForm,ReactiveFormsModule,NonNullableFormBuilder,Validators} from '@angular/forms';
import {StudentInput} from './student';
import {StudentService} from './student.service';

const empty=():StudentInput=>({studentName:'',department:'',email:'',marks:0});
@Component({selector:'wtn-forms',imports:[FormsModule,ReactiveFormsModule],templateUrl:'./forms.html'})
export class StudentFormsComponent {
  private readonly service=inject(StudentService);
  private readonly builder=inject(NonNullableFormBuilder);
  model=empty();
  status='';error='';saving=false;
  readonly registration=this.builder.group({
    studentName:['',[Validators.required,Validators.minLength(2)]],
    department:['',[Validators.required,Validators.pattern(/^[A-Za-z][A-Za-z &-]*$/)]],
    email:['',[Validators.required,Validators.email]],
    marks:[0,[Validators.required,Validators.min(0),Validators.max(100)]]
  });

  saveTemplate(form:NgForm){
    if(form.valid)this.save(this.model,()=>form.resetForm(empty()));
  }

  saveReactive(){
    this.registration.markAllAsTouched();
    if(this.registration.valid)this.save(this.registration.getRawValue(),()=>this.registration.reset());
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
