import {inject,Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Student,StudentInput} from './student';

@Injectable({providedIn:'root'})
export class StudentService {
  private readonly http=inject(HttpClient);
  private readonly url='/students-api/students';
  getStudents(){return this.http.get<Student[]>(this.url);}
  getStudentById(id:number){return this.http.get<Student>(this.url+'/'+id);}
  addStudent(student:StudentInput){return this.http.post<Student>(this.url,student);}
  updateStudent(id:number,student:StudentInput){return this.http.put<Student>(this.url+'/'+id,student);}
  deleteStudent(id:number){return this.http.delete<void>(this.url+'/'+id);}
}
