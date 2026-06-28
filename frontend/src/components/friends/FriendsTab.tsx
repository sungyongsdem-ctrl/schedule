'use client'

import { useState, useEffect, useCallback } from 'react'
import { Friend } from '@/types'
import { friendApi } from '@/lib/api'

export default function FriendsTab() {
  const [friends, setFriends] = useState<Friend[]>([])
  const [showAdd, setShowAdd] = useState(false)
  const [searchPhone, setSearchPhone] = useState('')
  const [addForm, setAddForm] = useState({ phone: '', name: '' })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const fetchFriends = useCallback(async () => {
    try {
      const res = await friendApi.getAll()
      setFriends(res.data)
    } catch {}
  }, [])

  useEffect(() => { fetchFriends() }, [fetchFriends])

  const filtered = friends.filter((f) =>
    f.user.name.includes(searchPhone) || f.user.phone.includes(searchPhone)
  )

  const handleAdd = async () => {
    if (!addForm.phone.trim() || !addForm.name.trim()) {
      setError('이름과 전화번호를 입력하세요')
      return
    }
    setLoading(true)
    setError('')
    try {
      await friendApi.add(addForm)
      await fetchFriends()
      setShowAdd(false)
      setAddForm({ phone: '', name: '' })
    } catch (e: unknown) {
      const msg = (e as { response?: { data?: { message?: string } } })?.response?.data?.message || '친구 추가 실패'
      setError(msg)
    } finally {
      setLoading(false)
    }
  }

  const handleRemove = async (friendId: number) => {
    if (!confirm('친구를 삭제하시겠습니까?')) return
    try {
      await friendApi.remove(friendId)
      setFriends((p) => p.filter((f) => f.id !== friendId))
    } catch {}
  }

  return (
    <div className="flex flex-col h-full bg-gray-50">
      {/* Header */}
      <div className="gradient-sapphire text-white px-4 pt-12 pb-4">
        <div className="flex items-center justify-between mb-4">
          <h1 className="text-xl font-bold">친구 목록</h1>
          <button
            onClick={() => { setShowAdd(true); setError('') }}
            className="w-8 h-8 rounded-full bg-white/20 hover:bg-white/30 flex items-center justify-center transition-colors"
          >
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z" />
            </svg>
          </button>
        </div>

        {/* Search */}
        <div className="relative">
          <svg className="w-4 h-4 text-white/50 absolute left-3 top-1/2 -translate-y-1/2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
          </svg>
          <input
            className="w-full bg-white/15 text-white placeholder-white/50 rounded-xl pl-9 pr-4 py-2.5 text-sm focus:outline-none focus:bg-white/25"
            placeholder="이름 또는 전화번호 검색"
            value={searchPhone}
            onChange={(e) => setSearchPhone(e.target.value)}
          />
        </div>
      </div>

      {/* Friends list */}
      <div className="flex-1 overflow-y-auto px-4 py-3">
        <p className="text-xs text-gray-400 font-medium mb-2">총 {friends.length}명</p>
        {filtered.length === 0 ? (
          <div className="flex flex-col items-center justify-center py-16 text-gray-400">
            <svg className="w-16 h-16 mb-3 opacity-30" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1}
                d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
            </svg>
            <p className="text-sm">친구가 없습니다</p>
            <p className="text-xs mt-1">+ 버튼으로 친구를 추가하세요</p>
          </div>
        ) : (
          <div className="space-y-2">
            {filtered.map((friend) => (
              <div key={friend.id} className="card px-4 py-3 flex items-center gap-3">
                <div className="w-12 h-12 rounded-full bg-gradient-to-br from-sapphire-400 to-sapphire-600 flex items-center justify-center text-white text-lg font-bold flex-shrink-0">
                  {friend.user.name[0]}
                </div>
                <div className="flex-1 min-w-0">
                  <p className="font-semibold text-gray-800">{friend.user.name}</p>
                  <p className="text-sm text-gray-500">{friend.user.phone}</p>
                </div>
                <button
                  onClick={() => handleRemove(friend.id)}
                  className="text-gray-300 hover:text-red-400 transition-colors p-1"
                >
                  <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                  </svg>
                </button>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Add friend modal */}
      {showAdd && (
        <div className="fixed inset-0 z-50 flex items-end">
          <div className="absolute inset-0 bg-black/40" onClick={() => setShowAdd(false)} />
          <div className="relative w-full bg-white rounded-t-3xl p-6">
            <div className="flex justify-center mb-4">
              <div className="w-10 h-1 rounded-full bg-gray-300" />
            </div>
            <h3 className="text-lg font-bold text-gray-800 mb-4">친구 추가</h3>

            <div className="space-y-3">
              <div>
                <label className="text-xs font-semibold text-gray-500 mb-1 block">이름 *</label>
                <input
                  className="input-field"
                  placeholder="친구 이름"
                  value={addForm.name}
                  onChange={(e) => setAddForm((p) => ({ ...p, name: e.target.value }))}
                />
              </div>
              <div>
                <label className="text-xs font-semibold text-gray-500 mb-1 block">전화번호 *</label>
                <input
                  className="input-field"
                  placeholder="010-0000-0000"
                  type="tel"
                  value={addForm.phone}
                  onChange={(e) => setAddForm((p) => ({ ...p, phone: e.target.value }))}
                />
              </div>
              {error && <p className="text-red-500 text-sm">{error}</p>}
            </div>

            <div className="flex gap-3 mt-5">
              <button className="btn-secondary flex-1" onClick={() => setShowAdd(false)}>취소</button>
              <button className="btn-primary flex-1" onClick={handleAdd} disabled={loading}>
                {loading ? '추가 중...' : '친구 추가'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
