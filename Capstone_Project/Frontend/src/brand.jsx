import {Command} from 'lucide-react';
import {Link} from 'react-router-dom';

export function Brand({to='/',onClick}){
  return <Link to={to} className="brand" aria-label="TalentNext Student Portal" onClick={onClick}>
    <span className="brand-symbol"><Command size={19} aria-hidden="true"/></span>
    <span className="brand-copy">TalentNext<small>Student Portal</small></span>
  </Link>;
}
