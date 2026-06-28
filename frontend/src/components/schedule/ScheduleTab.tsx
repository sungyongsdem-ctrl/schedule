'use client'

import { useState, useEffect, useCallback } from 'react'
import { useScheduleStore } from '@/store/schedule'
import { scheduleApi } from '@/lib/api'
import { Schedule, ViewMode } from '@/types'
import { format, startOfWeek, endOfWeek, startOfMonth, endOfMonth, getWeek } from 'date-fns'
import { ko } from 'date-fns/locale'
import ScheduleList from './ScheduleList'
import ScheduleModal from './ScheduleModal'
import ChatDrawer from '../chat/ChatDrawer'

export default function ScheduleTab() {
  const { viewMode, currentDate, setViewMode, setCurrentDate, schedules, setSchedules, navigatePrev, navigateNext } = useScheduleStore()
  const [showCreateModal, setShowCreateModal] = useState(false)
  const [chatSchedule, setChatSchedule] = useState<Schedule | null>(null)

  const fetchSchedules = useCallback(async () => {
    try {
      let startDate: string, endDate: string
      if (viewMode === 'DAY') {
        startDate = format(currentDate, 'yyyy-MM-dd')
        endDate = startDate
      } else if (viewMode === 'WEEK') {
        startDate = format(startOfWeek(currentDate, { weekStartsOn: 1 }), 'yyyy-MM-dd')
        endDate = format(endOfWeek(currentDate, { weekStartsOn: 1 }), 'yyyy-MM-dd')
      } else {
        startDate = format(startOfMonth(currentDate), 'yyyy-MM-dd')
        endDate = format(endOfMonth(currentDate), 'yyyy-MM-dd')
      }
      const res = await scheduleApi.getAll({ startDate, endDate })
      setSchedules(res.data)
    } catch {}
  }, [viewMode, currentDate, setSchedules])

  useEffect(() => { fetchSchedules() }, [fetchSchedules])

  const getHeaderLabel = () => {
    if (viewMode === 'DAY') return format(currentDate, 'yyyy년 MM월 dd일 (E)', { locale: ko })
    if (viewMode === 'WEEK') {
      const week = getWeek(currentDate, { weekStartsOn: 1 })
      return `${format(currentDate, 'yyyy년 MM월')} ${week}주`
    }
    return format(currentDate, 'yyyy년 MM월', { locale: ko })
  }

  const getShortcutDates = () => {
    const d = currentDate
    if (viewMode === 'DAY') {
      const prev = new Date(d); prev.setDate(d.getDate() - 1)
      const next = new Date(d); next.setDate(d.getDate() + 1)
      return [
        { label: format(prev, 'MM/dd'), date: prev },
        { label: format(d, 'MM/dd'), date: d },
        { label: format(next, 'MM/dd'), date: next },
      ]
    }
    if (viewMode === 'WEEK') {
      const prevW = new Date(d); prevW.setDate(d.getDate() - 7)
      const nextW = new Date(d); nextW.setDate(d.getDate() + 7)
      const w = (dt: Date) => {
        const week = getWeek(dt, { weekStartsOn: 1 })
        return `${format(dt, 'M')}월${week}주`
      }
      return [
        { label: w(prevW), date: prevW },
        { label: w(d), date: d },
        { label: w(nextW), date: nextW },
      ]
    }
    const prevM = new Date(d); prevM.setMonth(d.getMonth() - 1)
    const nextM = new Date(d); nextM.setMonth(d.getMonth() + 1)
    return [
      { label: format(prevM, 'M월'), date: prevM },
      { label: format(d, 'M월'), date: d },
      { label: format(nextM, 'M월'), date: nextM },
    ]
  }

  const shortcuts = getShortcutDates()
  const isCurrent = (date: Date) => {
    if (viewMode === 'DAY') return format(date, 'yyyy-MM-dd') === format(currentDate, 'yyyy-MM-dd')
    if (viewMode === 'WEEK') return getWeek(date) === getWeek(currentDate)
    return date.getMonth() === currentDate.getMonth() && date.getFullYear() === currentDate.getFullYear()
  }

  return (
    <div className="flex flex-col h-full bg-gray-50">
      {/* Header */}
      <div className="gradient-sapphire text-white px-4 pt-12 pb-4">
        <div className="flex items-center justify-between mb-4">
          <h1 className="text-xl font-bold">나의 일정</h1>
          <button
            onClick={() => setShowCreateModal(true)}
            className="w-8 h-8 rounded-full bg-white/20 hover:bg-white/30 flex items-center justify-center transition-colors"
          >
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
            </svg>
          </button>
        </div>

        {/* View mode selector */}
        <div className="flex gap-1 bg-white/10 rounded-xl p-1 mb-3">
          {(['DAY', 'WEEK', 'MONTH'] as ViewMode[]).map((mode) => (
            <button
              key={mode}
              onClick={() => setViewMode(mode)}
              className={`flex-1 py-1.5 rounded-lg text-sm font-medium transition-all ${
                viewMode === mode ? 'bg-white text-sapphire-700' : 'text-white/80 hover:text-white'
              }`}
            >
              {mode === 'DAY' ? '일별' : mode === 'WEEK' ? '주별' : '월별'}
            </button>
          ))}
        </div>

        {/* Navigation */}
        <div className="flex items-center gap-2">
          <button onClick={navigatePrev} className="p-1.5 rounded-lg hover:bg-white/10 transition-colors">
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
            </svg>
          </button>

          <div className="flex-1 flex gap-1">
            {shortcuts.map((sc, i) => (
              <button
                key={i}
                onClick={() => setCurrentDate(sc.date)}
                className={`flex-1 py-1.5 px-2 rounded-lg text-xs font-medium transition-all ${
                  isCurrent(sc.date) ? 'bg-white text-sapphire-700 shadow-sm' : 'text-white/80 hover:bg-white/10'
                }`}
              >
                {sc.label}
              </button>
            ))}
          </div>

          <button onClick={navigateNext} className="p-1.5 rounded-lg hover:bg-white/10 transition-colors">
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
            </svg>
          </button>
        </div>

        <p className="text-center text-white/80 text-sm mt-2">{getHeaderLabel()}</p>
      </div>

      {/* Schedule List */}
      <div className="flex-1 overflow-y-auto px-4 py-3">
        <ScheduleList
          schedules={schedules}
          onSelectSchedule={(s) => setChatSchedule(s)}
          onRefresh={fetchSchedules}
        />
      </div>

      {showCreateModal && (
        <ScheduleModal onClose={() => setShowCreateModal(false)} onCreated={fetchSchedules} />
      )}

      {chatSchedule && (
        <ChatDrawer schedule={chatSchedule} onClose={() => setChatSchedule(null)} />
      )}
    </div>
  )
}
