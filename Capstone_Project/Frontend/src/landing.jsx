import {ArrowRight,ArrowUpRight,BarChart3,BookOpen,CalendarCheck,Files,GraduationCap,LayoutDashboard,Settings2,ShieldCheck,Users} from 'lucide-react';
import {Link} from 'react-router-dom';
import {useAuth} from './auth';
import {Brand} from './brand';

const roles=[
  [GraduationCap,'Students','Choose courses, follow your attendance, and review semester results.'],
  [BookOpen,'Faculty','Manage course rosters, record attendance, and publish marks.'],
  [ShieldCheck,'Administrators','Maintain the academic catalogue, invite staff, and review institution-wide reports.'],
];
const features=[
  [BookOpen,'Course enrollment','Browse eligible courses and manage enrollment in one place.'],
  [CalendarCheck,'Attendance','Record sessions and track attendance by course.'],
  [Files,'Results','Review published grades and print result sheets.'],
  [BarChart3,'Academic reports','Follow academic performance and export student reports.'],
  [Users,'People and courses','Manage records, departments, and faculty assignments.'],
  [ShieldCheck,'Role-based access','Students, faculty, and administrators see the tools for their work.'],
];
const previewAreas=[
  [BookOpen,'Course enrollment'],[CalendarCheck,'Attendance history'],[Files,'Semester results'],
];

function WorkspacePreview(){
  return <figure className="workspace-preview" aria-label="Student workspace interface preview">
    <div className="preview-chrome"><span/><span/><span/><div>TalentNext / Workspace</div></div>
    <div className="preview-app">
      <aside className="preview-rail" aria-hidden="true">
        <span className="preview-brand">T</span>
        <LayoutDashboard/><BookOpen/><CalendarCheck/><Files/><Settings2/>
      </aside>
      <div className="preview-workspace"><span className="preview-context">Student workspace</span>
        <h2>Academic overview</h2>
        <div className="preview-tools">{previewAreas.map(([Icon,label])=>
          <div key={label}><span className="feature-icon"><Icon size={17} aria-hidden="true"/></span><span>{label}</span></div>)}</div>
        <div className="preview-detail"><BarChart3 size={19} aria-hidden="true"/>
          <div><strong>Academic progress</strong><small>Attendance, grades, and credits</small></div>
        </div>
      </div>
    </div>
  </figure>;
}

export function Landing(){
  const {user}=useAuth();
  const destination=user?.profileRequired?'/complete-profile':user?'/dashboard':'/login';
  const accountAction=user?.profileRequired?'Complete profile':'Open dashboard';
  return <div className="landing">
    <a className="skip" href="#landing-main">Skip to content</a>
    <header className="public-header"><div className="public-width public-nav">
      <Brand/>
      <nav aria-label="Home navigation">
        <a className="public-section-link" href="#features">Features</a>
        <a className="public-section-link" href="#access">Roles</a>
        <Link className="button secondary" to={destination}>{user?accountAction:'Sign in'}<ArrowUpRight size={16} aria-hidden="true"/></Link>
      </nav>
    </div></header>
    <main id="landing-main">
      <section className="public-width landing-hero">
        <div className="hero-copy">
          <h1>Academic work<br className="hero-break"/> in one place.</h1>
          <p className="hero-description">Manage enrollment, attendance, grading, and reporting across your institution.</p>
          <div className="hero-actions">
            <Link className="button" to={destination}>{user?accountAction:'Enter the portal'}<ArrowRight size={18} aria-hidden="true"/></Link>
            {!user&&<Link className="button secondary" to="/register">Create an account</Link>}
          </div>
        </div>
        <WorkspacePreview/>
      </section>
      <section className="landing-access" id="access"><div className="public-width">
        <h2>A workspace for every role</h2>
        <div className="role-grid">{roles.map(([Icon,label,description])=>
          <article className="role-card" key={label}><span className="feature-icon"><Icon size={20} aria-hidden="true"/></span>
            <div><h3>{label}</h3><p>{description}</p></div></article>)}</div>
      </div></section>
      <section className="public-width landing-features" id="features">
        <h2>Academic workflows</h2>
        <div className="feature-grid">{features.map(([Icon,label,description])=>
          <article className="feature-card" key={label}><Icon size={21} aria-hidden="true"/><h3>{label}</h3><p>{description}</p></article>)}</div>
      </section>
      <section className="public-width landing-cta">
        <div><h2>{user?'Open your workspace':'Get started with TalentNext'}</h2>
          {!user&&<p>Students can register directly. Admin and Faculty accounts require an invitation.</p>}</div>
        <Link className="button" to={user?destination:'/register'}>{user?accountAction:'Register'}<ArrowRight size={17} aria-hidden="true"/></Link>
      </section>
    </main>
    <footer className="public-width public-footer"><Brand/><span>Wipro TalentNext Phase 2 Capstone</span><Link to={destination}>{user?accountAction:'Sign in'}</Link></footer>
  </div>;
}
