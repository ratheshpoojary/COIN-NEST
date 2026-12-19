import React, { useEffect, useMemo, useState } from 'react'
import {
  Activity, ArrowDownLeft, ArrowUpRight, BarChart3, Bell, CalendarDays,
  Check, ChevronDown, ChevronLeft, ChevronRight, CircleHelp, CreditCard,
  Download, Ellipsis, Filter, Goal, LayoutDashboard, ListFilter, LogOut,
  Menu, Plus, Search, Settings, ShieldCheck, Sparkles, Target, TrendingDown,
  TrendingUp, Wallet, X, PiggyBank, Repeat2, Trash2, Pencil, IndianRupee,
  CircleDollarSign, Clock3, ArrowUpDown, MoreHorizontal
} from 'lucide-react'
import {
  Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis,
  PieChart, Pie, Cell
} from 'recharts'

const STORE = 'pocket-money-tracker-react-v1'
const money = n => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(Number(n || 0))
const today = () => new Date().toISOString().slice(0, 10)
const uid = () => globalThis.crypto?.randomUUID?.() || `${Date.now()}-${Math.random().toString(16).slice(2)}`
const categories = ['Food', 'Travel', 'Shopping', 'Education', 'Entertainment', 'Bills', 'Health', 'Other']
const modes = ['UPI', 'Cash', 'Card', 'Bank transfer']
const blankData = {
  budget: 10000,
  transactions: [],
  goals: [],
  subscriptions: []
}
const nav = [
  { id: 'overview', label: 'Overview', icon: LayoutDashboard },
  { id: 'transactions', label: 'Transactions', icon: ArrowUpDown },
  { id: 'goals', label: 'Savings goals', icon: Target },
  { id: 'subscriptions', label: 'Subscriptions', icon: Repeat2 },
  { id: 'insights', label: 'Spending insights', icon: BarChart3 }
]

function loadData() {
  try {
    const raw = localStorage.getItem(STORE)
    return raw ? { ...blankData, ...JSON.parse(raw) } : blankData
  } catch { return blankData }
}
function Modal({ title, onClose, children, wide = false }) {
  return <div className="modal-backdrop" onMouseDown={e => e.target === e.currentTarget && onClose()}>
    <section className={`modal ${wide ? 'modal-wide' : ''}`}>
      <div className="modal-head"><div><span className="eyebrow">POCKET MONEY</span><h2>{title}</h2></div><button className="icon-btn" onClick={onClose}><X size={19}/></button></div>
      {children}
    </section>
  </div>
}
function Field({ label, children }) { return <label className="field"><span>{label}</span>{children}</label> }
function Empty({ icon: Icon = Wallet, title, desc, action }) {
  return <div className="empty"><div className="empty-icon"><Icon size={22}/></div><b>{title}</b><p>{desc}</p>{action}</div>
}
function App() {
  const [data, setData] = useState(loadData)
  const [page, setPage] = useState('overview')
  const [modal, setModal] = useState('')
  const [editing, setEditing] = useState(null)
  const [query, setQuery] = useState('')
  const [filter, setFilter] = useState('All')
  const [month, setMonth] = useState(new Date())
  const [mobileNav, setMobileNav] = useState(false)
  const [toast, setToast] = useState('')

  useEffect(() => { localStorage.setItem(STORE, JSON.stringify(data)) }, [data])
  useEffect(() => { if (toast) { const t = setTimeout(() => setToast(''), 2600); return () => clearTimeout(t) } }, [toast])

  const monthKey = `${month.getFullYear()}-${String(month.getMonth()+1).padStart(2,'0')}`
  const monthTx = data.transactions.filter(t => t.date?.startsWith(monthKey))
  const income = monthTx.filter(t => t.type === 'Income').reduce((s,t) => s + Number(t.amount), 0)
  const expenses = monthTx.filter(t => t.type === 'Expense').reduce((s,t) => s + Number(t.amount), 0)
  const balance = data.transactions.reduce((s,t) => s + (t.type === 'Income' ? 1 : -1) * Number(t.amount), 0)
  const remaining = Number(data.budget) - expenses
  const spentPct = data.budget > 0 ? Math.min(100, expenses / data.budget * 100) : 0

  const filteredTx = useMemo(() => data.transactions
    .filter(t => filter === 'All' || t.type === filter)
    .filter(t => `${t.title} ${t.category} ${t.mode}`.toLowerCase().includes(query.toLowerCase()))
    .sort((a,b) => b.date.localeCompare(a.date)), [data.transactions, filter, query])

  const chartData = useMemo(() => {
    const days = ['Week 1','Week 2','Week 3','Week 4']
    return days.map((name,i) => {
      const amount = monthTx.filter(t => t.type === 'Expense' && Math.min(3, Math.floor((Number(t.date.slice(8,10))-1)/7)) === i).reduce((s,t) => s+Number(t.amount),0)
      return { name, amount }
    })
  }, [monthTx])
  const categoryData = useMemo(() => categories.map(name => ({
    name, value: monthTx.filter(t => t.type === 'Expense' && t.category === name).reduce((s,t)=>s+Number(t.amount),0)
  })).filter(x=>x.value>0), [monthTx])
  const recent = [...monthTx].sort((a,b)=>b.date.localeCompare(a.date)).slice(0,5)

  function update(patch) { setData(prev => ({ ...prev, ...patch })) }
  function saveTransaction(form) {
    const tx = { ...form, amount: Number(form.amount), id: editing?.id || uid() }
    update({ transactions: editing ? data.transactions.map(t => t.id === editing.id ? tx : t) : [tx, ...data.transactions] })
    setModal(''); setEditing(null); setToast(editing ? 'Transaction updated' : `${tx.type} added successfully`)
  }
  function deleteTransaction(id) {
    if (!confirm('Delete this transaction?')) return
    update({ transactions: data.transactions.filter(t=>t.id!==id) }); setToast('Transaction deleted')
  }
  function saveGoal(form) {
    const goal = { ...form, target: Number(form.target), saved: Number(form.saved || 0), id: editing?.id || uid() }
    update({ goals: editing ? data.goals.map(g=>g.id===editing.id?goal:g) : [...data.goals,goal] })
    setModal(''); setEditing(null); setToast('Savings goal saved')
  }
  function contribute(goal, amount) {
    update({ goals: data.goals.map(g=>g.id===goal.id?{...g,saved:Math.min(g.target,Number(g.saved)+Number(amount))}:g) })
    setToast('Contribution added to your goal')
  }
  function saveSubscription(form) {
    const sub = { ...form, amount: Number(form.amount), id: editing?.id || uid() }
    update({ subscriptions: editing ? data.subscriptions.map(s=>s.id===editing.id?sub:s) : [...data.subscriptions,sub] })
    setModal(''); setEditing(null); setToast('Subscription saved')
  }
  function openEdit(type, item) { setEditing(item); setModal(type) }
  function exportCsv() {
    const rows = [['Date','Type','Title','Category','Amount','Payment mode'], ...data.transactions.map(t=>[t.date,t.type,t.title,t.category,t.amount,t.mode])]
    const csv = rows.map(row=>row.map(v=>`"${String(v??'').replaceAll('"','""')}"`).join(',')).join('\n')
    const a = document.createElement('a'); a.href = URL.createObjectURL(new Blob([csv],{type:'text/csv'})); a.download='pocket-money-transactions.csv'; a.click(); URL.revokeObjectURL(a.href)
  }
  function changeMonth(step) { setMonth(new Date(month.getFullYear(), month.getMonth()+step, 1)) }
  const activeLabel = nav.find(n=>n.id===page)?.label || 'Overview'

  return <div className="app-shell">
    <aside className={`sidebar ${mobileNav?'sidebar-open':''}`}>
      <div className="brand"><div className="brand-mark"><Wallet size={21}/></div><div><strong>pocket<span>money</span></strong><small>PERSONAL FINANCE</small></div><button className="mobile-close icon-btn" onClick={()=>setMobileNav(false)}><X size={18}/></button></div>
      <div className="workspace"><div className="avatar">R</div><div><b>My wallet</b><small>Personal account</small></div><ChevronDown size={15}/></div>
      <div className="nav-caption">WORKSPACE</div>
      <nav>{nav.map(n=><button key={n.id} className={`nav-link ${page===n.id?'active':''}`} onClick={()=>{setPage(n.id);setMobileNav(false)}}><n.icon size={18}/><span>{n.label}</span>{n.id==='transactions'&&<span className="nav-count">{data.transactions.length}</span>}</button>)}</nav>
      <div className="sidebar-bottom">
        <div className="help-card"><div className="help-icon"><Sparkles size={17}/></div><b>Small steps add up.</b><p>Keep an eye on your spending and make your goals happen.</p></div>
        <button className="nav-link" onClick={()=>setModal('budget')}><Settings size={18}/><span>Budget settings</span></button>
        <div className="profile"><div className="avatar avatar-small">R</div><div><b>Your wallet</b><small>Local device data</small></div><MoreHorizontal size={18}/></div>
      </div>
    </aside>

    <main className="main">
      <header className="topbar">
        <div className="top-left"><button className="mobile-menu icon-btn" onClick={()=>setMobileNav(true)}><Menu size={20}/></button><div className="crumb">Workspace <ChevronRight size={14}/> <b>{activeLabel}</b></div></div>
        <div className="top-actions"><span className="secure"><ShieldCheck size={15}/> Your data stays on this device</span><button className="icon-btn notification" title="Notifications"><Bell size={18}/><i/></button><div className="avatar avatar-small">R</div></div>
      </header>

      <div className="content">
        {page==='overview' && <div className="page">
          <div className="welcome-row"><div><div className="eyebrow">YOUR MONEY, IN ONE PLACE</div><h1>Good money habits <span>start here.</span></h1><p className="subhead">Here's your financial snapshot for {month.toLocaleString('en-IN',{month:'long',year:'numeric'})}.</p></div><button className="primary-btn" onClick={()=>{setEditing(null);setModal('transaction')}}><Plus size={17}/> Add transaction</button></div>
          <div className="month-switch"><button className="icon-btn" onClick={()=>changeMonth(-1)}><ChevronLeft size={17}/></button><span>{month.toLocaleString('en-IN',{month:'long',year:'numeric'})}</span><button className="icon-btn" onClick={()=>changeMonth(1)}><ChevronRight size={17}/></button><button className="text-btn" onClick={()=>setMonth(new Date())}>Today</button></div>
          <div className="stats-grid">
            <Stat icon={Wallet} label="Total balance" value={money(balance)} note="All recorded transactions" tone="violet"/>
            <Stat icon={ArrowDownLeft} label="Income this month" value={money(income)} note="Money coming in" tone="green"/>
            <Stat icon={ArrowUpRight} label="Expenses this month" value={money(expenses)} note="Money going out" tone="orange"/>
            <Stat icon={PiggyBank} label="Budget remaining" value={money(remaining)} note={`${Math.round(spentPct)}% of monthly budget used`} tone="blue"/>
          </div>
          <div className="overview-grid">
            <section className="panel budget-panel">
              <div className="panel-head"><div><div className="eyebrow">MONTHLY PLAN</div><h3>Your spending budget</h3></div><button className="more-btn" onClick={()=>setModal('budget')}><Ellipsis size={20}/></button></div>
              <div className="budget-amount"><strong>{money(expenses)}</strong><span>of {money(data.budget)}</span></div>
              <div className="progress-track"><div className={`progress-fill ${spentPct>=90?'danger':''}`} style={{width:`${spentPct}%`}}/></div>
              <div className="budget-foot"><span><i className="dot dot-purple"/>Spent</span><b>{money(expenses)}</b><span><i className="dot dot-gray"/>Available</span><b>{money(remaining)}</b></div>
              <div className={`budget-message ${remaining<0?'warning':''}`}><Activity size={16}/>{remaining>=0?`${money(remaining)} left to spend this month.`:`You are ${money(Math.abs(remaining))} over your budget.`}</div>
            </section>
            <section className="panel chart-panel">
              <div className="panel-head"><div><div className="eyebrow">CASH FLOW</div><h3>Weekly spending</h3></div><span className="mini-pill"><span className="dot dot-purple"/> Expenses</span></div>
              <div className="chart-wrap"><ResponsiveContainer width="100%" height="100%"><AreaChart data={chartData} margin={{top:8,right:8,left:-20,bottom:0}}><defs><linearGradient id="fillSpend" x1="0" y1="0" x2="0" y2="1"><stop offset="0%" stopColor="#7667e8" stopOpacity={0.23}/><stop offset="95%" stopColor="#7667e8" stopOpacity={0.01}/></linearGradient></defs><CartesianGrid stroke="#edf0f6" vertical={false}/><XAxis dataKey="name" axisLine={false} tickLine={false} tick={{fill:'#9299aa',fontSize:11}} dy={10}/><YAxis axisLine={false} tickLine={false} tick={{fill:'#9299aa',fontSize:11}} tickFormatter={v=>v>=1000?`${v/1000}k`:v}/><Tooltip formatter={v=>money(v)} contentStyle={{border:'1px solid #edf0f6',borderRadius:12,boxShadow:'0 8px 30px #18213b12'}}/><Area type="monotone" dataKey="amount" stroke="#7667e8" strokeWidth={2.5} fill="url(#fillSpend)" activeDot={{r:5}}/></AreaChart></ResponsiveContainer></div>
            </section>
          </div>
          <div className="lower-grid">
            <section className="panel transactions-panel">
              <div className="panel-head"><div><div className="eyebrow">LATEST ACTIVITY</div><h3>Recent transactions</h3></div><button className="text-btn" onClick={()=>setPage('transactions')}>View all <ChevronRight size={15}/></button></div>
              {recent.length ? <TransactionList items={recent} onEdit={t=>openEdit('transaction',t)} onDelete={deleteTransaction}/> : <Empty icon={CreditCard} title="No transactions yet" desc="Add your first income or expense to get started." action={<button className="secondary-btn" onClick={()=>setModal('transaction')}><Plus size={15}/> Add transaction</button>}/>}
            </section>
            <section className="panel goals-panel">
              <div className="panel-head"><div><div className="eyebrow">YOUR NEXT MILESTONE</div><h3>Savings goals</h3></div><button className="text-btn" onClick={()=>setPage('goals')}>See all <ChevronRight size={15}/></button></div>
              {data.goals.length ? data.goals.slice(0,2).map(g=><GoalMini key={g.id} goal={g}/>) : <Empty icon={Target} title="Dream it. Save for it." desc="Create a savings goal and track your progress." action={<button className="secondary-btn" onClick={()=>setModal('goal')}><Plus size={15}/> Create a goal</button>}/>}
            </section>
          </div>
        </div>}

        {page==='transactions' && <div className="page">
          <PageHeading eyebrow="MONEY IN & OUT" title="Transactions" desc="Every rupee has a story. Keep track of yours." action={<button className="primary-btn" onClick={()=>setModal('transaction')}><Plus size={17}/> Add transaction</button>}/>
          <div className="toolbar"><div className="search-box"><Search size={17}/><input value={query} onChange={e=>setQuery(e.target.value)} placeholder="Search transactions..."/></div><div className="filter-tabs">{['All','Income','Expense'].map(f=><button key={f} className={filter===f?'selected':''} onClick={()=>setFilter(f)}>{f}</button>)}</div><button className="secondary-btn export-btn" onClick={exportCsv}><Download size={16}/> Export CSV</button></div>
          <section className="panel table-panel"><div className="table-title"><div><h3>All transactions</h3><p>{filteredTx.length} records found</p></div></div>
            {filteredTx.length ? <TransactionList items={filteredTx} onEdit={t=>openEdit('transaction',t)} onDelete={deleteTransaction} detailed/> : <Empty icon={ListFilter} title="Nothing to show" desc={query?'Try another search term or filter.':'Your transactions will appear here once you add them.'} action={<button className="secondary-btn" onClick={()=>setModal('transaction')}><Plus size={15}/> Add transaction</button>}/>}
          </section>
        </div>}

        {page==='goals' && <div className="page">
          <PageHeading eyebrow="MAKE IT HAPPEN" title="Savings goals" desc="Give your money a purpose, one contribution at a time." action={<button className="primary-btn" onClick={()=>setModal('goal')}><Plus size={17}/> New savings goal</button>}/>
          <div className="goal-summary"><div><span>Active goals</span><b>{data.goals.length}</b></div><div><span>Total saved</span><b>{money(data.goals.reduce((s,g)=>s+Number(g.saved),0))}</b></div><div><span>Target amount</span><b>{money(data.goals.reduce((s,g)=>s+Number(g.target),0))}</b></div></div>
          <div className="goal-grid">{data.goals.map(g=><GoalCard key={g.id} goal={g} onContribute={amount=>contribute(g,amount)} onEdit={()=>openEdit('goal',g)} onDelete={()=>{if(confirm('Delete this savings goal?'))update({goals:data.goals.filter(x=>x.id!==g.id)})}}/>)}</div>
          {!data.goals.length&&<section className="panel"><Empty icon={Target} title="Start with a goal" desc="A new laptop, a trip, or an emergency fund — decide what you're saving for." action={<button className="primary-btn" onClick={()=>setModal('goal')}><Plus size={16}/> Create your first goal</button>}/></section>}
        </div>}

        {page==='subscriptions' && <div className="page">
          <PageHeading eyebrow="RECURRING PAYMENTS" title="Subscriptions" desc="Know what keeps charging you, month after month." action={<button className="primary-btn" onClick={()=>setModal('subscription')}><Plus size={17}/> Add subscription</button>}/>
          <div className="goal-summary"><div><span>Active subscriptions</span><b>{data.subscriptions.length}</b></div><div><span>Monthly total</span><b>{money(data.subscriptions.reduce((s,x)=>s+Number(x.amount),0))}</b></div><div><span>Estimated yearly</span><b>{money(data.subscriptions.reduce((s,x)=>s+Number(x.amount)*12,0))}</b></div></div>
          <div className="subscription-grid">{data.subscriptions.map(s=><div className="panel sub-card" key={s.id}><div className="sub-icon"><Repeat2 size={20}/></div><div className="sub-main"><b>{s.name}</b><span>{s.category} · {s.mode}</span></div><div className="sub-price"><b>{money(s.amount)}</b><span>/ month</span></div><div className="sub-actions"><button className="icon-btn" onClick={()=>openEdit('subscription',s)}><Pencil size={16}/></button><button className="icon-btn danger-icon" onClick={()=>{if(confirm('Delete this subscription?'))update({subscriptions:data.subscriptions.filter(x=>x.id!==s.id)})}}><Trash2 size={16}/></button></div></div>)}</div>
          {!data.subscriptions.length&&<section className="panel"><Empty icon={Repeat2} title="No subscriptions added" desc="Add recurring payments to see their monthly and yearly impact." action={<button className="primary-btn" onClick={()=>setModal('subscription')}><Plus size={16}/> Add subscription</button>}/></section>}
        </div>}

        {page==='insights' && <div className="page">
          <PageHeading eyebrow="UNDERSTAND YOUR HABITS" title="Spending insights" desc="A closer look at where your money goes this month."/>
          <div className="stats-grid insight-stats"><Stat icon={ArrowDownLeft} label="Income" value={money(income)} note="This month" tone="green"/><Stat icon={ArrowUpRight} label="Expenses" value={money(expenses)} note="This month" tone="orange"/><Stat icon={CircleDollarSign} label="Net cash flow" value={money(income-expenses)} note="Income minus expenses" tone="violet"/><Stat icon={CalendarDays} label="Daily average" value={money(expenses/(new Date().getDate()||1))} note="Average expense per day" tone="blue"/></div>
          <div className="overview-grid insight-grid"><section className="panel chart-panel"><div className="panel-head"><div><div className="eyebrow">WEEK BY WEEK</div><h3>Expense trend</h3></div></div><div className="chart-wrap tall"><ResponsiveContainer width="100%" height="100%"><AreaChart data={chartData}><defs><linearGradient id="fillSpend2" x1="0" y1="0" x2="0" y2="1"><stop offset="0%" stopColor="#7667e8" stopOpacity={0.2}/><stop offset="100%" stopColor="#7667e8" stopOpacity={0}/></linearGradient></defs><CartesianGrid stroke="#edf0f6" vertical={false}/><XAxis dataKey="name" axisLine={false} tickLine={false}/><YAxis axisLine={false} tickLine={false}/><Tooltip formatter={v=>money(v)}/><Area dataKey="amount" type="monotone" stroke="#7667e8" strokeWidth={2.5} fill="url(#fillSpend2)"/></AreaChart></ResponsiveContainer></div></section>
          <section className="panel category-panel"><div className="panel-head"><div><div className="eyebrow">WHERE IT GOES</div><h3>By category</h3></div></div>{categoryData.length?<><div className="donut-wrap"><ResponsiveContainer width="100%" height="100%"><PieChart><Pie data={categoryData} dataKey="value" nameKey="name" innerRadius={62} outerRadius={88} paddingAngle={3}>{categoryData.map((x,i)=><Cell key={x.name} fill={['#7768e8','#49b99a','#f1a65d','#6b9ee8','#e47d9a','#9b82c7','#71b8c4','#a4aabd'][i%8]}/>)}</Pie><Tooltip formatter={v=>money(v)}/></PieChart></ResponsiveContainer><div className="donut-center"><b>{money(expenses)}</b><span>Total spent</span></div></div><div className="legend-list">{categoryData.sort((a,b)=>b.value-a.value).map((x,i)=><div key={x.name}><span><i style={{background:['#7768e8','#49b99a','#f1a65d','#6b9ee8','#e47d9a','#9b82c7','#71b8c4','#a4aabd'][categories.indexOf(x.name)%8]}}/>{x.name}</span><b>{money(x.value)}</b></div>)}</div></>:<Empty icon={BarChart3} title="No spending breakdown yet" desc="Add expenses with categories to see your spending patterns."/>}</section></div>
        </div>}
      </div>
      <footer className="footer"><span>© {new Date().getFullYear()} Pocket Money Tracker</span><span><ShieldCheck size={14}/> Your financial data is stored locally in this browser</span></footer>
    </main>

    {modal==='transaction'&&<TransactionModal initial={editing} onClose={()=>{setModal('');setEditing(null)}} onSave={saveTransaction}/>}
    {modal==='goal'&&<GoalModal initial={editing} onClose={()=>{setModal('');setEditing(null)}} onSave={saveGoal}/>}
    {modal==='subscription'&&<SubscriptionModal initial={editing} onClose={()=>{setModal('');setEditing(null)}} onSave={saveSubscription}/>}
    {modal==='budget'&&<BudgetModal value={data.budget} onClose={()=>setModal('')} onSave={v=>{update({budget:Number(v)});setModal('');setToast('Monthly budget updated')}}/>}
    {toast&&<div className="toast"><Check size={17}/>{toast}</div>}
  </div>
}

function Stat({icon:Icon,label,value,note,tone}) {
  return <div className="stat-card"><div className={`stat-icon ${tone}`}><Icon size={19}/></div><span className="stat-label">{label}</span><b className="stat-value">{value}</b><span className="stat-note">{note}</span></div>
}
function PageHeading({eyebrow,title,desc,action}) {
  return <div className="page-heading"><div><div className="eyebrow">{eyebrow}</div><h1>{title}</h1><p className="subhead">{desc}</p></div>{action}</div>
}
function TransactionList({items,onEdit,onDelete,detailed=false}) {
  return <div className="tx-list">{items.map(t=><div className="tx-row" key={t.id}><div className={`tx-symbol ${t.type==='Income'?'income':'expense'}`}>{t.type==='Income'?<ArrowDownLeft size={18}/>:<ArrowUpRight size={18}/>}</div><div className="tx-description"><b>{t.title}</b><span>{t.category} <i>·</i> {t.mode}</span></div><div className="tx-date">{new Date(`${t.date}T00:00:00`).toLocaleDateString('en-IN',{day:'2-digit',month:'short',year:detailed?'numeric':undefined})}</div><div className={`tx-amount ${t.type==='Income'?'positive':''}`}>{t.type==='Income'?'+':'−'}{money(t.amount)}</div><div className="tx-actions"><button className="icon-btn" title="Edit" onClick={()=>onEdit(t)}><Pencil size={15}/></button><button className="icon-btn danger-icon" title="Delete" onClick={()=>onDelete(t.id)}><Trash2 size={15}/></button></div></div>)}</div>
}
function GoalMini({goal}) {
  const pct=goal.target?Math.min(100,goal.saved/goal.target*100):0
  return <div className="goal-mini"><div className="goal-mini-top"><div className="goal-emoji">{goal.emoji||'🎯'}</div><div><b>{goal.name}</b><span>{money(goal.saved)} of {money(goal.target)}</span></div><strong>{Math.round(pct)}%</strong></div><div className="progress-track"><div className="progress-fill" style={{width:`${pct}%`}}/></div></div>
}
function GoalCard({goal,onContribute,onEdit,onDelete}) {
  const [amount,setAmount]=useState('')
  const pct=goal.target?Math.min(100,goal.saved/goal.target*100):0
  return <div className="panel goal-card"><div className="goal-card-top"><div className="goal-emoji big">{goal.emoji||'🎯'}</div><div className="goal-card-actions"><button className="icon-btn" onClick={onEdit}><Pencil size={16}/></button><button className="icon-btn danger-icon" onClick={onDelete}><Trash2 size={16}/></button></div></div><h3>{goal.name}</h3><p>{goal.note||'One step closer to your goal.'}</p><div className="goal-progress-label"><b>{money(goal.saved)}</b><span>{money(goal.target)} target</span></div><div className="progress-track"><div className="progress-fill" style={{width:`${pct}%`}}/></div><div className="goal-card-bottom"><span>{Math.round(pct)}% complete</span><span>{money(Math.max(0,goal.target-goal.saved))} to go</span></div>{pct<100&&<form className="contribute-form" onSubmit={e=>{e.preventDefault();if(Number(amount)>0){onContribute(amount);setAmount('')}}}><input type="number" min="1" step="1" placeholder="Add amount" value={amount} onChange={e=>setAmount(e.target.value)}/><button className="secondary-btn" type="submit">Contribute</button></form>} {pct>=100&&<div className="complete-note"><Check size={15}/> Goal achieved!</div>}</div>
}
function TransactionModal({initial,onClose,onSave}) {
  const [form,setForm]=useState(initial||{type:'Expense',title:'',amount:'',category:'Food',mode:'UPI',date:today(),note:''})
  const set=(k,v)=>setForm(p=>({...p,[k]:v}))
  return <Modal title={initial?'Edit transaction':'Add a transaction'} onClose={onClose}>
    <form className="modal-form" onSubmit={e=>{e.preventDefault();onSave(form)}}>
      <div className="type-switch"><button type="button" className={form.type==='Expense'?'active expense-active':''} onClick={()=>set('type','Expense')}><ArrowUpRight size={16}/> Expense</button><button type="button" className={form.type==='Income'?'active income-active':''} onClick={()=>set('type','Income')}><ArrowDownLeft size={16}/> Income</button></div>
      <Field label="Description"><input required maxLength="60" placeholder={form.type==='Income'?'e.g. Monthly allowance':'e.g. Lunch at college'} value={form.title} onChange={e=>set('title',e.target.value)}/></Field>
      <div className="form-two"><Field label="Amount (₹)"><input required type="number" min="0.01" step="0.01" placeholder="0.00" value={form.amount} onChange={e=>set('amount',e.target.value)}/></Field><Field label="Date"><input required type="date" value={form.date} onChange={e=>set('date',e.target.value)}/></Field></div>
      <div className="form-two"><Field label="Category"><select value={form.category} onChange={e=>set('category',e.target.value)}>{(form.type==='Income'?['Allowance','Salary','Gift','Scholarship','Freelance','Other']:categories).map(x=><option key={x}>{x}</option>)}</select></Field><Field label="Payment method"><select value={form.mode} onChange={e=>set('mode',e.target.value)}>{modes.map(x=><option key={x}>{x}</option>)}</select></Field></div>
      <Field label="Note (optional)"><textarea rows="2" placeholder="Add a little detail..." value={form.note} onChange={e=>set('note',e.target.value)}/></Field>
      <div className="modal-actions"><button type="button" className="secondary-btn" onClick={onClose}>Cancel</button><button className="primary-btn" type="submit">{initial?'Save changes':'Save transaction'}</button></div>
    </form>
  </Modal>
}
function GoalModal({initial,onClose,onSave}) {
  const [form,setForm]=useState(initial||{name:'',target:'',saved:'0',emoji:'🎯',note:''})
  const set=(k,v)=>setForm(p=>({...p,[k]:v}))
  return <Modal title={initial?'Edit savings goal':'Create a savings goal'} onClose={onClose}><form className="modal-form" onSubmit={e=>{e.preventDefault();onSave(form)}}>
    <Field label="Goal name"><input required maxLength="50" placeholder="e.g. New laptop" value={form.name} onChange={e=>set('name',e.target.value)}/></Field>
    <div className="form-two"><Field label="Target amount (₹)"><input required type="number" min="1" value={form.target} onChange={e=>set('target',e.target.value)}/></Field><Field label="Already saved (₹)"><input type="number" min="0" value={form.saved} onChange={e=>set('saved',e.target.value)}/></Field></div>
    <Field label="Choose an icon"><div className="emoji-picker">{['🎯','💻','📱','✈️','🎓','🚲','🎮','💰','🏠','🎁'].map(x=><button type="button" className={form.emoji===x?'chosen':''} key={x} onClick={()=>set('emoji',x)}>{x}</button>)}</div></Field>
    <Field label="Why are you saving? (optional)"><textarea rows="2" value={form.note} onChange={e=>set('note',e.target.value)} placeholder="Add a reminder for yourself..."/></Field>
    <div className="modal-actions"><button type="button" className="secondary-btn" onClick={onClose}>Cancel</button><button className="primary-btn">{initial?'Save changes':'Create goal'}</button></div>
  </form></Modal>
}
function SubscriptionModal({initial,onClose,onSave}) {
  const [form,setForm]=useState(initial||{name:'',amount:'',category:'Entertainment',mode:'UPI',due:'1'})
  const set=(k,v)=>setForm(p=>({...p,[k]:v}))
  return <Modal title={initial?'Edit subscription':'Add a subscription'} onClose={onClose}><form className="modal-form" onSubmit={e=>{e.preventDefault();onSave(form)}}>
    <Field label="Subscription name"><input required placeholder="e.g. Music streaming" value={form.name} onChange={e=>set('name',e.target.value)}/></Field>
    <div className="form-two"><Field label="Monthly amount (₹)"><input required type="number" min="0.01" step="0.01" value={form.amount} onChange={e=>set('amount',e.target.value)}/></Field><Field label="Billing day"><input type="number" min="1" max="31" value={form.due} onChange={e=>set('due',e.target.value)}/></Field></div>
    <div className="form-two"><Field label="Category"><select value={form.category} onChange={e=>set('category',e.target.value)}>{categories.map(x=><option key={x}>{x}</option>)}</select></Field><Field label="Payment method"><select value={form.mode} onChange={e=>set('mode',e.target.value)}>{modes.map(x=><option key={x}>{x}</option>)}</select></Field></div>
    <div className="modal-actions"><button type="button" className="secondary-btn" onClick={onClose}>Cancel</button><button className="primary-btn">{initial?'Save changes':'Add subscription'}</button></div>
  </form></Modal>
}
function BudgetModal({value,onClose,onSave}) {
  const [amount,setAmount]=useState(value)
  return <Modal title="Monthly budget settings" onClose={onClose}><form className="modal-form" onSubmit={e=>{e.preventDefault();if(Number(amount)>0)onSave(amount)}}>
    <p className="form-intro">Set the maximum amount you plan to spend each month. Your dashboard will track expenses against this limit.</p>
    <Field label="Monthly spending limit (₹)"><input type="number" min="1" step="1" required value={amount} onChange={e=>setAmount(e.target.value)}/></Field>
    <div className="modal-actions"><button type="button" className="secondary-btn" onClick={onClose}>Cancel</button><button className="primary-btn">Save budget</button></div>
  </form></Modal>
}

export default App
