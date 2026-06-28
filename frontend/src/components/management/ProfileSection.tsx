'use client'

import { useState } from 'react'
import { useAuthStore } from '@/store/auth'
import { authApi } from '@/lib/api'

export default function ProfileSection() {
  const { user, updateUser } = useAuthStore()
  const [editing, setEditing] = useState(false)
  const [form, setForm] = useState({
    name: user?.name || '',
    phone: user?.phone || '',
    birthDate: user?.birthDate || '',
    address: user?.address || '',
    email: user?.email || '',
  })
  const [loading, setLoading] = useState(false)

  const handleSave = async () => {
    setLoading(true)
    try {
      const res = await authApi.updateProfile(form)
      updateUser(res.data)
      setEditing(false)
    } finally { setLoading(false) }
  }

  const set = (k: string, v: string) => setForm((p) => ({ ...p, [k]: v }))

  return (
    <div className="card p-4">
      <div className="flex items-center justify-between mb-4">
        <h3 className="font-semibold text-gray-800">나의 정보</h3>
        {!editing ? (
          <button onClick={() => setEditing(true)} className="text-sapphire-600 text-sm font-medium">수정</button>
        ) : (
          <div className="flex gap-2">
            <button onClick={() => setEditing(false)} className="text-gray-400 text-sm">취소</button>
            <button onClick={handleSave} disabled={loading} className="text-sapphire-600 text-sm font-medium">
              {loading ? '저장 중...' : '저장'}
            </button>
          </div>
        )}
      </div>

      {/* Avatar */}
      <div className="flex items-center gap-4 mb-4">
        <div className="w-16 h-16 rounded-full bg-gradient-to-br from-sapphire-400 to-sapphire-600 flex items-center justify-center text-white text-2xl font-bold">
          {user?.name?.[0] || '?'}
        </div>
        <div>
          <p className="font-bold text-gray-800">{user?.name}</p>
          <p className="text-sm text-gray-500">{user?.phone}</p>
        </div>
      </div>

      <div className="space-y-3">
        {[
          { label: '이름', key: 'name', type: 'text' },
          { label: '전화번호', key: 'phone', type: 'tel' },
          { label: '이메일', key: 'email', type: 'email' },
          { label: '생년월일', key: 'birthDate', type: 'date' },
          { label: '주소', key: 'address', type: 'text' },
        ].map((f) => (
          <div key={f.key} className="flex items-center gap-3">
            <span className="text-xs text-gray-400 w-16 flex-shrink-0">{f.label}</span>
            {editing ? (
              <input
                className="flex-1 text-sm text-gray-800 border-b border-gray-200 focus:outline-none focus:border-sapphire-500 py-1"
                type={f.type}
                value={form[f.key as keyof typeof form]}
                onChange={(e) => set(f.key, e.target.value)}
              />
            ) : (
              <span className="text-sm text-gray-700 flex-1">
                {user?.[f.key as keyof typeof user] || '-'}
              </span>
            )}
          </div>
        ))}
      </div>
    </div>
  )
}
