import {AfterViewInit,Component,inject,OnInit,ViewChild} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {MatToolbarModule} from '@angular/material/toolbar';
import {MatSidenavModule} from '@angular/material/sidenav';
import {MatTableModule,MatTableDataSource} from '@angular/material/table';
import {MatPaginator,MatPaginatorModule} from '@angular/material/paginator';
import {MatSort,MatSortModule} from '@angular/material/sort';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatButtonModule} from '@angular/material/button';
import {MatDialog,MatDialogModule,MatDialogRef,MAT_DIALOG_DATA} from '@angular/material/dialog';
import {Student,StudentInput} from './student';
import {StudentService} from './student.service';

@Component({
  selector:'wtn-student-dialog',imports:[FormsModule,MatDialogModule,MatFormFieldModule,MatInputModule,MatButtonModule],
  templateUrl:'./student-dialog.html'
})
export class StudentDialog {
  readonly ref=inject(MatDialogRef<StudentDialog>);
  readonly student=inject<Student|null>(MAT_DIALOG_DATA);
  value:StudentInput=this.student ? {...this.student} : {studentName:'',department:'',email:'',marks:0};
}

@Component({
  selector:'wtn-delete-dialog',imports:[MatDialogModule,MatButtonModule],
  template:'<h2 mat-dialog-title>Delete student?</h2><mat-dialog-content>Remove {{name}} from the directory?</mat-dialog-content><mat-dialog-actions><button mat-button mat-dialog-close>Cancel</button><button mat-flat-button [mat-dialog-close]="true">Delete</button></mat-dialog-actions>'
})
export class DeleteDialog { readonly name=inject<string>(MAT_DIALOG_DATA); }

@Component({
  selector:'wtn-root',
  imports:[MatToolbarModule,MatSidenavModule,MatTableModule,MatPaginatorModule,MatSortModule,MatFormFieldModule,MatInputModule,MatButtonModule],
  templateUrl:'./material.html'
})
export class AppComponent implements OnInit,AfterViewInit {
  private readonly service=inject(StudentService);
  private readonly dialog=inject(MatDialog);
  readonly table=new MatTableDataSource<Student>();
  readonly columns=['studentName','department','email','marks','actions'] as const;
  @ViewChild(MatPaginator) paginator!:MatPaginator;
  @ViewChild(MatSort) sort!:MatSort;
  loading=false;error='';notice='';
  ngOnInit(){this.reload();}
  ngAfterViewInit(){this.table.paginator=this.paginator;this.table.sort=this.sort;}
  reload(){
    this.loading=true;this.error='';
    this.service.getStudents().subscribe({
      next:students=>{this.table.data=students;this.loading=false;},
      error:error=>{this.failed(error);this.loading=false;}
    });
  }
  filter(query:string){this.table.filter=query.trim().toLowerCase();this.paginator.firstPage();}
  edit(student:Student|null){
    if(student){
      this.service.getStudentById(student.studentId).subscribe({
        next:record=>this.openEditor(record),error:error=>this.failed(error)
      });
    }else this.openEditor(null);
  }
  private openEditor(student:Student|null){
    this.dialog.open(StudentDialog,{data:student,width:'460px'}).afterClosed().subscribe((data:StudentInput|undefined)=>{
      if(!data)return;
      const request=student?this.service.updateStudent(student.studentId,data):this.service.addStudent(data);
      request.subscribe({next:()=>{this.notice='Student saved.';this.reload();},error:error=>this.failed(error)});
    });
  }
  remove(student:Student){
    this.dialog.open(DeleteDialog,{data:student.studentName}).afterClosed().subscribe(confirm=>{
      if(confirm)this.service.deleteStudent(student.studentId).subscribe({
        next:()=>{this.notice='Student removed.';this.reload();},error:error=>this.failed(error)
      });
    });
  }
  private failed(error:{error?:{message?:string}}){this.error=error.error?.message||'Could not complete the request.';}
}
