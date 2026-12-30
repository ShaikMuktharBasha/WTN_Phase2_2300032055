import {useState} from 'react';
import {Pencil,Trash2} from 'lucide-react';
import {Link,useParams} from 'react-router-dom';
import {api,errorMessage} from './api';
import {studentFields,useAuth} from './auth';
import {Confirm,DataTable,Editor,Field,Menu,Page,Panel,Remote,options,useApi,useToast} from './ui';

const col=(key,label)=>({key,label});
function Directory({title,description,url,fields,columns,makeInitial=row=>row,serialize=value=>value}){
  const records=useApi(url);
  const [editing,setEditing]=useState(null);
  const [removing,setRemoving]=useState(null);
  const [busy,setBusy]=useState(false);
  const [error,setError]=useState('');
  const toast=useToast();
  async function remove(){
    setBusy(true);setError('');
    try {await api.delete(url+'/'+removing.id);setRemoving(null);records.reload();toast('Record deleted.');}
    catch(failure){setError(errorMessage(failure));setRemoving(null);}
    finally {setBusy(false);}
  }
  return <Page title={title} description={description} actions={<button onClick={()=>setEditing({})}>Add record</button>}>
    {editing&&<Panel title={editing.id?'Edit record':'New record'}><Editor key={editing.id??'new'} fields={fields(editing)} initial={makeInitial(editing)}
      onCancel={()=>setEditing(null)} submit={async value=>{
        const body=serialize(value,editing);
        if(editing.id)await api.put(url+'/'+editing.id,body);else await api.post(url,body);
        setEditing(null);records.reload();toast('Record saved.');
      }}/></Panel>}
    {error&&<p className="state error" role="alert">{error}</p>}
    <Panel title={title}><Remote resource={records}>{rows=><DataTable rows={rows} columns={[...columns,{key:'actions',label:'Actions',render:row=>
      <Menu className="row-menu" label={'Actions for '+row.name}>
        <button type="button" onClick={()=>setEditing(row)}><Pencil size={15}/> Edit</button>
        <button type="button" className="danger-text" onClick={()=>setRemoving(row)}><Trash2 size={15}/> Delete</button>
      </Menu>}]}/>}</Remote></Panel>
    {removing&&<Confirm message={'Delete '+removing.name+'?'} onCancel={()=>setRemoving(null)} onConfirm={remove} busy={busy}/>}
  </Page>;
}

export function Departments(){
  return <Directory title="Departments" description="Organize the academic catalogue by department." url="/departments"
    columns={[col('code','Code'),col('name','Department')]}
    fields={()=>[{name:'code',label:'Department code',pattern:'[A-Za-z0-9\\-]{2,16}'},{name:'name',label:'Department name',maxLength:100}]}/>;
}

export function Courses(){
  const departments=useApi('/departments');
  const faculty=useApi('/faculty');
  return <Remote resource={departments}>{dept=><Remote resource={faculty}>{people=>
    <Directory title="Courses" description="Manage credits, capacity and faculty assignments." url="/courses"
      columns={[col('code','Code'),col('name','Course'),{key:'department',label:'Department',value:row=>row.department.name},
        col('semester','Semester'),col('credits','Credits'),col('capacity','Capacity'),
        {key:'facultyId',label:'Faculty',value:row=>people.find(person=>person.id===row.facultyId)?.name??'Unassigned'},
        {key:'available',label:'Enrollment',value:row=>row.available?'Open':'Closed'}]}
      makeInitial={row=>row.id?{code:row.code,name:row.name,departmentId:row.department.id,semester:row.semester,credits:row.credits,
        capacity:row.capacity,facultyId:row.facultyId,available:row.available}:{semester:1,credits:4,capacity:40,available:true}}
      serialize={value=>({...value,facultyId:value.facultyId||null})}
      fields={()=>[{name:'code',label:'Course code',pattern:'[A-Za-z0-9\\-]{2,20}'},{name:'name',label:'Course name',maxLength:100},
        {name:'departmentId',label:'Department',type:'number',options:options(dept)},{name:'facultyId',label:'Assigned faculty',type:'number',required:false,options:options(people)},
        {name:'semester',label:'Semester',type:'number',min:1,max:12},{name:'credits',label:'Credits',type:'number',min:1,max:30},
        {name:'capacity',label:'Capacity',type:'number',min:1,max:1000},{name:'available',label:'Available for enrollment',type:'checkbox'}]}/>
  }</Remote>}</Remote>;
}

export function Faculty(){
  const departments=useApi('/departments');
  return <Remote resource={departments}>{dept=><Directory title="Faculty" description="Manage instructor profiles and portal accounts." url="/faculty"
    columns={[col('name','Name'),col('email','Email'),col('designation','Designation'),
      {key:'departmentId',label:'Department',value:row=>dept.find(item=>item.id===row.departmentId)?.name}]}
    makeInitial={row=>row.id?{name:row.name,designation:row.designation,departmentId:row.departmentId}:{}}
    fields={row=>[{name:'name',label:'Full name',maxLength:100},{name:'designation',label:'Designation',maxLength:100},
      {name:'departmentId',label:'Department',type:'number',options:options(dept)},...(!row.id?[
        {name:'email',label:'Email',type:'email',maxLength:254},{name:'password',label:'Initial password',type:'password',minLength:10,maxLength:72}
      ]:[])]}/>}</Remote>;
}

export function Students(){
  const [page,setPage]=useState(0);
  const [query,setQuery]=useState('');
  const [department,setDepartment]=useState('');
  const [sort,setSort]=useState('studentName');
  const [editing,setEditing]=useState(null);
  const [removing,setRemoving]=useState(null);
  const [busy,setBusy]=useState(false);
  const [error,setError]=useState('');
  const toast=useToast();
  const departments=useApi('/departments');
  const params=new URLSearchParams({query,page:String(page),size:'12',sort});
  if(department)params.set('department',String(department));
  const students=useApi('/students?'+params);
  const editValue=editing?.id?{studentName:editing.studentName,rollNumber:editing.rollNumber,email:editing.email,gender:editing.gender,
    departmentId:editing.departmentId,semester:editing.semester,phone:editing.phone,address:editing.address?.line}:{semester:1};
  async function remove(){
    setBusy(true);setError('');
    try {await api.delete('/students/'+removing.id);setPage(0);students.reload();toast('Student removed.');}
    catch(failure){setError(errorMessage(failure));}
    finally {setBusy(false);setRemoving(null);}
  }
  return <Page title="Students" description="Search the directory and maintain student records." actions={<button onClick={()=>setEditing({})}>Add student</button>}>
    <Remote resource={departments}>{dept=><>
      {editing&&<Panel title={editing.id?'Edit student':'New student'}><Editor key={editing.id??'new'} initial={editValue}
        fields={studentFields(dept).map(field=>field.name==='email'&&editing.id?{...field,disabled:true}:field)}
        onCancel={()=>setEditing(null)} submit={async value=>{
          if(editing.id)await api.put('/students/'+editing.id,value);else await api.post('/students',value);
          setEditing(null);students.reload();toast('Student saved.');
        }}/></Panel>}
      {error&&<p role="alert" className="state error">{error}</p>}
      <Panel title="Student directory">
        <div className="filters">
          <Field field={{name:'query',label:'Search',type:'search',required:false}} value={query} onChange={value=>{setQuery(value);setPage(0);}}/>
          <Field field={{name:'department',label:'Department',type:'number',required:false,options:options(dept)}} value={department} onChange={value=>{setDepartment(value);setPage(0);}}/>
          <Field field={{name:'sort',label:'Sort by',options:[{value:'studentName',label:'Name'},{value:'rollNumber',label:'Roll number'},{value:'semester',label:'Semester'}]}}
            value={sort} onChange={value=>{if(value){setSort(value);setPage(0);}}}/>
        </div>
        <Remote resource={students}>{data=><><DataTable search={false} rows={data.content} columns={[
          {key:'studentName',label:'Name',render:row=><Link to={'/students/'+row.id}>{row.studentName}</Link>},col('rollNumber','Roll number'),
          {key:'departmentId',label:'Department',value:row=>dept.find(item=>item.id===row.departmentId)?.name},col('semester','Semester'),col('email','Email'),
          {key:'actions',label:'Actions',render:row=><Menu className="row-menu" label={'Actions for '+row.studentName}>
            <button type="button" onClick={()=>setEditing(row)}><Pencil size={15}/> Edit</button>
            <button type="button" className="danger-text" onClick={()=>setRemoving(row)}><Trash2 size={15}/> Delete</button>
          </Menu>} ]}/>
          <div className="pagination"><span>{data.page.totalElements} students · Page {page+1} of {Math.max(1,data.page.totalPages)}</span>
            <button className="secondary" disabled={page===0} onClick={()=>setPage(page-1)}>Previous</button>
            <button className="secondary" disabled={page+1>=data.page.totalPages} onClick={()=>setPage(page+1)}>Next</button></div></>}</Remote>
      </Panel></>}</Remote>
    {removing&&<Confirm message={'Delete '+removing.studentName+'?'} onCancel={()=>setRemoving(null)} onConfirm={remove} busy={busy}/>}
  </Page>;
}

export function Profile(){
  const {id}=useParams();
  const {user}=useAuth();
  const kind=user.role==='FACULTY'?'faculty':'students';
  const record=useApi('/'+kind+'/'+(id||'me'));
  const departments=useApi('/departments');
  const history=useApi(user.role==='STUDENT'?'/results/me':id&&user.role==='ADMIN'?'/results/students/'+id:null);
  const [edit,setEdit]=useState(false);
  const toast=useToast();
  return <Page title="Profile" description="Academic identity and contact information.">
    <Remote resource={record}>{person=><Panel title={person.studentName||person.name} actions={user.role==='STUDENT'&&!edit&&<button onClick={()=>setEdit(true)}>Edit profile</button>}>
      {edit?<Editor fields={studentFields([]).filter(field=>['studentName','gender','phone','address'].includes(field.name))}
        initial={{studentName:person.studentName,gender:person.gender,phone:person.phone,address:person.address?.line}}
        onCancel={()=>setEdit(false)} submit={async data=>{await api.put('/students/me',data);setEdit(false);record.reload();toast('Profile updated.');}}/>
      :<dl className="details"><dt>Email</dt><dd>{person.email}</dd><dt>Department</dt><dd>{departments.data?.find(item=>item.id===person.departmentId)?.name??person.departmentId}</dd>
        {kind==='faculty'?<><dt>Designation</dt><dd>{person.designation}</dd></>:<><dt>Roll number</dt><dd>{person.rollNumber}</dd>
          <dt>Semester</dt><dd>{person.semester}</dd><dt>Gender</dt><dd>{person.gender}</dd><dt>Phone</dt><dd>{person.phone||'—'}</dd>
          <dt>Address</dt><dd>{person.address?.line||'—'}</dd></>}</dl>}
    </Panel>}</Remote>
    {(user.role==='STUDENT'||(id&&user.role==='ADMIN'))&&<Panel title="Published academic history"><Remote resource={history}>{data=><DataTable search={false}
      rows={data.semesters.flatMap(semester=>semester.results)} columns={[col('semester','Semester'),col('courseCode','Course'),col('total','Marks'),col('percentage','Percentage'),col('grade','Grade')]}/>}</Remote></Panel>}
  </Page>;
}
