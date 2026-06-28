'use client'

import { Schedule } from '@/types'
import { format, parseISO } from 'date-fns'
import { ko } from 'date-fns/locale'

interface Props {
  schedule: Schedule
  onSelect: () => void
  onRefresh: () => void
}

const TYPE_CONFIG = {
  DAILY:     { label: '일일', className: 'badge-daily',     color: '#3b5bf7' },
  PERIOD:    { label: '기간', className: 'badge-period',    color: '#7c3aed' },
  RECURRING: { label: '반복', className: 'badge-recurring', color: '#9333ea' },
  SPECIAL:   { label: '특별', className: 'badge-special',   color: '#ec4899' },
}

export default function ScheduleCard({ schedule, onSelect }: Props) {
  const cfg = TYPE_CONFIG[schedule.type]
  const color = schedule.color || cfg.color

  return (
    <div
      className="card p-4 cursor-pointer hover:shadow-md transition-all active:scale-[0.99]"
      onClick={onSelect}
    >
      <div className="flex items-start gap-3">
        {/* Color strip */}
        <div className="w-1 rounded-full self-stretch min-h-[40px]" style={{ backgroundColor: color }} />

        <div className="flex-1 min-w-0">
          <div className="flex items-center gap-2 mb-1">
            <span className={`text-[10px] font-semibold px-2 py-0.5 rounded-full ${cfg.className}`}>
              {cfg.label}
            </span>
            {schedule.participants.length > 1 && (
              <span className="text-[10px] bg-green-100 text-green-700 border border-green-200 font-semibold px-2 py-0.5 rounded-full">
                그룹
              </span>
            )}
            {schedule.type === 'PERIOD' && schedule.progress !== undefined && (
              <span className="ml-auto text-xs font-bold text-sapphire-600">{schedule.progress}%</span>
            )}
          </div>

          <h3 className="font-semibold text-gray-800 truncate">{schedule.title}</h3>

          <div className="flex items-center gap-2 mt-1 text-xs text-gray-500">
            <svg className="w-3.5 h-3.5 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2}
                d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
            </svg>
            <span>
              {format(parseISO(schedule.startDate), 'MM/dd', { locale: ko })}
              {schedule.startTime && ` ${schedule.startTime}`}
              {schedule.endDate && schedule.endDate !== schedule.startDate && (
                <> ~ {format(parseISO(schedule.endDate), 'MM/dd', { locale: ko })}
                  {schedule.endTime && ` ${schedule.endTime}`}
                </>
              )}
            </span>
          </div>

          {schedule.location && (
            <div className="flex items-center gap-1 mt-0.5 text-xs text-gray-500">
              <svg className="w-3.5 h-3.5 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2}
                  d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z" />
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 11a3 3 0 11-6 0 3 3 0 016 0z" />
              </svg>
              <span className="truncate">{schedule.location}</span>
            </div>
          )}

          {schedule.type === 'PERIOD' && schedule.progress !== undefined && (
            <div className="mt-2">
              <div className="progress-bar">
                <div className="progress-fill" style={{ width: `${schedule.progress}%` }} />
              </div>
            </div>
          )}

          {schedule.participants.length > 0 && (
            <div className="flex items-center gap-1 mt-2">
              <div className="flex -space-x-1">
                {schedule.participants.slice(0, 4).map((p) => (
                  <div
                    key={p.id}
                    className="w-5 h-5 rounded-full bg-sapphire-200 border-2 border-white flex items-center justify-center text-[8px] text-sapphire-700 font-bold"
                    title={p.name}
                  >
                    {p.name[0]}
                  </div>
                ))}
                {schedule.participants.length > 4 && (
                  <div className="w-5 h-5 rounded-full bg-gray-200 border-2 border-white flex items-center justify-center text-[8px] text-gray-600">
                    +{schedule.participants.length - 4}
                  </div>
                )}
              </div>
              {schedule.chatRoomId && (
                <svg className="w-3.5 h-3.5 text-green-500 ml-1" fill="currentColor" viewBox="0 0 24 24">
                  <path d="M20 2H4c-1.1 0-2 .9-2 2v18l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2z" />
                </svg>
              )}
            </div>
          )}
        </div>

        <svg className="w-5 h-5 text-gray-300 flex-shrink-0 mt-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
        </svg>
      </div>
    </div>
  )
}
