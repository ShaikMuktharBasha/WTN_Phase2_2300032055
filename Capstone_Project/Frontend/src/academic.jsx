import {useState} from 'react';
import {Link} from 'react-router-dom';
import {ArrowUpRight,Bell,BookOpen,Building2,CalendarCheck,ClipboardList,FileCheck,GraduationCap,
  MailPlus,Pencil,Send,Users} from 'lucide-react';
import {api,downloadReport,errorMessage} from './api';
import {useAuth} from './auth';
import {Bars,Confirm,DataTable,Editor,Field,Menu,Metric,Page,Panel,Pill,QuickLinks,Remote,State,options,useApi,useToast} from './ui';

const col=(key,label)=>({key,label});
const courseLabel=course=>course.code+' · '+course.name;
const statusOptions=['PRESENT','ABSENT','LATE'].map(value=>({value,label:value[0]+value.slice(1).toLowerCase()}));

export function useStaffCourses(){
  const {user}=useAuth();
  const profile=useApi(user.role==='FACULTY'?'/faculty/me':null);
  const courses=useApi(user.role==='ADMIN'?'/courses':profile.data?'/faculty/'+profile.data.id+'/courses':null);
  return profile.loading||profile.error?profile:courses;
}

export function Enrollment(){
  const eligible=useApi('/courses/eligible');
  const personal=useApi('/enrollments/me');
  const [pending,setPending]=useState(null);
  const [busy,setBusy]=useState(false);
  const [error,setError]=useState('');
  const toast=useToast();
  async function apply(){
    setBusy(true);setError('');
    try {
      if(pending.drop)await api.delete('/enrollments/'+pending.course.id);
      else await api.post('/enrollments/'+pending.course.id);
      personal.reload();eligible.reload();toast(pending.drop?'Enrollment dropped.':'Enrollment confirmed.');
    }catch(failure){setError(errorMessage(failure));}
    finally {setBusy(false);setPending(null);}
  }
  const enrolled=(personal.data??[]).filter(item=>item.active);
  const ids=new Set(enrolled.map(item=>item.course.id));
  return <Page title="Course enrollment" description="Review eligible courses and manage your schedule.">
    {error&&<p className="state error" role="alert">{error}</p>}
    <Panel title="My courses" actions={<Pill tone="good">{enrolled.reduce((sum,row)=>sum+row.course.credits,0)} credits</Pill>}>
      <Remote resource={personal}>{()=><DataTable rows={enrolled} columns={[
        {key:'code',label:'Code',value:row=>row.course.code},{key:'course',label:'Course',value:row=>row.course.name},
        {key:'credits',label:'Credits',value:row=>row.course.credits},
        {key:'actions',label:'Actions',render:row=><button className="quiet danger-text" onClick={()=>setPending({drop:true,course:row.course})}>Drop</button>} ]}/>}</Remote>
    </Panel>
    <Panel title="Available courses"><Remote resource={eligible}>{rows=><DataTable rows={rows.filter(row=>!ids.has(row.id))} columns={[
      col('code','Code'),col('name','Course'),col('credits','Credits'),col('semester','Semester'),
      {key:'actions',label:'Actions',render:course=><button onClick={()=>setPending({drop:false,course})}>Enroll</button>} ]}/>}</Remote></Panel>
    {pending&&<Confirm destructive={pending.drop} message={(pending.drop?'Drop ':'Enroll in ')+pending.course.name+'?'} onCancel={()=>setPending(null)} onConfirm={apply} busy={busy}/>}
  </Page>;
}

export function Roster(){
  const courses=useStaffCourses();
  const [course,setCourse]=useState('');
  const students=useApi(course?'/courses/'+course+'/students':null);
  return <Page title="Assigned courses" description="Select a course to review its enrolled students.">
    <Remote resource={courses}>{rows=><Panel title="Course roster"><Field field={{name:'course',label:'Course',type:'number',
      options:rows.map(row=>({value:row.id,label:courseLabel(row)}))}} value={course} onChange={setCourse}/>
      {!course&&<p className="state">{rows.length?'Select a course to open its roster.':'No courses assigned.'}</p>}
      <Remote resource={students}>{records=><DataTable rows={records} columns={[col('id','Student ID'),col('name','Name'),col('email','Email'),col('semester','Semester')]}/>}</Remote>
    </Panel>}</Remote>
  </Page>;
}

export function Attendance(){
  const {user}=useAuth();
  return user.role==='STUDENT'?<MyAttendance/>:<StaffAcademic kind="attendance"/>;
}

function MyAttendance(){
  const report=useApi('/attendance/me');
  return <Page title="Attendance" description="Review recorded sessions and attendance by subject.">
    <Remote resource={report}>{data=><>
      <div className="metrics"><Metric label="Overall attendance" value={data.overall.percentage+'%'} detail={data.overall.low?'Below attendance threshold':undefined}/>
        <Metric label="Attended sessions" value={data.overall.attended} detail={data.overall.sessions+' recorded in total'}/>
        <Metric label="Attendance threshold" value={data.threshold+'%'}/></div>
      <Panel title="Attendance by course"><Bars items={data.courses.map(row=>({label:row.courseCode,value:row.summary.percentage}))}/></Panel>
      <Panel title="Attendance history"><DataTable rows={data.history} columns={[col('courseCode','Course'),col('sessionDate','Date'),
        {key:'status',label:'Status',render:row=><Pill tone={row.status==='ABSENT'?'bad':row.status==='LATE'?'warn':'good'}>{row.status}</Pill>} ]}/></Panel>
    </>}</Remote>
  </Page>;
}

export function StaffAcademic({kind='marks'}){
  const attendance=kind==='attendance';
  const courses=useStaffCourses();
  const [course,setCourse]=useState('');
  const [date,setDate]=useState('');
  const [editing,setEditing]=useState(null);
  const [publishing,setPublishing]=useState(null);
  const [busy,setBusy]=useState(false);
  const [error,setError]=useState('');
  const toast=useToast();
  const roster=useApi(course?'/courses/'+course+'/students':null);
  const entries=useApi(course?('/'+kind+'/courses/'+course+(attendance&&date?'?date='+date:'')):null);
  const getName=row=>roster.data?.find(item=>item.id===row.studentId)?.name??'Student '+row.studentId;
  const attendanceFields=[{name:'status',label:'Attendance status',options:statusOptions}];
  const marksFields=[{name:'internalMarks',label:'Internal marks',type:'number',min:0},{name:'externalMarks',label:'External marks',type:'number',min:0}];
  const creation=[{name:'studentId',label:'Student',type:'number',options:options(roster.data)},...(attendance?[{name:'sessionDate',label:'Session date',type:'date'}]:[])];
  async function publish(){
    setBusy(true);setError('');
    try {await api.post('/results/'+publishing.id+'/publish');entries.reload();toast('Result published.');}
    catch(failure){setError(errorMessage(failure));}
    finally {setBusy(false);setPublishing(null);}
  }
  const columns=[{key:'studentId',label:'Student',value:getName},...(attendance?[col('sessionDate','Session date'),
    {key:'status',label:'Status',render:row=><Pill tone={row.status==='ABSENT'?'bad':row.status==='LATE'?'warn':'good'}>{row.status}</Pill>}]:
    [col('internalMarks','Internal'),col('externalMarks','External'),col('total','Total'),col('grade','Grade'),
      {key:'published',label:'Status',value:row=>row.published?'Published':'Draft',render:row=><Pill tone={row.published?'good':'warn'}>{row.published?'Published':'Draft'}</Pill>}]),
    {key:'actions',label:'Actions',render:row=>!row.published&&<Menu className="row-menu" label={'Actions for '+getName(row)}>
      <button type="button" onClick={()=>setEditing(row)}><Pencil size={15}/> Edit</button>
      {!attendance&&<button type="button" onClick={()=>setPublishing(row)}><Send size={15}/> Publish</button>}</Menu>}];
  return <Page title={attendance?'Attendance management':'Marks management'}
    description={attendance?'Record and correct date-wise attendance.':'Enter internal and external marks and publish completed results.'}>
    <Panel title="Course selection"><Remote resource={courses}>{rows=><div className="filters">
      <Field field={{name:'course',label:'Course',type:'number',options:rows.map(row=>({value:row.id,label:courseLabel(row)}))}} value={course}
        onChange={value=>{setCourse(value);setEditing(null);setDate('');setError('');}}/>
      {attendance&&course&&<Field field={{name:'date',label:'Session date filter',type:'date',required:false}} value={date} onChange={setDate}/>}
      {course&&<button onClick={()=>setEditing({})}>Add {attendance?'attendance':'marks'}</button>}
    </div>}</Remote></Panel>
    {editing&&<Panel title={editing.id?'Edit entry':'New entry'}><Remote resource={roster}>{()=><Editor key={editing.id??'new'}
      fields={[...(!editing.id?creation:[]),...(attendance?attendanceFields:marksFields)]}
      initial={editing.id?(attendance?{status:editing.status}:{internalMarks:editing.internalMarks,externalMarks:editing.externalMarks})
        :attendance?{sessionDate:date||new Date().toLocaleDateString('sv-SE'),status:'PRESENT'}:{}}
      onCancel={()=>setEditing(null)} submit={async data=>{
        if(editing.id)await api.put('/'+kind+'/'+editing.id,data);else await api.post('/'+kind,{...data,courseId:course});
        setEditing(null);entries.reload();toast('Entry saved.');
      }}/>}</Remote></Panel>}
    {error&&<p role="alert" className="state error">{error}</p>}
    {course?<Panel title={attendance?'Session records':'Course marks'}><Remote resource={entries}>{rows=><DataTable rows={rows} columns={columns}/>}</Remote></Panel>
      :<p className="state">Choose a course to view records.</p>}
    {publishing&&<Confirm destructive={false} message={'Publish the result for '+getName(publishing)+'?'} onCancel={()=>setPublishing(null)} onConfirm={publish} busy={busy}/>}
  </Page>;
}

export function Transcript({report=false}){
  const data=useApi(report?'/reports/me':'/results/me');
  const [failure,setFailure]=useState('');
  const [downloading,setDownloading]=useState(false);
  async function download(){
    setDownloading(true);setFailure('');
    try {await downloadReport();}catch(error){setFailure(errorMessage(error));}
    finally {setDownloading(false);}
  }
  return <Page title={report?'Academic reports':'Semester results'} description="Published grades and credit-weighted academic performance."
    actions={<><button className="secondary" onClick={()=>window.print()}>Print result sheet</button><button onClick={download} disabled={downloading}>{downloading?'Downloading…':'Download CSV'}</button></>}>
    {failure&&<p className="state error" role="alert">{failure}</p>}
    <Remote resource={data}>{transcript=><>
      <div className="metrics"><Metric label="Student" value={transcript.studentName}/><Metric label="Cumulative GPA" value={transcript.cgpa.toFixed(2)}/>
        <Metric label="Semesters published" value={transcript.semesters.length}/></div>
      {report&&<Panel title="Semester GPA"><Bars suffix="" maximum={10} items={transcript.semesters.map(row=>({label:'Semester '+row.semester,value:row.sgpa}))}/></Panel>}
      {transcript.semesters.map(semester=><Panel key={semester.semester} title={'Semester '+semester.semester}
        actions={<Pill tone="good">SGPA {semester.sgpa.toFixed(2)}</Pill>}>
        <DataTable search={false} rows={semester.results} columns={[col('courseCode','Code'),col('courseName','Subject'),col('credits','Credits'),
          col('internalMarks','Internal'),col('externalMarks','External'),col('total','Total'),col('grade','Grade'),
          {key:'passed',label:'Result',value:row=>row.passed?'Pass':'Fail',render:row=><Pill tone={row.passed?'good':'bad'}>{row.passed?'Pass':'Fail'}</Pill>} ]}/>
      </Panel>)}
      {!transcript.semesters.length&&<p className="state">No results have been published yet.</p>}
    </>}</Remote>
  </Page>;
}

export function Reports(){
  const {user}=useAuth();
  if(user.role==='STUDENT')return <Transcript report/>;
  return user.role==='ADMIN'?<InstitutionalReports/>:<FacultyReports/>;
}

function InstitutionalReports(){
  const analytics=useApi('/reports/departments');
  const departments=useApi('/departments');
  const enrollments=useApi('/enrollments');
  const [student,setStudent]=useState('');
  const [selected,setSelected]=useState('');
  const attendance=useApi(selected?'/attendance/students/'+selected:null);
  const name=row=>departments.data?.find(department=>department.id===row.departmentId)?.name??'Department '+row.departmentId;
  return <Page title="Institutional reports" description="View department outcomes, enrollment and student attendance.">
    <Panel title="Department outcomes"><Remote resource={analytics}>{rows=><>
      <Bars items={rows.map(row=>({label:name(row),value:row.averagePercentage}))}/>
      <DataTable rows={rows} columns={[{key:'departmentId',label:'Department',value:name},col('results','Published results'),
        col('passed','Passed'),col('failed','Failed'),col('averagePercentage','Average %')]}/></>}</Remote></Panel>
    <Panel title="Enrollment history"><Remote resource={enrollments}>{rows=><DataTable rows={rows} columns={[
      col('studentId','Student ID'),{key:'course',label:'Course',value:row=>row.course.code},
      {key:'active',label:'Status',value:row=>row.active?'Active':'Dropped'}]}/>}</Remote></Panel>
    <Panel title="Student attendance report"><form className="filters" onSubmit={event=>{event.preventDefault();setSelected(student);}}>
      <Field field={{name:'student',label:'Student ID',type:'number',min:1}} value={student} onChange={setStudent}/><button>View attendance</button></form>
      <Remote resource={attendance}>{report=><><p>Overall attendance {report.overall.percentage}% across {report.overall.sessions} sessions.</p>
        <Bars items={report.courses.map(row=>({label:row.courseCode,value:row.summary.percentage}))}/></>}</Remote>
    </Panel></Page>;
}

function FacultyReports(){
  const courses=useStaffCourses();
  const [course,setCourse]=useState('');
  const results=useApi(course?'/reports/courses/'+course:null);
  const attendance=useApi(course?'/attendance/courses/'+course:null);
  return <Page title="Assigned-course reports" description="Track assessment outcomes and session attendance.">
    <Panel title="Select course"><Remote resource={courses}>{rows=><Field field={{name:'course',label:'Course',type:'number',
      options:rows.map(row=>({value:row.id,label:courseLabel(row)}))}} value={course} onChange={setCourse}/>}</Remote></Panel>
    {course&&<><Panel title="Published results"><Remote resource={results}>{rows=>{
      const published=rows.filter(row=>row.published);
      const passed=published.filter(row=>row.passed).length;
      return <div className="metrics"><Metric label="Published" value={published.length}/><Metric label="Passed" value={passed}/>
        <Metric label="Failed" value={published.length-passed}/></div>;
    }}</Remote></Panel>
    <Panel title="Attendance by status"><Remote resource={attendance}>{rows=><Bars suffix="" maximum={rows.length||1}
      items={statusOptions.map(status=>({label:status.label,value:rows.filter(row=>row.status===status.value).length}))}/>}</Remote></Panel></>}
  </Page>;
}

export function Notifications(){
  const resource=useApi('/notifications');
  const toast=useToast();
  const [error,setError]=useState('');
  async function read(id){
    setError('');
    try {await api.put('/notifications/'+id+'/read');resource.reload();toast('Notification marked as read.');}
    catch(failure){setError(errorMessage(failure));}
  }
  return <Page title="Notifications" description="Updates about enrollment, attendance and results.">
    {error&&<p role="alert" className="state error">{error}</p>}
    <Panel title="Inbox"><Remote resource={resource}>{rows=>rows.length?<ul className="inbox">{rows.map(row=><li key={row.id}>
      <div className="inbox-message"><span className="feature-icon"><Bell size={16} aria-hidden="true"/></span><div><strong>{row.message}</strong><small>{new Date(row.createdAt).toLocaleString()}</small></div></div>
      {row.seen?<Pill>Read</Pill>:<button className="secondary" onClick={()=>read(row.id)}>Mark as read</button>}
    </li>)}</ul>:<State message="You have no notifications."/>}</Remote></Panel>
  </Page>;
}

export function Dashboard(){
  const {user}=useAuth();
  if(user.role==='ADMIN')return <AdminDashboard/>;
  if(user.role==='FACULTY')return <FacultyDashboard/>;
  return <StudentDashboard/>;
}
function AdminDashboard(){
  const students=useApi('/students?size=1');
  const courses=useApi('/courses');
  const faculty=useApi('/faculty');
  const analytics=useApi('/reports/departments');
  const departments=useApi('/departments');
  const label=id=>departments.data?.find(item=>item.id===id)?.name??'Department '+id;
  return <Page overview title="Admin dashboard" description="Academic operations across your institution."
    actions={<Link className="button" to="/students">Student directory <ArrowUpRight size={16}/></Link>}>
    <div className="metrics">
      <Remote resource={students}>{data=><Metric label="Students" value={data.page.totalElements} icon={GraduationCap}/>}</Remote>
      <Remote resource={courses}>{data=><Metric label="Courses" value={data.length} icon={BookOpen}/>}</Remote>
      <Remote resource={faculty}>{data=><Metric label="Faculty" value={data.length} icon={Users}/>}</Remote>
      <Remote resource={departments}>{data=><Metric label="Departments" value={data.length} icon={Building2}/>}</Remote>
    </div>
    <div className="dashboard-grid">
      <Panel title="Department performance" actions={<span className="chart-legend">Average published score</span>}>
        <Remote resource={analytics}>{rows=><Bars items={rows.map(row=>({label:label(row.departmentId),value:row.averagePercentage}))}
          empty="Department performance appears after grades are published."/>}</Remote>
      </Panel>
      <Panel title="Management shortcuts"><QuickLinks items={[
        ['Manage departments','/departments',Building2],['Manage courses','/courses',BookOpen],
        ['Invite staff','/staff-invitations',MailPlus],['Institutional reports','/reports',FileCheck],
      ]}/></Panel>
    </div>
  </Page>;
}

function FacultyDashboard(){
  const profile=useApi('/faculty/me');
  const courses=useApi(profile.data?'/faculty/'+profile.data.id+'/courses':null);
  return <Page overview title="Faculty dashboard" description={profile.data?'Welcome, '+profile.data.name+'.':'Manage your courses and academic records.'}
    actions={<Link className="button" to="/assigned-courses">View rosters <ArrowUpRight size={16}/></Link>}>
    {profile.error&&<Remote resource={profile}>{()=>null}</Remote>}
    <Remote resource={courses}>{rows=><FacultyCourseOverview courses={rows}/>}</Remote>
    <div className="dashboard-grid">
      <Panel title="Assigned courses"><Remote resource={courses}>{rows=><DataTable search={false} rows={rows}
        empty="No courses are assigned yet." columns={[col('code','Code'),col('name','Course'),col('semester','Semester'),col('credits','Credits')]}/>}</Remote></Panel>
      <Panel title="Quick actions"><QuickLinks items={[
        ['Record attendance','/attendance',CalendarCheck],['Manage marks','/marks',ClipboardList],['Course reports','/reports',FileCheck],
      ]}/></Panel>
    </div>
  </Page>;
}

function FacultyCourseOverview({courses}){
  const [selected,setSelected]=useState('');
  const course=courses.find(item=>item.id===selected)??courses[0];
  const roster=useApi(course?'/courses/'+course.id+'/students':null);
  const attendance=useApi(course?'/attendance/courses/'+course.id:null);
  return <>
    <div className="metrics">
      <Metric label="Assigned courses" value={courses.length} icon={BookOpen}/>
      <Remote resource={roster}>{rows=><Metric label="Students in selected course" value={rows.length} icon={Users}/>}</Remote>
      <Remote resource={attendance}>{rows=><Metric label="Recorded sessions" value={new Set(rows.map(row=>row.sessionDate)).size} icon={CalendarCheck}/>}</Remote>
    </div>
    {course&&<Panel title="Attendance summary" actions={<Field field={{name:'overviewCourse',label:'Course',type:'number',
      options:courses.map(row=>({value:row.id,label:courseLabel(row)}))}} value={course.id} onChange={setSelected}/>}>
      <Remote resource={attendance}>{rows=>rows.length?<Bars maximum={rows.length} suffix="" items={statusOptions.map(status=>({
        label:status.label,value:rows.filter(row=>row.status===status.value).length,
      }))}/>:<State message="No attendance entries for this course yet."/>}</Remote>
    </Panel>}
  </>;
}

function StudentDashboard(){
  const profile=useApi('/students/me');
  const enrollments=useApi('/enrollments/me');
  const attendance=useApi('/attendance/me');
  const results=useApi('/results/me');
  return <Page overview title="Student dashboard" description={profile.data?'Welcome, '+profile.data.studentName+'.':'Your academic overview.'}
    actions={<Link className="button" to="/enrollment">Browse courses <ArrowUpRight size={16}/></Link>}>
    {profile.error&&<Remote resource={profile}>{()=>null}</Remote>}
    <div className="metrics">
      <Remote resource={enrollments}>{rows=><Metric label="Active credits" icon={BookOpen}
        value={rows.filter(row=>row.active).reduce((sum,row)=>sum+row.course.credits,0)}/>}</Remote>
      <Remote resource={attendance}>{data=><Metric label="Attendance" value={data.overall.percentage+'%'} icon={CalendarCheck}
        detail={data.overall.sessions+' sessions recorded'}/>}</Remote>
      <Remote resource={results}>{data=><Metric label="Cumulative GPA" value={data.cgpa.toFixed(2)} icon={GraduationCap}/>}</Remote>
    </div>
    <div className="dashboard-grid">
      <Panel title="Attendance by course" actions={<Link className="text-link" to="/attendance">View history <ArrowUpRight size={14}/></Link>}>
        <Remote resource={attendance}>{data=><Bars items={data.courses.map(row=>({label:row.courseCode,value:row.summary.percentage}))}
          empty="Attendance will appear after your first recorded class."/>}</Remote>
      </Panel>
      <Panel title="Semester performance" actions={<Link className="text-link" to="/results">View results <ArrowUpRight size={14}/></Link>}>
        <Remote resource={results}>{data=><Bars maximum={10} suffix="" items={data.semesters.map(row=>({label:'Semester '+row.semester,value:row.sgpa}))}
          empty="Semester performance appears after results are published."/>}</Remote>
      </Panel>
    </div>
    <Panel title="Quick actions"><QuickLinks items={[
      ['Manage enrollment','/enrollment',BookOpen],['Academic reports','/reports',FileCheck],['My profile','/profile',GraduationCap],
    ]}/></Panel>
  </Page>;
}
