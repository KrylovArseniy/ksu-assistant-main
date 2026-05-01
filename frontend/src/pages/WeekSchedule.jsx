import { useState, useEffect } from 'react'
import axios from 'axios'
import './WeekSchedule.css'

const daysOrder = ['Понедельник','Вторник','Среда','Четверг','Пятница','Суббота','Воскресенье']

function toMinutes(timeStr){
  if(!timeStr) return 0
  // timeStr expected like "09:40" or "09:40:00"
  const parts = timeStr.split(':')
  const h = parseInt(parts[0],10)
  const m = parseInt(parts[1]||0,10)
  return h*60 + m
}

export default function WeekSchedule(){
  const [week, setWeek] = useState({})
  const [loading, setLoading] = useState(true)
  const [nowMinutes, setNowMinutes] = useState(() => {
    const d = new Date(); return d.getHours()*60 + d.getMinutes()
  })

  useEffect(()=>{
    fetchWeek()
    const timer = setInterval(()=>{
      const d = new Date(); setNowMinutes(d.getHours()*60 + d.getMinutes())
    }, 60*1000)
    return ()=>clearInterval(timer)
  },[])

  const fetchWeek = async ()=>{
    try{
      const res = await axios.get('/api/schedule/week/1')
      setWeek(res.data)
    }catch(e){
      console.error('Ошибка загрузки недели', e)
    }finally{setLoading(false)}
  }

  if(loading) return <div className="loading">⏳ Загрузка расписания...</div>

  const today = new Date().toLocaleDateString('ru-RU', { weekday: 'long' })
  const todayTitle = today.charAt(0).toUpperCase()+today.slice(1)

  return (
    <div className="week-schedule">
      <h2>📅 Расписание на неделю</h2>
      <div className="week-grid">
        {daysOrder.map(day=>{
          const lessons = week[day] || []
          const before = lessons.filter(l=> toMinutes(l.startTime) <= nowMinutes)
          const after = lessons.filter(l=> toMinutes(l.startTime) > nowMinutes)
          // if there are no upcoming lessons, show the full day's schedule under "Под чертой"
          const belowList = after.length === 0 ? lessons : after
          const isToday = day === todayTitle
          return (
            <div key={day} className={`day-column ${isToday? 'today' : ''}`}>
              <h3>{day}</h3>
              <div className="split">
                <div className="above">
                  <h4>Над чертой</h4>
                  {before.length===0? <p className="no">—</p> : before.map(l=> (
                    <div key={l.id} className={`lesson ${isToday && toMinutes(l.startTime) <= nowMinutes && toMinutes(l.endTime) >= nowMinutes ? 'current' : ''}`}>
                      <div className="time">{l.startTime.slice(0,5)} — {l.endTime.slice(0,5)}</div>
                      <div className="subject">{l.subject}</div>
                      <div className="meta">{l.building} {l.auditorium}</div>
                    </div>
                  ))}
                </div>
                <div className="below">
                  <h4>Под чертой</h4>
                  {belowList.length===0? <p className="no">Нет занятий</p> : belowList.map(l=> (
                    <div key={l.id} className={`lesson ${isToday && toMinutes(l.startTime) <= nowMinutes && toMinutes(l.endTime) >= nowMinutes ? 'current' : ''}`}>
                      <div className="time">{l.startTime.slice(0,5)} — {l.endTime.slice(0,5)}</div>
                      <div className="subject">{l.subject}</div>
                      <div className="meta">{l.building} {l.auditorium}</div>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          )
        })}
      </div>
    </div>
  )
}
