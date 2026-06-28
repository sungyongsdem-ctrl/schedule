'use client'

import { useState } from 'react'
import { authApi } from '@/lib/api'
import { useAuthStore } from '@/store/auth'

interface Props {
  onBack: () => void
  onSuccess: () => void
}

export default function LoginForm({ onBack, onSuccess }: Props) {
  const { setAuth } = useAuthStore()
  const [form, setForm] = useState({ phone: '', password: '' })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const handleLogin = async () => {
    if (!form.phone || !form.password) { setError('전화번호와 비밀번호를 입력하세요'); return }
    setLoading(true); setError('')
    try {
      const res = await authApi.login(form)
      setAuth(res.data.user, res.data.token)
      onSuccess()
    } catch (e: unknown) {
      const msg = (e as { response?: { data?: { message?: string } } })?.response?.data?.message || '로그인 실패'
      setError(msg)
    } finally { setLoading(false) }
  }

  return (
    <div className="flex flex-col h-full bg-gray-50">
      <div className="gradient-sapphire text-white px-4 pt-12 pb-6 flex items-center gap-3">
        <button onClick={onBack} className="p-1.5 hover:bg-white/10 rounded-lg">
          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
          </svg>
        </button>
        <h1 className="text-xl font-bold">로그인</h1>
      </div>

      <div className="flex-1 px-6 py-8 space-y-4">
        <div>
          <label className="text-xs font-semibold text-gray-500 mb-1 block">전화번호</label>
          <input className="input-field" placeholder="010-0000-0000" type="tel"
            value={form.phone} onChange={(e) => setForm((p) => ({ ...p, phone: e.target.value }))} />
        </div>
        <div>
          <label className="text-xs font-semibold text-gray-500 mb-1 block">비밀번호</label>
          <input className="input-field" placeholder="비밀번호" type="password"
            value={form.password} onChange={(e) => setForm((p) => ({ ...p, password: e.target.value }))}
            onKeyDown={(e) => e.key === 'Enter' && handleLogin()} />
        </div>
        {error && <p className="text-red-500 text-sm">{error}</p>}
        <button className="btn-primary w-full" onClick={handleLogin} disabled={loading}>
          {loading ? '로그인 중...' : '로그인'}
        </button>
      </div>
    </div>
  )
}
