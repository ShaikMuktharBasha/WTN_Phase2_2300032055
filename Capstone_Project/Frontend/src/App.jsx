import {useEffect,useState} from 'react';
import {ArrowLeft,BarChart3,Bell,BookOpen,Building2,CalendarCheck,ChevronDown,ChevronRight,
  CircleHelp,ClipboardList,FileCheck,FileQuestion,GraduationCap,LayoutDashboard,LogOut,
  MailPlus,Menu as MenuIcon,PanelLeftClose,PanelLeftOpen,ShieldAlert,UserRound,Users} from 'lucide-react';
import {Link,NavLink,Outlet,Route,Routes,useLocation,useNavigate} from 'react-router-dom';
import {AuthProvider,CompleteProfile,Guard,Login,Register,StaffInvitationPage,useAuth} from './auth';
import {Courses,Departments,Faculty,Profile,Students} from './admin';
import {Attendance,Dashboard,Enrollment,Notifications,Reports,Roster,StaffAcademic,Transcript} from './academic';
import {Brand} from './brand';
import {Landing} from './landing';
import {errorMessage} from './api';
import {Menu,Page,Panel,ToastProvider,useApi,useToast} from './ui';

const everyone=['ADMIN','FACULTY','STUDENT'];
const staff=['ADMIN','FACULTY'];
const personal=['FACULTY','STUDENT'];
const navigation=[
  ['Workspace',[
    ['Overview','/dashboard',everyone,LayoutDashboard],
    ['Notifications','/notifications',everyone,Bell],
  ]],
  ['Academic',[
    ['Assigned courses','/assigned-courses',['FACULTY'],BookOpen],
    ['Enrollment','/enrollment',['STUDENT'],BookOpen],
    ['Attendance','/attendance',everyone,CalendarCheck],
    ['Marks','/marks',staff,ClipboardList],
    ['Semester results','/results',['STUDENT'],FileCheck],
    ['Academic reports','/reports',everyone,BarChart3],
  ]],
  ['Management',[
    ['Students','/students',['ADMIN'],GraduationCap],
    ['Departments','/departments',['ADMIN'],Building2],
    ['Courses','/courses',['ADMIN'],BookOpen],
    ['Faculty','/faculty',['ADMIN'],Users],
    ['Staff invitations','/staff-invitations',['ADMIN'],MailPlus],
  ]],
  ['Account',[
    ['My profile','/profile',personal,UserRound],
    ['About','/about',everyone,CircleHelp],
  ]],
];

function Layout(){
  const {user,logout}=useAuth();
  const [collapsed,setCollapsed]=useState(false);
  const [open,setOpen]=useState(false);
  const [signingOut,setSigningOut]=useState(false);
  const navigate=useNavigate();
  const {pathname}=useLocation();
  const current=navigation.flatMap(([,links])=>links).find(([,path])=>pathname===path||pathname.startsWith(path+'/'));
  const role=user.role[0]+user.role.slice(1).toLowerCase();
  const toast=useToast();

  useEffect(()=>{
    if(!open)return;
    function closeOnEscape(event){
      if(event.key==='Escape')setOpen(false);
    }
    window.addEventListener('keydown',closeOnEscape);
    return ()=>window.removeEventListener('keydown',closeOnEscape);
  },[open]);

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
      <nav aria-label="Portal navigation">{navigation.map(([group,links])=>{
        const allowed=links.filter(([, ,roles])=>roles.includes(user.role));
        if(!allowed.length)return null;
        return <div className="nav-group" key={group}>
          <p className="nav-caption">{group}</p>
          {allowed.map(([label,to,,Icon])=><NavLink end={to==='/dashboard'} to={to} key={to}
            title={label} onClick={()=>setOpen(false)}>
            <Icon className="nav-icon" size={18} aria-hidden="true"/><span className="nav-label">{label}</span>
          </NavLink>)}
        </div>;
      })}</nav>
    </aside>
    {open&&<button className="menu-overlay" type="button" aria-label="Close menu" onClick={()=>setOpen(false)}/>}
    <div className="content-frame"><header className="topbar">
      <button className="icon-button menu-desktop" aria-label={collapsed?'Expand sidebar':'Collapse sidebar'}
        aria-controls="portal-sidebar" aria-expanded={!collapsed} onClick={()=>setCollapsed(!collapsed)}>
        {collapsed?<PanelLeftOpen size={19}/>:<PanelLeftClose size={19}/>}
      </button>
      <button className="icon-button menu-mobile" aria-label="Open navigation" aria-controls="portal-sidebar"
        aria-expanded={open} onClick={()=>setOpen(!open)}><MenuIcon size={20}/></button>
      <nav className="breadcrumb" aria-label="Breadcrumb">
        <Link to="/dashboard">Workspace</Link><ChevronRight size={14} aria-hidden="true"/>
        <strong aria-current="page">{current?.[0]??'Overview'}{pathname.startsWith('/students/')?' / Profile':''}</strong>
      </nav>
      <div className="session">
        <NavLink className="icon-button" to="/notifications" aria-label="Notifications" title="Notifications"><Bell size={19}/></NavLink>
        <Menu label="Account menu" className="account-menu"
          trigger={<><span className="avatar" aria-hidden="true">{user.email[0].toUpperCase()}</span><span className="session-copy">{role}</span><ChevronDown size={15} aria-hidden="true"/></>}>
          <div className="account-identity"><strong>{role}</strong><small>{user.email}</small></div>
          {personal.includes(user.role)&&<Link to="/profile"><UserRound size={16}/> My profile</Link>}
          <Link to="/about"><CircleHelp size={16}/> About this portal</Link>
          <button type="button" onClick={signOut} disabled={signingOut}><LogOut size={16}/> Sign out</button>
        </Menu>
      </div>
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
  const Icon=title==='Access denied'?ShieldAlert:FileQuestion;
  return <main className="message-page"><Brand/><section className="message">
    <span className="feature-icon"><Icon size={24} aria-hidden="true"/></span>
    <h1>{title}</h1><p>{description}</p>
    <div className="actions"><Link className="button" to="/dashboard"><ArrowLeft size={16}/> Return to dashboard</Link>
      <Link className="button secondary" to="/">Portal home</Link></div>
  </section></main>;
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
