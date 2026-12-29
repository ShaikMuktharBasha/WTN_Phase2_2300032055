import {Component,Input,OnChanges,OnInit,DoCheck,AfterContentInit,AfterContentChecked,AfterViewInit,AfterViewChecked,OnDestroy,SimpleChanges} from '@angular/core';
import {Student} from './student';
import {students} from './fixtures';
@Component({selector:'wtn-observer',template:'<p>Viewing {{student.studentName}}</p><ng-content/>'})
export class ObserverComponent implements OnChanges,OnInit,DoCheck,AfterContentInit,AfterContentChecked,AfterViewInit,AfterViewChecked,OnDestroy {
  @Input({required:true}) student!:Student;
  private timer?:ReturnType<typeof setInterval>;
  ngOnChanges(changes:SimpleChanges){console.info('ngOnChanges',changes);}
  ngOnInit(){console.info('ngOnInit');this.timer=setInterval(()=>console.info('Active student',this.student.studentId),5000);}
  ngDoCheck(){console.info('ngDoCheck');}
  ngAfterContentInit(){console.info('ngAfterContentInit');}
  ngAfterContentChecked(){console.info('ngAfterContentChecked');}
  ngAfterViewInit(){console.info('ngAfterViewInit');}
  ngAfterViewChecked(){console.info('ngAfterViewChecked');}
  ngOnDestroy(){clearInterval(this.timer);console.info('ngOnDestroy');}
}
@Component({
  selector:'wtn-root',imports:[ObserverComponent],
  template:'<h1>Lifecycle observer</h1><button (click)="index=(index+1)%records.length">Next student</button> <button (click)="visible=!visible">Toggle observer</button>@if(visible && records.length){<wtn-observer [student]="records[index]"><small>Projected profile content</small></wtn-observer>}'
})
export class AppComponent implements OnInit {
  records:Student[]=[];index=0;visible=true;
  ngOnInit(){this.records=students;console.info('Loaded',students.length,'records');}
}
