import {Component} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {students} from './fixtures';
@Component({selector:'wtn-root',imports:[CommonModule,FormsModule],templateUrl:'./directives.html'})
export class AppComponent {
  department='';
  today=new Date();
  get visible(){return students.filter(student=>!this.department || student.department===this.department);}
}
