import {Component} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {HeaderComponent,FooterComponent} from './shell';
import {students} from './fixtures';
@Component({
  selector:'wtn-student', imports:[FormsModule],
  template:'<article><h2>Student profile</h2><label>Name <input [(ngModel)]="student.studentName" [disabled]="locked"></label><p>{{student.studentName}} · {{student.department}}</p><button (click)="locked=!locked">{{locked?"Unlock":"Lock"}} name</button></article>'
})
export class StudentComponent { student={...students[0]}; locked=false; }
@Component({selector:'wtn-root',imports:[HeaderComponent,FooterComponent,StudentComponent],template:'<wtn-header/><wtn-student/><wtn-footer/>'})
export class AppComponent {}
