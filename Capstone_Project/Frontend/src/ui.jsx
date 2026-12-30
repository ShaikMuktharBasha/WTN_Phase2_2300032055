import {createContext,useContext,useEffect,useId,useMemo,useRef,useState} from 'react';
import {AlertCircle,BarChart3,ArrowDown,ArrowRight,ArrowUp,ArrowUpDown,CheckCircle2,ChevronLeft,ChevronRight,
  Inbox,MoreHorizontal,Search,X} from 'lucide-react';
import {Link} from 'react-router-dom';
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
    {notice && <div className="toast">{notice}<button className="icon-button" aria-label="Dismiss notification" onClick={()=>setNotice('')}><X size={17}/></button></div>}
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

export function State({message,action,error=false}){
  const Icon=error?AlertCircle:Inbox;
  return <div className={error?'state error':'state empty-state'} role={error?'alert':undefined}>
    <Icon size={20} aria-hidden="true"/><span>{message}</span>{action}
  </div>;
}

export function Remote({resource,children}){
  if(resource.loading)return <div className="skeleton" role="status"><span className="sr-only">Loading…</span>
    <i/><i/><i/></div>;
  if(resource.error)return <State message={resource.error} error
    action={<button className="secondary" onClick={resource.reload}>Try again</button>}/>;
  return resource.data==null?null:children(resource.data);
}

export function Page({title,description,actions,children,overview=false}){
  return <><div className={overview?'page-title dashboard-banner':'page-title'}><div><h1>{title}</h1>{description&&<p>{description}</p>}</div>{actions&&<div className="actions">{actions}</div>}</div>{children}</>;
}

export function Panel({title,children,actions}){
  return <section className="panel">{(title||actions)&&<div className="panel-title"><h2>{title}</h2>{actions}</div>}{children}</section>;
}

export function Metric({label,value,detail,icon:Icon=BarChart3}){
  return <article className="panel metric"><div className="metric-label"><p>{label}</p>
    <span className="feature-icon"><Icon size={18} aria-hidden="true"/></span></div>
    <strong>{value}</strong>{detail&&<small>{detail}</small>}</article>;
}

export function QuickLinks({items}){
  return <div className="quick-links">{items.map(([label,to,Icon])=>
    <Link to={to} key={to}><Icon size={17} aria-hidden="true"/><span>{label}</span><ArrowRight size={15} aria-hidden="true"/></Link>)}</div>;
}

export function Pill({children,tone='neutral'}){
  return <span className={'pill '+tone}><span aria-hidden="true"/>{children}</span>;
}

export function Menu({label,trigger,className='',children}){
  const ref=useRef(null);
  const [open,setOpen]=useState(false);
  useEffect(()=>{
    if(!open)return;
    const menu=ref.current;
    function closeOutside(event){
      if(!menu.contains(event.target))menu.open=false;
    }
    function closeOnEscape(event){
      if(event.key==='Escape'){
        menu.open=false;
        menu.querySelector('summary').focus();
      }
    }
    document.addEventListener('pointerdown',closeOutside);
    document.addEventListener('keydown',closeOnEscape);
    return ()=>{
      document.removeEventListener('pointerdown',closeOutside);
      document.removeEventListener('keydown',closeOnEscape);
    };
  },[open]);

  return <details ref={ref} className={'disclosure '+className} onToggle={event=>setOpen(event.currentTarget.open)}>
    <summary aria-label={label} title={label}>{trigger??<MoreHorizontal size={19} aria-hidden="true"/>}</summary>
    <div className="menu-items" onClick={event=>{
      if(event.target.closest('button,a'))ref.current.open=false;
    }}>{children}</div>
  </details>;
}

export function Confirm({message,onCancel,onConfirm,busy,destructive=true}){
  const ref=useRef(null);
  const title=useId();
  useEffect(()=>{ref.current.showModal();},[]);
  const Icon=destructive?AlertCircle:CheckCircle2;
  return <dialog ref={ref} aria-labelledby={title} onCancel={event=>{event.preventDefault();if(!busy)onCancel();}}>
    <div className={destructive?'feature-icon danger-icon':'feature-icon'}><Icon size={22} aria-hidden="true"/></div>
    <h2 id={title}>Confirm action</h2><p>{message}</p>
    <div className="actions"><button type="button" className="secondary" onClick={onCancel} disabled={busy}>Cancel</button>
      <button type="button" className={destructive?'danger':undefined} onClick={onConfirm} disabled={busy}>{busy?'Working…':'Confirm'}</button></div>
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
  const [page,setPage]=useState(0);
  const visible=useMemo(()=>{
    const needle=query.trim().toLowerCase();
    const column=columns.find(col=>col.key===sort.key);
    const get=(col,row)=>col.value?col.value(row):row[col.key];
    const filtered=rows.filter(row=>!needle || columns.some(col=>col.key!=='actions'&&String(get(col,row)??'').toLowerCase().includes(needle)));
    if(!column)return filtered;
    return filtered.sort((a,b)=>String(get(column,a)??'').localeCompare(String(get(column,b)??''),undefined,{numeric:true})*sort.direction);
  },[rows,columns,query,sort]);
  const pageSize=12;
  const pages=search?Math.max(1,Math.ceil(visible.length/pageSize)):1;
  const currentPage=Math.min(page,pages-1);
  const displayed=search?visible.slice(currentPage*pageSize,(currentPage+1)*pageSize):visible;
  return <>
    {search&&<label className="field table-search"><span className="sr-only">Search table</span>
      <span className="search-input"><Search size={17} aria-hidden="true"/><input type="search" placeholder="Search records"
        value={query} onChange={event=>{setQuery(event.target.value);setPage(0);}}/></span></label>}
    {displayed.length===0?<State message={query.trim()?'No records match your search.':empty}/>:<>
      <div className="table-wrap"><table><thead><tr>
        {columns.map(col=>{
          const selected=sort.key===col.key;
          const SortIcon=selected?(sort.direction===1?ArrowUp:ArrowDown):ArrowUpDown;
          return <th key={col.key} scope="col" aria-sort={selected?(sort.direction===1?'ascending':'descending'):undefined}>
            {col.key==='actions'?col.label:<button type="button" className="table-sort" onClick={()=>{
              setSort(current=>({key:col.key,direction:current.key===col.key?-current.direction:1}));
              setPage(0);
            }}>{col.label}<SortIcon size={13} aria-hidden="true"/></button>}
          </th>;
        })}
      </tr></thead><tbody>{displayed.map((row,index)=><tr key={row.id??row.studentId??index}>
        {columns.map(col=><td key={col.key}>{col.render?col.render(row):(col.value?col.value(row):row[col.key])??'—'}</td>)}
      </tr>)}</tbody></table></div>
      {pages>1&&<nav className="pagination" aria-label="Table pagination">
        <span>{currentPage*pageSize+1}–{Math.min((currentPage+1)*pageSize,visible.length)} of {visible.length}</span>
        <button className="icon-button" aria-label="Previous page" disabled={currentPage===0} onClick={()=>setPage(currentPage-1)}><ChevronLeft size={18}/></button>
        <button className="icon-button" aria-label="Next page" disabled={currentPage+1>=pages} onClick={()=>setPage(currentPage+1)}><ChevronRight size={18}/></button>
      </nav>}
    </>}
  </>;
}

export function Bars({items,maximum=100,suffix='%',empty='No data available.'}){
  if(!items.length)return <State message={empty}/>;
  return <div className="chart">
    <ul className="bars">{items.map(item=>{
      const width=Math.max(0,Math.min(100,100*item.value/maximum));
      return <li key={item.label} title={item.label+': '+item.value+suffix}>
        <span className="bar-label">{item.label}</span>
        <div className="bar-track" aria-hidden="true"><i style={{width:width+'%'}}/></div>
        <strong>{item.value}{suffix}</strong>
      </li>;
    })}</ul>
    <div className="chart-scale" aria-hidden="true"><span/><div><span>0{suffix}</span><span>{maximum}{suffix}</span></div><span/></div>
  </div>;
}
