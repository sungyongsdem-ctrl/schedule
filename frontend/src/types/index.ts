export type ScheduleType = 'DAILY' | 'PERIOD' | 'RECURRING' | 'SPECIAL'
export type RecurringType = 'WEEKLY' | 'MONTHLY' | 'YEARLY'
export type ViewMode = 'DAY' | 'WEEK' | 'MONTH'

export interface User {
  id: number
  name: string
  phone: string
  email?: string | null
  birthDate?: string | null
  address?: string | null
  addressDetail?: string | null
  zip?: string | null
  userId?: string | null
  userSeCd?: string | null
  profileImage?: string | null
  createdAt?: string
  updatedAt?: string
}

export interface Schedule {
  id: number
  parentId?: number | null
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

export interface FriendCandidate {
  id: number
  name: string
  userId: string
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

export interface JobTemplate {
  JOB_SEQ: string | number
  USER_SEQ: string | number
  UP_JOB_SEQ: string | number
  COWORK_SEQ: string | number
  JOB_NM: string
  JOB_ST_DT: string
  JOB_END_DT: string
  JOB_ST_DTTM: string
  JOB_END_DTTM: string
  PUBLIC_YN: string
  WEEK_SE_CD: string
  DAY_SE_APLY_DT: string
  SAT_IN_YN: string
  SUN_IN_YN: string
  PRGRS_RTO: string
  MAIN_JOB_YN: string
}
