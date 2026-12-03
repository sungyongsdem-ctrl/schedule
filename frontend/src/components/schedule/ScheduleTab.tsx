'use client'

import { useState, useEffect, useCallback } from 'react'
import { useScheduleStore } from '@/store/schedule'
import { useAuthStore } from '@/store/auth'
import { authApi, scheduleApi } from '@/lib/api'
import { Schedule, ViewMode } from '@/types'
import { format, startOfWeek, endOfWeek, startOfMonth, endOfMonth, getWeek, startOfYear, endOfYear } from 'date-fns'
import { enUS, ko } from 'date-fns/locale'
import { useLanguageStore } from '@/store/language'
import { useTranslation } from '@/lib/i18n'
import ScheduleList from './ScheduleList'
import ScheduleDailyList from './ScheduleDailyList'
import ScheduleModal from './ScheduleModal'
import ChatDrawer from '../chat/ChatDrawer'

interface Props {
  onUnauthenticated: () => void
}

export default function ScheduleTab({ onUnauthenticated }: Props) {
  const language = useLanguageStore((state) => state.language)
  const t = useTranslation()
  const dateLocale = language === 'ko' ? ko : enUS
  const { viewMode, currentDate, setViewMode, setCurrentDate, schedules, setSchedules, navigatePrev, navigateNext } = useScheduleStore()
  const logout = useAuthStore((state) => state.logout)
  const [showCreateModal, setShowCreateModal] = useState(false)
  const [chatSchedule, setChatSchedule] = useState<Schedule | null>(null)
  const [sessionChecked, setSessionChecked] = useState(false)
  const [sessionError, setSessionError] = useState(false)
  const [sessionCheckAttempt, setSessionCheckAttempt] = useState(0)

  useEffect(() => {
    let active = true
    authApi.checkSession()
      .then(({ data }) => {
        if (!active) return
        if (data.authenticated) setSessionChecked(true)
        else {
          logout()
          onUnauthenticated()
        }
      })
      .catch(() => {
        if (active) setSessionError(true)
      })
    return () => { active = false }
  }, [logout, onUnauthenticated, sessionCheckAttempt])

  const fetchSchedules = useCallback(async () => {
    if (!sessionChecked) return
    try {
      let startDate: string, endDate: string
      if (viewMode === 'DAY') {
        startDate = format(currentDate, 'yyyy-MM-dd')
        endDate = startDate
      } else if (viewMode === 'WEEK') {
        startDate = format(startOfWeek(currentDate, { weekStartsOn: 1 }), 'yyyy-MM-dd')
        endDate = format(endOfWeek(currentDate, { weekStartsOn: 1 }), 'yyyy-MM-dd')
      } else if (viewMode === 'MONTH') {
        startDate = format(startOfMonth(currentDate), 'yyyy-MM-dd')
        endDate = format(endOfMonth(currentDate), 'yyyy-MM-dd')
      } else {
        startDate = format(startOfYear(currentDate), 'yyyy-MM-dd')
        endDate = format(endOfYear(currentDate), 'yyyy-MM-dd')
      }
      const res = await scheduleApi.getAll({ startDate, endDate })
      setSchedules(res.data)
    } catch {}
  }, [viewMode, currentDate, setSchedules, sessionChecked])

  useEffect(() => { fetchSchedules() }, [fetchSchedules])

  const resetSelectedDay = async () => {
    if (viewMode !== 'DAY') return
    const dateLabel = format(currentDate, 'yyyy-MM-dd')
    if (!window.confirm(t('{date}에 생성된 일정을 모두 삭제할까요?', { date: dateLabel }))) return
    try {
      await scheduleApi.resetDay(dateLabel)
      setSchedules([])
      await fetchSchedules()
    } catch {}
  }

  const getHeaderLabel = () => {
    if (viewMode === 'DAY') {
      return format(currentDate, language === 'ko' ? 'yyyy년 MM월 dd일 (E)' : 'EEE, MMM d, yyyy', { locale: dateLocale })
    }
    if (viewMode === 'WEEK') {
      const week = getWeek(currentDate, { weekStartsOn: 1 })
      return language === 'ko'
        ? `${format(currentDate, 'yyyy년 MM월', { locale: ko })} ${week}주`
        : `Week ${week} of ${format(currentDate, 'MMM yyyy', { locale: enUS })}`
    }
    if (viewMode === 'MONTH') {
      return format(currentDate, language === 'ko' ? 'yyyy년 MM월' : 'MMMM yyyy', { locale: dateLocale })
    }
    return format(currentDate, language === 'ko' ? 'yyyy년' : 'yyyy', { locale: dateLocale })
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
        return language === 'ko'
          ? `${format(dt, 'M')}월${week}주`
          : `W${week} ${format(dt, 'MMM', { locale: enUS })}`
      }
      return [
        { label: w(prevW), date: prevW },
        { label: w(d), date: d },
        { label: w(nextW), date: nextW },
      ]
    }
    if (viewMode === 'MONTH') {
      const prevM = new Date(d); prevM.setMonth(d.getMonth() - 1)
      const nextM = new Date(d); nextM.setMonth(d.getMonth() + 1)
      return [
        { label: format(prevM, language === 'ko' ? 'M월' : 'MMM', { locale: dateLocale }), date: prevM },
        { label: format(d, language === 'ko' ? 'M월' : 'MMM', { locale: dateLocale }), date: d },
        { label: format(nextM, language === 'ko' ? 'M월' : 'MMM', { locale: dateLocale }), date: nextM },
      ]
    }
    const prevY = new Date(d); prevY.setFullYear(d.getFullYear() - 1)
    const nextY = new Date(d); nextY.setFullYear(d.getFullYear() + 1)
    return [
      { label: format(prevY, language === 'ko' ? 'Y년' : 'yyyy', { locale: dateLocale }), date: prevY },
      { label: format(d, language === 'ko' ? 'Y년' : 'yyyy', { locale: dateLocale }), date: d },
      { label: format(nextY, language === 'ko' ? 'Y년' : 'yyyy', { locale: dateLocale }), date: nextY },
    ]
  }

  const shortcuts = getShortcutDates()
  const isCurrent = (date: Date) => {
    if (viewMode === 'DAY') return format(date, 'yyyy-MM-dd') === format(currentDate, 'yyyy-MM-dd')
    if (viewMode === 'WEEK') return getWeek(date) === getWeek(currentDate)
    if (viewMode === 'MONTH') return date.getMonth() === currentDate.getMonth() && date.getFullYear() === currentDate.getFullYear()
    return date.getFullYear() === currentDate.getFullYear()
  }

  if (!sessionChecked) {
    return (
      <div className="flex h-full flex-col items-center justify-center gap-3 bg-gray-50 px-6 text-center text-sm text-gray-600">
        <p>{t(sessionError ? '로그인 상태를 확인하지 못했습니다.' : '로그인 상태를 확인하고 있습니다...')}</p>
        {sessionError && (
          <button
            className="btn-secondary"
            onClick={() => {
              setSessionError(false)
              setSessionCheckAttempt((attempt) => attempt + 1)
            }}
          >
            {t('다시 시도')}
          </button>
        )}
      </div>
    )
  }

  return (
    <div className="flex flex-col h-full bg-gray-50">
      {/* Header */}
      <div className="gradient-sapphire text-white px-4 pt-12 pb-4">
        <div className="flex items-center justify-between mb-4">
          <h1 className="text-xl font-bold">{t('나의 일정')}</h1>
          <div className="flex items-center gap-2">
            {viewMode === 'DAY' && (
              <button
                type="button"
                onClick={() => void resetSelectedDay()}
                className="rounded-lg px-2 py-1.5 text-xs font-medium text-white/90 hover:bg-white/10"
              >
                {t('초기화')}
              </button>
            )}
            <button
              onClick={() => setShowCreateModal(true)}
              className="w-8 h-8 rounded-full bg-white/20 hover:bg-white/30 flex items-center justify-center transition-colors"
            >
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
              </svg>
            </button>
          </div>
        </div>

        {/* View mode selector */}
        <div className="flex gap-1 bg-white/10 rounded-xl p-1 mb-3">
          {(['DAY', 'WEEK', 'MONTH', 'YEAR'] as ViewMode[]).map((mode) => (
            <button
              key={mode}
              onClick={() => setViewMode(mode)}
              className={`flex-1 py-1.5 rounded-lg text-sm font-medium transition-all ${
                viewMode === mode ? 'bg-white text-sapphire-700' : 'text-white/80 hover:text-white'
              }`}
            >
              {t(mode === 'DAY' ? '일별' : mode === 'WEEK' ? '주별' : mode === 'MONTH' ? '월별' : '년별')}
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
        {viewMode === 'DAY' ? (
          <ScheduleDailyList
            schedules={schedules}
            onSelectSchedule={(s) => setChatSchedule(s)}
            onRefresh={fetchSchedules}
          />
        ) : (
          <ScheduleList
            schedules={schedules}
            onSelectSchedule={(s) => setChatSchedule(s)}
            onRefresh={fetchSchedules}
          />
        )}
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
