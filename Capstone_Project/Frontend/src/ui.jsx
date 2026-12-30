import {createContext,useContext,useEffect,useId,useMemo,useRef,useState} from 'react';
import {api,errorMessage} from './api';

const ToastContext=createContext(()=>{});
export function ToastProvider({children}){
  const [notice,setNotice]=useState('');
  useEffect(()=>{
    if(!notice)return;
    const timer=setTimeout(()=>setNotice(''),3200);
    return ()=>clearTimeout(timer);
  },[notice]);
  return <ToastContext.Provider value={setNotice}>{children}<div className="toast-area" role="status" aria-live="polite">
    {notice && <div className="toast">{notice}<button className="quiet" aria-label="Dismiss notification" onClick={()=>setNotice('')}>×</button></div>}
  </div></ToastContext.Provider>;
}
export const useToast=()=>useContext(ToastContext);

export function useApi(url){
  const [state,setState]=useState({loading:Boolean(url),data:null,error:''});
  const [revision,setRevision]=useState(0);
  useEffect(()=>{
    if(!url){setState({loading:false,data:null,error:''});return;}
    const controller=new AbortController();
    setState({loading:true,data:null,error:''});
    api.get(url,{signal:controller.signal}).then(({data})=>{
      if(!controller.signal.aborted)setState({loading:false,data,error:''});
    }).catch(error=>{
      if(!controller.signal.aborted)setState({loading:false,data:null,error:errorMessage(error)});
    });
    return ()=>controller.abort();
  },[url,revision]);
  return {...state,reload:()=>setRevision(number=>number+1)};
}

export function Remote({resource,children}){
  if(resource.loading)return <div role="status" className="state">Loading…</div>;
  if(resource.error)return <div role="alert" className="state error">{resource.error} <button className="quiet" onClick={resource.reload}>Try again</button></div>;
  return resource.data==null?null:children(resource.data);
}

export function Page({title,description,actions,children,overview=false}){
  return <><div className={overview?'page-title dashboard-banner':'page-title'}><div><h1>{title}</h1>{description&&<p>{description}</p>}</div>{actions&&<div className="actions">{actions}</div>}</div>{children}</>;
}

export function Panel({title,children,actions}){
  return <section className="panel">{(title||actions)&&<div className="panel-title"><h2>{title}</h2>{actions}</div>}{children}</section>;
}

export function Metric({label,value,detail}){
  return <article className="panel metric"><p>{label}</p><strong>{value}</strong>{detail&&<small>{detail}</small>}</article>;
}

export function Pill({children,tone='neutral'}){
  return <span className={'pill '+tone}>{children}</span>;
}

export function Confirm({message,onCancel,onConfirm,busy}){
  const ref=useRef(null);
  useEffect(()=>{ref.current.showModal();},[]);
  return <dialog ref={ref} onCancel={event=>{event.preventDefault();if(!busy)onCancel();}}>
    <h2>Confirm action</h2><p>{message}</p>
    <div className="actions mt-5"><button type="button" className="secondary" onClick={onCancel} disabled={busy}>Cancel</button>
      <button type="button" className="danger" onClick={onConfirm} disabled={busy}>Confirm</button></div>
  </dialog>;
}

export function Field({field,value,onChange}){
  const id=useId();
  const {name,label,type='text',options,required=true,min,max,minLength,maxLength,pattern,disabled,help,autoComplete}=field;
  const attrs={id,name,required,disabled,'aria-labelledby':id+'-label','aria-describedby':help?id+'-help':undefined};
  return <label className={'field '+(type==='textarea'?'full':'')} htmlFor={id}><span id={id+'-label'}>{label}</span>
    {type==='checkbox' ? <input {...attrs} required={false} type="checkbox" checked={Boolean(value)} onChange={event=>onChange(event.target.checked)}/>
    : options ? <select {...attrs} value={value??''} onChange={event=>onChange(field.type==='number' && event.target.value!==''?Number(event.target.value):event.target.value)}>
      <option value="">{required?'Select an option':'None'}</option>
      {options.map(option=><option key={option.value} value={option.value}>{option.label}</option>)}
    </select>
    : type==='textarea' ? <textarea {...attrs} maxLength={maxLength} value={value??''} onChange={event=>onChange(event.target.value)}/>
    : <input {...attrs} type={type} min={min} max={max} minLength={minLength} maxLength={maxLength} pattern={pattern} autoComplete={autoComplete}
      value={value??''} onChange={event=>onChange(type==='number'&&event.target.value!==''?Number(event.target.value):event.target.value)}/>}
    {help&&<small id={id+'-help'}>{help}</small>}
  </label>;
}

export function Editor({fields,initial={},submit,label='Save',onCancel}){
  const [value,setValue]=useState(initial);
  const [busy,setBusy]=useState(false);
  const [error,setError]=useState('');
  async function onSubmit(event){
    event.preventDefault();setBusy(true);setError('');
    try {await submit(value);}
    catch(failure){setError(errorMessage(failure));}
    finally {setBusy(false);}
  }
  return <form onSubmit={onSubmit}>
    <fieldset className="form-grid" disabled={busy}>{fields.map(field=><Field key={field.name} field={field} value={value[field.name]}
      onChange={next=>setValue(current=>({...current,[field.name]:next}))}/>)}</fieldset>
    {error&&<p role="alert" className="state error">{error}</p>}
    <div className="actions mt-4"><button type="submit" disabled={busy}>{busy?'Saving…':label}</button>
      {onCancel&&<button type="button" className="secondary" onClick={onCancel} disabled={busy}>Cancel</button>}</div>
  </form>;
}

export const options=(records,label='name')=>(records??[]).map(record=>({value:record.id,label:record[label]}));

export function DataTable({rows,columns,search=true,empty='No records found.'}){
  const [query,setQuery]=useState('');
  const [sort,setSort]=useState({key:'',direction:1});
  const visible=useMemo(()=>{
    const needle=query.trim().toLowerCase();
    const column=columns.find(col=>col.key===sort.key);
    const get=(col,row)=>col.value?col.value(row):row[col.key];
    const filtered=rows.filter(row=>!needle || columns.some(col=>col.key!=='actions'&&String(get(col,row)??'').toLowerCase().includes(needle)));
    if(!column)return filtered;
    return filtered.sort((a,b)=>String(get(column,a)??'').localeCompare(String(get(column,b)??''),undefined,{numeric:true})*sort.direction);
  },[rows,columns,query,sort]);
  return <>{search&&<label className="field table-search"><span>Search table</span><input type="search" value={query} onChange={event=>setQuery(event.target.value)}/></label>}
    {visible.length===0?<div className="state">{empty}</div>:<div className="table-wrap"><table><thead><tr>
      {columns.map(col=><th key={col.key} scope="col" aria-sort={sort.key===col.key?(sort.direction===1?'ascending':'descending'):undefined}>
        {col.key==='actions'?col.label:<button className="table-sort" onClick={()=>setSort(current=>({key:col.key,direction:current.key===col.key?-current.direction:1}))}>{col.label}{sort.key===col.key?(sort.direction===1?' ↑':' ↓'):''}</button>}
      </th>)}</tr></thead><tbody>{visible.map((row,index)=><tr key={row.id??row.studentId??index}>
        {columns.map(col=><td key={col.key}>{col.render?col.render(row):(col.value?col.value(row):row[col.key])??'—'}</td>)}
      </tr>)}</tbody></table></div>}</>;
}

export function Bars({items,maximum=100,suffix='%'}) {
  if(!items.length)return <p className="state">No data available.</p>;
  return <ul className="bars">{items.map(item=><li key={item.label}><span>{item.label}</span><div className="bar-track" aria-hidden="true">
    <i style={{width:Math.max(0,Math.min(100,100*item.value/maximum))+'%'}}/></div><strong>{item.value}{suffix}</strong></li>)}</ul>;
}
