import {useState} from 'react';
import {Link,NavLink,Outlet,Route,Routes,useLocation,useNavigate} from 'react-router-dom';
import {AuthProvider,CompleteProfile,Guard,Login,Register,StaffInvitationPage,useAuth} from './auth';
import {Courses,Departments,Faculty,Profile,Students} from './admin';
import {Attendance,Dashboard,Enrollment,Notifications,Reports,Roster,StaffAcademic,Transcript} from './academic';
import {Brand} from './brand';
import {Landing} from './landing';
import {errorMessage} from './api';
import {Page,Panel,ToastProvider,useApi,useToast} from './ui';

const links=[
  ['Overview','/dashboard',['ADMIN','FACULTY','STUDENT'],'◈'],
  ['Students','/students',['ADMIN'],'▤'],
  ['Departments','/departments',['ADMIN'],'▥'],
  ['Courses','/courses',['ADMIN'],'▣'],
  ['Faculty','/faculty',['ADMIN'],'◉'],
  ['Staff invitations','/staff-invitations',['ADMIN'],'✉'],
  ['Assigned courses','/assigned-courses',['FACULTY'],'▣'],
  ['Enrollment','/enrollment',['STUDENT'],'▣'],
  ['Attendance','/attendance',['ADMIN','FACULTY','STUDENT'],'◷'],
  ['Marks','/marks',['ADMIN','FACULTY'],'▧'],
  ['Semester results','/results',['STUDENT'],'▧'],
  ['Academic reports','/reports',['ADMIN','FACULTY','STUDENT'],'▥'],
  ['Notifications','/notifications',['ADMIN','FACULTY','STUDENT'],'◌'],
  ['My profile','/profile',['FACULTY','STUDENT'],'◉'],
  ['About','/about',['ADMIN','FACULTY','STUDENT'],'ⓘ'],
];

function Layout(){
  const {user,logout}=useAuth();
  const [collapsed,setCollapsed]=useState(false);
  const [open,setOpen]=useState(false);
  const [signingOut,setSigningOut]=useState(false);
  const navigate=useNavigate();
  const {pathname}=useLocation();
  const current=links.find(([,path])=>pathname===path||pathname.startsWith(path+'/'));
  const role=user.role[0]+user.role.slice(1).toLowerCase();
  const toast=useToast();
  async function signOut(){
    setSigningOut(true);
    try {await logout();navigate('/login',{replace:true});}
    catch(error){toast(errorMessage(error));}
    finally {setSigningOut(false);}
  }
  return <div className={'layout'+(collapsed?' collapsed':'')+(open?' menu-open':'')}>
    <a className="skip" href="#content">Skip to content</a>
    <aside id="portal-sidebar" className="sidebar">
      <Brand to="/dashboard" onClick={()=>setOpen(false)}/>
      <p className="nav-caption">Workspace</p>
      <nav aria-label="Portal navigation">{links.filter(link=>link[2].includes(user.role)).map(([label,to,,symbol])=>
        <NavLink end={to==='/dashboard'} to={to} key={to} title={label} onClick={()=>setOpen(false)}>
          <span aria-hidden="true" className="nav-icon">{symbol}</span><span className="nav-label">{label}</span>
        </NavLink>)}</nav>
    </aside>
    {open&&<button className="menu-overlay" type="button" aria-label="Close menu" onClick={()=>setOpen(false)}/>}
    <div className="content-frame"><header className="topbar">
      <button className="quiet menu-desktop" aria-controls="portal-sidebar" aria-expanded={!collapsed} onClick={()=>setCollapsed(!collapsed)}>☰ <span>Menu</span></button>
      <button className="quiet menu-mobile" aria-controls="portal-sidebar" aria-expanded={open} onClick={()=>setOpen(!open)}>☰ Menu</button>
      <div className="breadcrumb"><span>Portal</span><span aria-hidden="true">/</span><strong>{current?.[0]??'Workspace'}</strong></div>
      <div className="session"><span className="avatar" aria-hidden="true">{user.email[0].toUpperCase()}</span><div className="session-copy"><strong>{role}</strong><small>{user.email}</small></div>
        <button className="secondary" onClick={signOut} disabled={signingOut}>Sign out</button></div>
    </header><main id="content" className="content"><Outlet/></main></div>
  </div>;
}

function About(){
  const {user}=useAuth();
  const status=useApi('/auth/me');
  return <Page title="About this portal">
    <Panel title="Student Management System"><p>TalentNext brings course registration, attendance and examination results into a single university portal.</p>
      <p className="mt-3">Your account role determines which academic records and tools you can access.</p>
      <p className="mt-3">Signed in as {user.email}{status.data?' · Session verified':''}.</p>
    </Panel>
  </Page>;
}

function Message({title,description}){
  return <div className="message"><h1>{title}</h1><p>{description}</p><Link className="button" to="/dashboard">Return to dashboard</Link><Link className="text-link" to="/">Portal home <span aria-hidden="true">→</span></Link></div>;
}

export function App(){return <ToastProvider><AuthProvider><Routes>
  <Route index element={<Landing/>}/>
  <Route path="/login" element={<Login/>}/>
  <Route path="/register" element={<Register/>}/>
  <Route path="/unauthorized" element={<Message title="Access denied" description="Your role does not have access to this page."/>}/>
  <Route element={<Guard onboarding/>}>
    <Route path="complete-profile" element={<CompleteProfile/>}/>
  </Route>
  <Route element={<Guard/>}><Route element={<Layout/>}>
    <Route path="dashboard" element={<Dashboard/>}/>
    <Route path="attendance" element={<Attendance/>}/>
    <Route path="reports" element={<Reports/>}/>
    <Route path="notifications" element={<Notifications/>}/>
    <Route path="about" element={<About/>}/>
    <Route element={<Guard allow={['STUDENT','FACULTY']}/>}>
      <Route path="profile" element={<Profile/>}/>
    </Route>
    <Route element={<Guard allow={['ADMIN']}/>}>
      <Route path="students" element={<Students/>}/>
      <Route path="students/:id" element={<Profile/>}/>
      <Route path="departments" element={<Departments/>}/>
      <Route path="courses" element={<Courses/>}/>
      <Route path="faculty" element={<Faculty/>}/>
      <Route path="staff-invitations" element={<StaffInvitationPage/>}/>
    </Route>
    <Route element={<Guard allow={['STUDENT']}/>}>
      <Route path="enrollment" element={<Enrollment/>}/>
      <Route path="results" element={<Transcript/>}/>
    </Route>
    <Route element={<Guard allow={['FACULTY','ADMIN']}/>}>
      <Route path="assigned-courses" element={<Roster/>}/>
      <Route path="marks" element={<StaffAcademic/>}/>
    </Route>
  </Route></Route>
  <Route path="*" element={<Message title="Page not found" description="The requested portal page is unavailable."/>}/>
</Routes></AuthProvider></ToastProvider>;}
