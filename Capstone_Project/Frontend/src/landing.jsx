import {Link} from 'react-router-dom';
import {useAuth} from './auth';
import {Brand} from './brand';

const roles = [
  {title:'Students', symbol:'↗', color:'peach', description:'Enroll, track attendance, and view results.'},
  {title:'Faculty', symbol:'✦', color:'lilac', description:'View rosters, take attendance, and publish results.'},
  {title:'Administrators', symbol:'◈', color:'sand', description:'Manage records and review reports.'},
];

export function Landing(){
  const {user}=useAuth();
  const destination=user?.profileRequired?'/complete-profile':user?'/dashboard':'/login';
  const accountAction=user?.profileRequired?'Complete profile':'Open dashboard';
  return <div className="landing">
    <a className="skip" href="#landing-main">Skip to content</a>
    <header className="public-header">
      <div className="public-width public-nav">
        <Brand/>
        <nav aria-label="Home navigation">
          <a className="public-section-link" href="#access">Who it’s for</a>
          <Link className="button public-signin" to={destination}>{user?accountAction:'Sign in'} <span aria-hidden="true">↗</span></Link>
        </nav>
      </div>
    </header>
    <main id="landing-main">
      <section className="public-width landing-hero">
        <div className="hero-copy">
          <p className="eyebrow"><span aria-hidden="true"/> Academic portal</p>
          <h1>Campus life,<br/><em>connected.</em></h1>
          <p className="hero-description">Courses, attendance, and results in one place.</p>
          <div className="hero-actions">
            <Link className="button" to={destination}>{user?accountAction:'Enter the portal'} <span aria-hidden="true">↗</span></Link>
            {!user&&<Link className="text-link" to="/register">Register as a student <span aria-hidden="true">→</span></Link>}
          </div>
        </div>
        <figure className="hero-visual">
          <img src="/campus-library.webp" alt="A university library with warm reading lamps and terracotta arches" width="1200" height="800" fetchpriority="high"/>
        </figure>
      </section>
      <section className="landing-access" id="access" aria-labelledby="access-title">
        <div className="public-width">
          <h2 id="access-title">A workspace for every role.</h2>
          <div className="role-grid">{roles.map(role=><article className="role-card" key={role.title}>
            <span className={'role-symbol '+role.color} aria-hidden="true">{role.symbol}</span>
            <div><h3>{role.title}</h3><p>{role.description}</p></div>
          </article>)}</div>
        </div>
      </section>
    </main>
    <footer className="public-width public-footer">TalentNext Capstone · Student Management System</footer>
  </div>;
}
