'use client'

import { useState } from 'react'
import { authApi } from '@/lib/api'

interface Props {
  onBack: () => void
  onSuccess: () => void
}

export default function RegisterForm({ onBack, onSuccess }: Props) {
  const [form, setForm] = useState({ name: '', phone: '', password: '', confirmPassword: '', email: '' })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const set = (k: string, v: string) => setForm((p) => ({ ...p, [k]: v }))

  const handleRegister = async () => {
    if (!form.name || !form.phone || !form.password) { setError('필수 항목을 입력하세요'); return }
    if (form.password !== form.confirmPassword) { setError('비밀번호가 일치하지 않습니다'); return }
    if (form.password.length < 6) { setError('비밀번호는 6자 이상이어야 합니다'); return }
    setLoading(true); setError('')
    try {
      await authApi.register({ name: form.name, phone: form.phone, password: form.password, email: form.email || undefined })
      onSuccess()
    } catch (e: unknown) {
      const msg = (e as { response?: { data?: { message?: string } } })?.response?.data?.message || '회원가입 실패'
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
        <h1 className="text-xl font-bold">회원가입</h1>
      </div>

      <div className="flex-1 overflow-y-auto px-6 py-6 space-y-4">
        {[
          { label: '이름 *', key: 'name', placeholder: '실명 입력', type: 'text' },
          { label: '전화번호 *', key: 'phone', placeholder: '010-0000-0000', type: 'tel' },
          { label: '이메일', key: 'email', placeholder: '이메일 (선택)', type: 'email' },
          { label: '비밀번호 *', key: 'password', placeholder: '6자 이상', type: 'password' },
          { label: '비밀번호 확인 *', key: 'confirmPassword', placeholder: '비밀번호 재입력', type: 'password' },
        ].map((f) => (
          <div key={f.key}>
            <label className="text-xs font-semibold text-gray-500 mb-1 block">{f.label}</label>
            <input
              className="input-field"
              placeholder={f.placeholder}
              type={f.type}
              value={form[f.key as keyof typeof form]}
              onChange={(e) => set(f.key, e.target.value)}
            />
          </div>
        ))}
        {error && <p className="text-red-500 text-sm">{error}</p>}
        <button className="btn-primary w-full" onClick={handleRegister} disabled={loading}>
          {loading ? '가입 중...' : '회원가입'}
        </button>
      </div>
    </div>
  )
}
