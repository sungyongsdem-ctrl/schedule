'use client'

import { useState } from 'react'
import { scheduleApi, friendApi } from '@/lib/api'
import { ScheduleType, RecurringType, Friend } from '@/types'
import { useAuthStore } from '@/store/auth'
import { format } from 'date-fns'
import axios from 'axios'

interface Props {
  onClose: () => void
  onCreated: () => void
}

const COLORS = ['#3b5bf7', '#7c3aed', '#9333ea', '#ec4899', '#10b981', '#f59e0b', '#ef4444', '#06b6d4']

const TYPE_OPTIONS = [
  { value: 'DAILY', label: '일일 일정', desc: '특정 날짜의 일정' },
  { value: 'PERIOD', label: '기간 일정(프로젝트)', desc: '시작~종료 기간의 프로젝트' },
  { value: 'RECURRING', label: '반복 일정', desc: '주간/월간/연간 반복' },
  { value: 'SPECIAL', label: '특별 일정', desc: '생일, 기념일 등' },
]

export default function ScheduleModal({ onClose, onCreated }: Props) {
  const { isLoggedIn, _hydrated } = useAuthStore()
  const [step, setStep] = useState<'form' | 'invite'>('form')
  const [friends, setFriends] = useState<Friend[]>([])
  const [selectedFriendIds, setSelectedFriendIds] = useState<number[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const today = format(new Date(), 'yyyy-MM-dd')
  const [form, setForm] = useState({
    title: '',
    description: '',
    type: 'DAILY' as ScheduleType,
    startDate: today,
    endDate: today,
    startTime: '',
    endTime: '',
    recurringType: 'WEEKLY' as RecurringType,
    recurringEndDate: '',
    location: '',
    color: COLORS[0],
  })

  const set = (k: string, v: string) => setForm((p) => ({ ...p, [k]: v }))

  const handleSubmit = async () => {
    if (_hydrated && !isLoggedIn) { setError('로그인 후 일정을 만들 수 있습니다'); return }
    if (!form.title.trim()) { setError('제목을 입력하세요'); return }
    setLoading(true)
    setError('')
    try {
      const payload = {
        ...form,
        invitedUserIds: selectedFriendIds,
        endDate: form.type === 'DAILY' ? form.startDate : form.endDate,
        recurringType: form.type === 'RECURRING' ? form.recurringType : undefined,
        recurringEndDate: form.type === 'RECURRING' ? form.recurringEndDate : undefined,
      }
      await scheduleApi.create(payload)
      onCreated()
      onClose()
    } catch (e: unknown) {
      if (axios.isAxiosError(e)) {
        const msg = e.response?.data?.message || e.response?.statusText || '일정 생성 실패'
        setError(msg)
      } else {
        setError('일정 생성 실패')
      }
    } finally {
      setLoading(false)
    }
  }

  const goToInvite = async () => {
    if (_hydrated && !isLoggedIn) { setError('로그인 후 이용할 수 있습니다'); return }
    if (!form.title.trim()) { setError('제목을 입력하세요'); return }
    setError('')
    try {
      const res = await friendApi.getAll()
      setFriends(res.data)
      setStep('invite')
    } catch {}
  }

  const toggleFriend = (id: number) =>
    setSelectedFriendIds((p) => p.includes(id) ? p.filter((x) => x !== id) : [...p, id])

  return (
    <div className="fixed inset-0 z-50 flex items-end">
      <div className="absolute inset-0 bg-black/40" onClick={onClose} />
      <div className="relative w-full bg-white rounded-t-3xl max-h-[90vh] flex flex-col">
        {/* Handle */}
        <div className="flex justify-center pt-3 pb-1">
          <div className="w-10 h-1 rounded-full bg-gray-300" />
        </div>

        <div className="flex items-center justify-between px-5 py-3 border-b border-gray-100">
          <h2 className="text-lg font-bold text-gray-800">
            {step === 'form' ? '일정 만들기' : '친구 초대'}
          </h2>
          <button onClick={onClose} className="text-gray-400 hover:text-gray-600">
            <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        <div className="overflow-y-auto flex-1 px-5 py-4">
          {_hydrated && !isLoggedIn && (
            <div className="mb-4 bg-amber-50 border border-amber-200 rounded-xl px-4 py-3 flex items-center gap-2">
              <svg className="w-5 h-5 text-amber-500 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 9v2m0 4h.01M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z" />
              </svg>
              <p className="text-sm text-amber-700 font-medium">
                일정을 저장하려면 <span className="font-bold">관리 탭에서 로그인</span>이 필요합니다
              </p>
            </div>
          )}
          {step === 'form' ? (
            <div className="space-y-4">
              {/* Type selector */}
              <div className="grid grid-cols-2 gap-2">
                {TYPE_OPTIONS.map((t) => (
                  <button
                    key={t.value}
                    onClick={() => set('type', t.value)}
                    className={`p-3 rounded-xl text-left border-2 transition-all ${
                      form.type === t.value ? 'border-sapphire-500 bg-sapphire-50' : 'border-gray-200 hover:border-gray-300'
                    }`}
                  >
                    <p className={`text-sm font-semibold ${form.type === t.value ? 'text-sapphire-700' : 'text-gray-700'}`}>
                      {t.label}
                    </p>
                    <p className="text-[10px] text-gray-400 mt-0.5">{t.desc}</p>
                  </button>
                ))}
              </div>

              {/* Title */}
              <div>
                <label className="text-xs font-semibold text-gray-500 mb-1 block">제목 *</label>
                <input className="input-field" placeholder="일정 제목" value={form.title} onChange={(e) => set('title', e.target.value)} />
              </div>

              {/* Description */}
              <div>
                <label className="text-xs font-semibold text-gray-500 mb-1 block">설명</label>
                <textarea
                  className="input-field h-20 resize-none"
                  placeholder="상세 내용"
                  value={form.description}
                  onChange={(e) => set('description', e.target.value)}
                />
              </div>

              {/* Dates */}
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="text-xs font-semibold text-gray-500 mb-1 block">시작일</label>
                  <input type="date" className="input-field" value={form.startDate} onChange={(e) => set('startDate', e.target.value)} />
                </div>
                {form.type !== 'DAILY' && (
                  <div>
                    <label className="text-xs font-semibold text-gray-500 mb-1 block">종료일</label>
                    <input type="date" className="input-field" value={form.endDate} onChange={(e) => set('endDate', e.target.value)} />
                  </div>
                )}
              </div>

              {/* Times */}
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="text-xs font-semibold text-gray-500 mb-1 block">시작시간</label>
                  <input type="time" className="input-field" value={form.startTime} onChange={(e) => set('startTime', e.target.value)} />
                </div>
                <div>
                  <label className="text-xs font-semibold text-gray-500 mb-1 block">종료시간</label>
                  <input type="time" className="input-field" value={form.endTime} onChange={(e) => set('endTime', e.target.value)} />
                </div>
              </div>

              {/* Recurring options */}
              {form.type === 'RECURRING' && (
                <div className="space-y-3">
                  <div>
                    <label className="text-xs font-semibold text-gray-500 mb-1 block">반복 주기</label>
                    <div className="flex gap-2">
                      {(['WEEKLY', 'MONTHLY', 'YEARLY'] as RecurringType[]).map((r) => (
                        <button
                          key={r}
                          onClick={() => set('recurringType', r)}
                          className={`flex-1 py-2 rounded-lg text-sm font-medium border-2 transition-all ${
                            form.recurringType === r ? 'border-sapphire-500 bg-sapphire-50 text-sapphire-700' : 'border-gray-200 text-gray-600'
                          }`}
                        >
                          {r === 'WEEKLY' ? '주간' : r === 'MONTHLY' ? '월간' : '연간'}
                        </button>
                      ))}
                    </div>
                  </div>
                  <div>
                    <label className="text-xs font-semibold text-gray-500 mb-1 block">반복 종료일</label>
                    <input type="date" className="input-field" value={form.recurringEndDate} onChange={(e) => set('recurringEndDate', e.target.value)} />
                  </div>
                </div>
              )}

              {/* Location */}
              <div>
                <label className="text-xs font-semibold text-gray-500 mb-1 block">장소</label>
                <input className="input-field" placeholder="장소 입력" value={form.location} onChange={(e) => set('location', e.target.value)} />
              </div>

              {/* Color */}
              <div>
                <label className="text-xs font-semibold text-gray-500 mb-2 block">색상</label>
                <div className="flex gap-2 flex-wrap">
                  {COLORS.map((c) => (
                    <button
                      key={c}
                      onClick={() => set('color', c)}
                      className="w-8 h-8 rounded-full transition-transform hover:scale-110"
                      style={{ backgroundColor: c, outline: form.color === c ? `3px solid ${c}` : 'none', outlineOffset: '2px' }}
                    />
                  ))}
                </div>
              </div>

              {error && <p className="text-red-500 text-sm">{error}</p>}
            </div>
          ) : (
            <div className="space-y-3">
              <p className="text-sm text-gray-500">초대할 친구를 선택하세요</p>
              {friends.length === 0 ? (
                <p className="text-center text-gray-400 py-8 text-sm">등록된 친구가 없습니다</p>
              ) : (
                friends.map((f) => (
                  <div
                    key={f.id}
                    className={`flex items-center gap-3 p-3 rounded-xl border-2 cursor-pointer transition-all ${
                      selectedFriendIds.includes(f.user.id) ? 'border-sapphire-500 bg-sapphire-50' : 'border-gray-200'
                    }`}
                    onClick={() => toggleFriend(f.user.id)}
                  >
                    <div className="w-10 h-10 rounded-full bg-sapphire-100 flex items-center justify-center text-sapphire-700 font-bold">
                      {f.user.name[0]}
                    </div>
                    <div className="flex-1">
                      <p className="font-medium text-gray-800">{f.user.name}</p>
                      <p className="text-xs text-gray-500">{f.user.phone}</p>
                    </div>
                    {selectedFriendIds.includes(f.user.id) && (
                      <svg className="w-5 h-5 text-sapphire-600" fill="currentColor" viewBox="0 0 24 24">
                        <path d="M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z" />
                      </svg>
                    )}
                  </div>
                ))
              )}
            </div>
          )}
        </div>

        <div className="px-5 py-4 border-t border-gray-100 flex gap-3">
          {step === 'form' ? (
            <>
              <button className="btn-secondary flex-1" onClick={goToInvite}>친구 초대</button>
              <button className="btn-primary flex-1" onClick={handleSubmit} disabled={loading}>
                {loading ? '저장 중...' : '일정 저장'}
              </button>
            </>
          ) : (
            <>
              <button className="btn-secondary flex-1" onClick={() => setStep('form')}>이전</button>
              <button className="btn-primary flex-1" onClick={handleSubmit} disabled={loading}>
                {loading ? '저장 중...' : `저장 (${selectedFriendIds.length}명 초대)`}
              </button>
            </>
          )}
        </div>
      </div>
    </div>
  )
}
