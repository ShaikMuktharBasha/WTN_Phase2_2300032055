import {Component,inject} from '@angular/core';
import {ActivatedRoute,RouterLink} from '@angular/router';
import {AsyncPipe} from '@angular/common';
import {catchError,map,of,startWith,switchMap} from 'rxjs';
import {StudentService} from './student.service';

@Component({
  selector:'wtn-directory',imports:[RouterLink,AsyncPipe],
  template:'<h2>Student directory</h2>@if(state|async;as s){@if(s.error){<p role="alert">{{s.error}}</p>}@else if(s.loading){<p>Loading students…</p>}@else{<ul>@for(student of s.records;track student.studentId){<li><a [routerLink]="[student.studentId]">{{student.studentName}}</a></li>}@empty{<li>No students.</li>}</ul>}}'
})
export class DirectoryComponent {
  readonly state=inject(StudentService).getStudents().pipe(
    map(records=>({records,loading:false,error:''})),
    catchError(()=>of({records:[],loading:false,error:'Could not load students'})),
    startWith({records:[],loading:true,error:''})
  );
}

@Component({
  selector:'wtn-details',imports:[AsyncPipe],
  template:'@if(state|async;as s){@if(s.error){<p role="alert">{{s.error}}</p>}@else{@if(s.student;as student){<h2>{{student.studentName}}</h2><p>{{student.department}} · {{student.email}} · {{student.marks}}</p>}@else{<p>Loading profile…</p>}}}'
})
export class DetailsComponent {
  private readonly service=inject(StudentService);
  readonly state=inject(ActivatedRoute).paramMap.pipe(
    switchMap(params=>this.service.getStudentById(Number(params.get('id'))).pipe(
      map(student=>({student,error:''})),
      catchError(()=>of({student:null,error:'Could not load student'})),
      startWith({student:null,error:''})
    ))
  );
}
