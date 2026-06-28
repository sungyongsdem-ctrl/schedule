'use client'

import { Schedule } from '@/types'
import ScheduleCard from './ScheduleCard'

interface Props {
  schedules: Schedule[]
  onSelectSchedule: (schedule: Schedule) => void
  onRefresh: () => void
}

const TYPE_LABELS = {
  DAILY: '일일',
  PERIOD: '기간',
  RECURRING: '반복',
  SPECIAL: '특별',
}

export default function ScheduleList({ schedules, onSelectSchedule, onRefresh }: Props) {
  if (schedules.length === 0) {
    return (
      <div className="flex flex-col items-center justify-center py-16 text-gray-400">
        <svg className="w-16 h-16 mb-3 opacity-30" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1}
            d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
        </svg>
        <p className="text-sm">이 기간에 일정이 없습니다</p>
        <p className="text-xs mt-1">+ 버튼으로 일정을 추가하세요</p>
      </div>
    )
  }

  return (
    <div className="space-y-3">
      {schedules.map((schedule) => (
        <ScheduleCard
          key={schedule.id}
          schedule={schedule}
          onSelect={() => onSelectSchedule(schedule)}
          onRefresh={onRefresh}
        />
      ))}
    </div>
  )
}

export { TYPE_LABELS }
