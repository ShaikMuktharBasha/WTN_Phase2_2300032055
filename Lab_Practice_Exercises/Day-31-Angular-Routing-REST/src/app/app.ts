import {Component} from '@angular/core';
import {Routes,RouterOutlet,RouterLink} from '@angular/router';
import {HeaderComponent,FooterComponent,HomeComponent} from './shell';
import {DirectoryComponent,DetailsComponent} from './directory';
import {StudentFormsComponent} from './forms';

export const routes:Routes=[
  {path:'home',component:HomeComponent},
  {path:'students',component:DirectoryComponent},
  {path:'students/:id',component:DetailsComponent},
  {path:'add-student',component:StudentFormsComponent},
  {path:'',pathMatch:'full',redirectTo:'home'},
  {path:'**',redirectTo:'home'},
];
@Component({
  selector:'wtn-root',imports:[HeaderComponent,FooterComponent,RouterLink,RouterOutlet],
  template:'<wtn-header/><nav><a routerLink="/home">Home</a><a routerLink="/students">Students</a><a routerLink="/add-student">Add student</a></nav><router-outlet/><wtn-footer/>'
})
export class AppComponent {}
