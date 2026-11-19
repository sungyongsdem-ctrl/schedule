'use client'

import { useState } from 'react'
import { authApi } from '@/lib/api'
import { useTranslation } from '@/lib/i18n'

interface Props {
  onBack: () => void
  onSuccess: () => void
}

export default function RegisterForm({ onBack, onSuccess }: Props) {
  const t = useTranslation()
  const [form, setForm] = useState({
    userId: '',
    userSeCd: '',
    userNm: '',
    password: '',
    confirmPassword: '',
  })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const set = (key: keyof typeof form, value: string) =>
    setForm((previous) => ({ ...previous, [key]: value }))

  const handleRegister = async () => {
    if (!form.userId || !form.userSeCd || !form.userNm || !form.password) {
      setError(t('필수 항목을 입력하세요'))
      return
    }
    if (form.userId.length > 20) { setError(t('아이디는 20자 이하여야 합니다')); return }
    if (form.userNm.length > 100) { setError(t('이름은 100자 이하여야 합니다')); return }
    if (form.password !== form.confirmPassword) { setError(t('비밀번호가 일치하지 않습니다')); return }
    if (form.password.length < 6) { setError(t('비밀번호는 6자 이상이어야 합니다')); return }

    setLoading(true)
    setError('')
    try {
      await authApi.register({
        userId: form.userId,
        userSeCd: form.userSeCd,
        userNm: form.userNm,
        password: form.password,
      })
      onSuccess()
    } catch (e: unknown) {
      const requestError = e as {
        response?: { data?: { message?: string } }
        request?: unknown
      }
      const msg = requestError.response?.data?.message
        || (requestError.request
          ? t('서버에 연결할 수 없습니다. 백엔드 실행 상태와 API 주소를 확인하세요.')
          : t('회원가입 요청을 처리하지 못했습니다.'))
      setError(t(msg))
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="flex flex-col h-full bg-gray-50">
      <div className="gradient-sapphire text-white px-4 pt-12 pb-6 flex items-center gap-3">
        <button onClick={onBack} className="p-1.5 hover:bg-white/10 rounded-lg">
          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
          </svg>
        </button>
        <h1 className="text-xl font-bold">{t('회원가입')}</h1>
      </div>

      <div className="flex-1 overflow-y-auto px-6 py-6 space-y-4">
        <div>
          <label htmlFor="register-user-id" className="text-xs font-semibold text-gray-500 mb-1 block">{t('사용자 ID *')}</label>
          <input
            id="register-user-id"
            className="input-field"
            placeholder={t('20자 이내')}
            maxLength={20}
            autoComplete="username"
            value={form.userId}
            onChange={(e) => set('userId', e.target.value)}
          />
        </div>
        <div>
          <label htmlFor="register-user-type" className="text-xs font-semibold text-gray-500 mb-1 block">{t('사용자 구분 *')}</label>
          <select
            id="register-user-type"
            className="input-field"
            value={form.userSeCd}
            onChange={(e) => set('userSeCd', e.target.value)}
          >
            <option value="">{t('사용자 구분을 선택하세요')}</option>
            <option value="01">{t('사용자')}</option>
            <option value="02">{t('관리자')}</option>
          </select>
        </div>
        <div>
          <label htmlFor="register-user-name" className="text-xs font-semibold text-gray-500 mb-1 block">{t('이름 *')}</label>
          <input
            id="register-user-name"
            className="input-field"
            placeholder={t('이름')}
            maxLength={100}
            autoComplete="name"
            value={form.userNm}
            onChange={(e) => set('userNm', e.target.value)}
          />
        </div>
        <div>
          <label htmlFor="register-password" className="text-xs font-semibold text-gray-500 mb-1 block">{t('비밀번호 *')}</label>
          <input
            id="register-password"
            className="input-field"
            placeholder={t('6자 이상')}
            type="password"
            autoComplete="new-password"
            value={form.password}
            onChange={(e) => set('password', e.target.value)}
          />
        </div>
        <div>
          <label htmlFor="register-confirm-password" className="text-xs font-semibold text-gray-500 mb-1 block">{t('비밀번호 확인 *')}</label>
          <input
            id="register-confirm-password"
            className="input-field"
            placeholder={t('비밀번호 재입력')}
            type="password"
            autoComplete="new-password"
            value={form.confirmPassword}
            onChange={(e) => set('confirmPassword', e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && handleRegister()}
          />
        </div>
        {error && <p className="text-red-500 text-sm">{error}</p>}
        <button className="btn-primary w-full" onClick={handleRegister} disabled={loading}>
          {loading ? t('가입 중...') : t('회원가입')}
        </button>
      </div>
    </div>
  )
}
