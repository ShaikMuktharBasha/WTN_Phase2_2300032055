import {Link} from 'react-router-dom';

export function Brand({to='/',onClick}){
  return <Link to={to} className="brand" onClick={onClick}>
    <span className="brand-symbol" aria-hidden="true"><i/><i/><i/></span>
    <span className="brand-copy">TalentNext<small>Student portal</small></span>
  </Link>;
}
