import {Link} from 'react-router-dom';
import {useAuth} from './auth';
import {Brand} from './brand';

const roles = [
  {title:'Students', symbol:'↗', color:'peach', description:'Plan your semester, keep an eye on attendance, and see your published results in one place.'},
  {title:'Faculty', symbol:'✦', color:'lilac', description:'Open your assigned course rosters, record attendance, and publish examination results.'},
  {title:'Administrators', symbol:'◈', color:'sand', description:'Manage students, faculty, departments, and courses, and review institutional reports.'},
];

export function Landing(){
  const {user}=useAuth();
  const destination=user?'/dashboard':'/login';
  const action=user?'Open dashboard':'Sign in';
  return <div className="landing">
    <a className="skip" href="#landing-main">Skip to content</a>
    <header className="public-header">
      <div className="public-width public-nav">
        <Brand/>
        <nav aria-label="Home navigation">
          <a className="public-section-link" href="#access">Who it’s for</a>
          <Link className="button public-signin" to={destination}>{action} <span aria-hidden="true">↗</span></Link>
        </nav>
      </div>
    </header>
    <main id="landing-main">
      <section className="public-width landing-hero">
        <div className="hero-copy">
          <p className="eyebrow"><span aria-hidden="true"/> Academic portal</p>
          <h1>Campus life,<br/><em>connected.</em></h1>
          <p className="hero-description">From choosing courses to checking your results, manage your academic journey in one place.</p>
          <div className="hero-actions">
            <Link className="button" to={destination}>{user?'Open dashboard':'Enter the portal'} <span aria-hidden="true">↗</span></Link>
            {!user&&<Link className="text-link" to="/register">Register as a student <span aria-hidden="true">→</span></Link>}
          </div>
        </div>
        <figure className="hero-visual">
          <img src="/campus-courtyard.webp" alt="Students walking together through a sunlit sandstone campus courtyard" width="1200" height="800" fetchpriority="high"/>
          <figcaption><span aria-hidden="true">✦</span> TalentNext Student Portal</figcaption>
        </figure>
      </section>
      <section className="landing-access" id="access" aria-labelledby="access-title">
        <div className="public-width">
          <h2 id="access-title">A workspace for every role.</h2>
          <div className="role-grid">{roles.map(role=><article className="role-card" key={role.title}>
            <span className={'role-symbol '+role.color} aria-hidden="true">{role.symbol}</span>
            <h3>{role.title}</h3>
            <p>{role.description}</p>
          </article>)}</div>
        </div>
      </section>
    </main>
    <footer className="public-width public-footer"><Brand/><span>Student Management System · TalentNext Capstone</span></footer>
  </div>;
}
