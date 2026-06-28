'use client'

import { useState, useEffect, useRef, useCallback } from 'react'
import { Schedule, ChatMessage } from '@/types'
import { chatApi, scheduleApi } from '@/lib/api'
import { useAuthStore } from '@/store/auth'
import { format, parseISO } from 'date-fns'
import { ko } from 'date-fns/locale'
import api from '@/lib/api'

interface Props {
  schedule: Schedule
  onClose: () => void
}

export default function ChatDrawer({ schedule, onClose }: Props) {
  const { user } = useAuthStore()
  const [messages, setMessages] = useState<ChatMessage[]>([])
  const [input, setInput] = useState('')
  const [showProgressModal, setShowProgressModal] = useState(false)
  const [progressValue, setProgressValue] = useState(schedule.progress || 0)
  const [sending, setSending] = useState(false)
  const [currentProgress, setCurrentProgress] = useState(schedule.progress || 0)
  const bottomRef = useRef<HTMLDivElement>(null)
  const fileInputRef = useRef<HTMLInputElement>(null)
  const pollingRef = useRef<ReturnType<typeof setInterval> | null>(null)

  const roomId = schedule.chatRoomId

  const fetchMessages = useCallback(async () => {
    if (!roomId) return
    try {
      const res = await chatApi.getMessages(roomId)
      setMessages(res.data)
    } catch {}
  }, [roomId])

  useEffect(() => {
    fetchMessages()
    setTimeout(() => bottomRef.current?.scrollIntoView(), 150)
    if (roomId) {
      pollingRef.current = setInterval(fetchMessages, 3000)
    }
    return () => { if (pollingRef.current) clearInterval(pollingRef.current) }
  }, [roomId, fetchMessages])

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  const handleSend = async () => {
    if (!input.trim() || !roomId || sending) return
    setSending(true)
    try {
      await api.post(`/chat/rooms/${roomId}/messages`, { content: input.trim(), messageType: 'TEXT' })
      setInput('')
      await fetchMessages()
    } finally { setSending(false) }
  }

  const handleFileUpload = async (files: FileList | null) => {
    if (!files || !roomId) return
    const file = files[0]
    const messageType = file.type.startsWith('image/') ? 'IMAGE' : 'FILE'
    try {
      const form = new FormData()
      form.append('file', file)
      const uploadRes = await api.post(`/chat/rooms/${roomId}/files`, form, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      await api.post(`/chat/rooms/${roomId}/messages`, {
        content: file.name, messageType,
        fileUrl: uploadRes.data.url, fileName: file.name
      })
      await fetchMessages()
    } catch {}
  }

  const handleProgressUpdate = async () => {
    try {
      await scheduleApi.updateProgress(schedule.id, progressValue)
      await api.post(`/chat/rooms/${roomId}/messages`, {
        content: `프로젝트 진행률이 ${progressValue}%로 업데이트 되었습니다`,
        messageType: 'PROGRESS', progress: progressValue
      })
      setCurrentProgress(progressValue)
      setShowProgressModal(false)
      await fetchMessages()
    } catch {}
  }

  const canChat = schedule.participants.length >= 2

  return (
    <div className="fixed inset-0 z-50 flex flex-col bg-white">
      {/* Header */}
      <div className="gradient-sapphire text-white px-4 pt-12 pb-4">
        <div className="flex items-center gap-3 mb-2">
          <button onClick={onClose} className="p-1.5 hover:bg-white/10 rounded-lg">
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
            </svg>
          </button>
          <div className="flex-1 min-w-0">
            <h2 className="font-bold truncate">{schedule.title}</h2>
            <p className="text-xs text-white/70">{schedule.participants.length}명 참여</p>
          </div>
          {schedule.type === 'PERIOD' && (
            <button
              onClick={() => setShowProgressModal(true)}
              className="text-xs bg-white/20 hover:bg-white/30 px-3 py-1.5 rounded-lg font-medium"
            >
              진행률 {currentProgress}%
            </button>
          )}
        </div>

        {schedule.type === 'PERIOD' && (
          <div className="progress-bar mt-1">
            <div className="progress-fill" style={{ width: `${currentProgress}%` }} />
          </div>
        )}
      </div>

      {/* Participants */}
      <div className="px-4 py-2 bg-sapphire-50 border-b border-sapphire-100 flex items-center gap-2 overflow-x-auto">
        <span className="text-xs text-gray-500 flex-shrink-0">참여자:</span>
        {schedule.participants.map((p) => (
          <div key={p.id} className="flex items-center gap-1 flex-shrink-0">
            <div className="w-5 h-5 rounded-full bg-sapphire-200 flex items-center justify-center text-[8px] text-sapphire-700 font-bold">
              {p.name[0]}
            </div>
            <span className="text-xs text-gray-600">{p.name}</span>
          </div>
        ))}
      </div>

      {!canChat ? (
        <div className="flex-1 flex flex-col items-center justify-center text-gray-400 px-8 text-center">
          <svg className="w-16 h-16 mb-4 opacity-30" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1}
              d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
          </svg>
          <p className="text-sm font-medium">채팅을 시작하려면</p>
          <p className="text-xs mt-1">친구를 초대하여 일정을 공유하세요</p>
        </div>
      ) : (
        <>
          {/* Messages */}
          <div className="flex-1 overflow-y-auto px-4 py-4 space-y-3">
            {messages.length === 0 && (
              <div className="text-center text-gray-400 text-sm py-8">대화를 시작하세요</div>
            )}
            {messages.map((msg) => {
              const isMe = msg.sender.id === user?.id
              return (
                <div key={msg.id} className={`flex ${isMe ? 'justify-end' : 'justify-start'} gap-2`}>
                  {!isMe && (
                    <div className="w-8 h-8 rounded-full bg-sapphire-100 flex items-center justify-center text-sapphire-700 text-xs font-bold flex-shrink-0 mt-1">
                      {msg.sender.name[0]}
                    </div>
                  )}
                  <div className={`max-w-[75%] ${isMe ? 'items-end' : 'items-start'} flex flex-col gap-0.5`}>
                    {!isMe && <span className="text-xs text-gray-500 ml-1">{msg.sender.name}</span>}

                    {msg.messageType === 'PROGRESS' ? (
                      <div className="bg-amber-50 border border-amber-200 rounded-2xl px-4 py-3 text-sm text-amber-800 font-medium">
                        📊 {msg.content}
                      </div>
                    ) : msg.messageType === 'FILE' || msg.messageType === 'IMAGE' ? (
                      <div className={isMe ? 'chat-bubble-mine' : 'chat-bubble-other'}>
                        {msg.messageType === 'IMAGE' && msg.fileUrl ? (
                          <img src={msg.fileUrl} alt={msg.fileName || ''} className="rounded-lg max-w-full mb-1" />
                        ) : (
                          <a href={msg.fileUrl || '#'} target="_blank" rel="noreferrer"
                            className="flex items-center gap-2 text-sm underline">
                            <svg className="w-4 h-4 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2}
                                d="M15.172 7l-6.586 6.586a2 2 0 102.828 2.828l6.414-6.586a4 4 0 00-5.656-5.656l-6.415 6.585a6 6 0 108.486 8.486L20.5 13" />
                            </svg>
                            {msg.fileName}
                          </a>
                        )}
                      </div>
                    ) : (
                      <div className={isMe ? 'chat-bubble-mine' : 'chat-bubble-other'}>
                        <p className="text-sm whitespace-pre-wrap">{msg.content}</p>
                      </div>
                    )}

                    <span className="text-[10px] text-gray-400 px-1">
                      {format(parseISO(msg.createdAt), 'a h:mm', { locale: ko })}
                    </span>
                  </div>
                </div>
              )
            })}
            <div ref={bottomRef} />
          </div>

          {/* Input */}
          <div className="px-4 py-3 border-t border-gray-100 bg-white">
            <div className="flex items-end gap-2">
              <button
                onClick={() => fileInputRef.current?.click()}
                className="p-2 text-gray-400 hover:text-sapphire-600 transition-colors"
              >
                <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2}
                    d="M15.172 7l-6.586 6.586a2 2 0 102.828 2.828l6.414-6.586a4 4 0 00-5.656-5.656l-6.415 6.585a6 6 0 108.486 8.486L20.5 13" />
                </svg>
              </button>
              <input type="file" ref={fileInputRef} className="hidden"
                onChange={(e) => handleFileUpload(e.target.files)} />

              <div className="flex-1 bg-gray-100 rounded-2xl px-4 py-2.5">
                <textarea
                  className="w-full bg-transparent resize-none text-sm text-gray-800 placeholder-gray-400 focus:outline-none max-h-24"
                  placeholder="메시지를 입력하세요"
                  rows={1}
                  value={input}
                  onChange={(e) => setInput(e.target.value)}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter' && !e.shiftKey) {
                      e.preventDefault()
                      handleSend()
                    }
                  }}
                />
              </div>

              <button
                onClick={handleSend}
                disabled={!input.trim() || sending}
                className="w-10 h-10 rounded-full bg-sapphire-600 disabled:bg-gray-200 flex items-center justify-center transition-colors"
              >
                <svg className="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 19l9 2-9-18-9 18 9-2zm0 0v-8" />
                </svg>
              </button>
            </div>
          </div>
        </>
      )}

      {/* Progress Update Modal */}
      {showProgressModal && (
        <div className="fixed inset-0 z-[60] flex items-end">
          <div className="absolute inset-0 bg-black/40" onClick={() => setShowProgressModal(false)} />
          <div className="relative w-full bg-white rounded-t-3xl p-6">
            <h3 className="text-lg font-bold text-gray-800 mb-2">프로젝트 진행률 업데이트</h3>
            <p className="text-3xl font-bold text-sapphire-600 text-center my-4">{progressValue}%</p>
            <input
              type="range" min={0} max={100} step={10}
              value={progressValue}
              onChange={(e) => setProgressValue(Number(e.target.value))}
              className="w-full accent-sapphire-600"
            />
            <div className="flex justify-between text-xs text-gray-400 mb-4">
              <span>0%</span><span>50%</span><span>100%</span>
            </div>
            <div className="grid grid-cols-5 gap-2 mb-5">
              {[10, 20, 30, 40, 50, 60, 70, 80, 90, 100].map((v) => (
                <button
                  key={v}
                  onClick={() => setProgressValue(v)}
                  className={`py-2 rounded-lg text-sm font-medium border-2 transition-all ${
                    progressValue === v ? 'border-sapphire-500 bg-sapphire-50 text-sapphire-700' : 'border-gray-200 text-gray-600'
                  }`}
                >
                  {v}%
                </button>
              ))}
            </div>
            <div className="flex gap-3">
              <button className="btn-secondary flex-1" onClick={() => setShowProgressModal(false)}>취소</button>
              <button className="btn-primary flex-1" onClick={handleProgressUpdate}>업데이트</button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
