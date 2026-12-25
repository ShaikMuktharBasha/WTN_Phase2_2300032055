import {Component} from '@angular/core';
import {HeaderComponent,FooterComponent,HomeComponent} from './shell';
import {students} from './fixtures';
@Component({selector:'wtn-student',template:'<article><h2>Student</h2><p>{{student.studentName}} · {{student.department}}</p></article>'})
export class StudentComponent { student=students[0]; }
@Component({selector:'wtn-root',imports:[HeaderComponent,FooterComponent,HomeComponent,StudentComponent],template:'<wtn-header/><wtn-home/><wtn-student/><wtn-footer/>'})
export class AppComponent {}
