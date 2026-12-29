import React,{useState,useRef,useEffect,Component} from 'react';
import {Header} from './students';
class ClassLifecycle extends Component {
  componentDidMount(){ console.info('Class mounted'); }
  componentDidUpdate(prev){ console.info('Class updated',prev.value,this.props.value); }
  componentWillUnmount(){ console.info('Class unmounted'); }
  render(){ return <p>Class value: {this.props.value}</p>; }
}
function FunctionLifecycle({value}){
  useEffect(() => {console.info('Function mounted'); return () => console.info('Function unmounted');},[]);
  useEffect(() => console.info('Function value changed',value),[value]);
  return <p>Function value: {value}</p>;
}
export default function App(){
  const input=useRef(null);
  const message=useRef(null);
  const [value,setValue]=useState('');
  const [visible,setVisible]=useState(true);
  return <><Header/><form onSubmit={event => {event.preventDefault();message.current.textContent='Submitted: '+input.current.value;}}>
    <label>Student name<input ref={input} onChange={event => setValue(event.target.value)}/></label>
    <button type="button" onClick={() => input.current.focus()}>Focus name</button> <button>Submit</button>
    <p ref={message} role="status"/></form><button onClick={() => setVisible(!visible)}>{visible?'Unmount':'Mount'} examples</button>
    {visible && <><ClassLifecycle value={value}/><FunctionLifecycle value={value}/></>}</>;
}
