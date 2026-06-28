export type ScheduleType = 'DAILY' | 'PERIOD' | 'RECURRING' | 'SPECIAL'
export type RecurringType = 'WEEKLY' | 'MONTHLY' | 'YEARLY'
export type ViewMode = 'DAY' | 'WEEK' | 'MONTH'

export interface User {
  id: number
  name: string
  phone: string
  email?: string
  birthDate?: string
  address?: string
  profileImage?: string
}

export interface Schedule {
  id: number
  title: string
  description?: string
  type: ScheduleType
  startDate: string
  endDate?: string
  startTime?: string
  endTime?: string
  recurringType?: RecurringType
  recurringEndDate?: string
  location?: string
  color?: string
  createdBy: User
  participants: User[]
  chatRoomId?: number
  progress?: number
  createdAt: string
  updatedAt: string
}

export interface ChatRoom {
  id: number
  scheduleId: number
  scheduleName: string
  participants: User[]
  lastMessage?: ChatMessage
  unreadCount: number
}

export interface ChatMessage {
  id: number
  chatRoomId: number
  sender: User
  content: string
  messageType: 'TEXT' | 'FILE' | 'IMAGE' | 'PROGRESS'
  fileUrl?: string
  fileName?: string
  progress?: number
  createdAt: string
}

export interface Friend {
  id: number
  user: User
  nickname?: string
  addedAt: string
}

export interface PaymentInfo {
  id: number
  cardCompany: string
  cardNumber: string
  cardHolder: string
}

export interface AuthState {
  user: User | null
  token: string | null
  isLoggedIn: boolean
}

export interface ScheduleFormData {
  title: string
  description: string
  type: ScheduleType
  startDate: string
  endDate: string
  startTime: string
  endTime: string
  recurringType?: RecurringType
  recurringEndDate?: string
  location: string
  color: string
  invitedUserIds: number[]
}
