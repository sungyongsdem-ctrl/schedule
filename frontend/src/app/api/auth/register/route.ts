import { NextRequest, NextResponse } from 'next/server'
import { db, toUserDto, simpleHash } from '@/lib/mockDb'

export async function POST(req: NextRequest) {
  const { name, phone, password, email } = await req.json()
  if (db.users.find(u => u.phone === phone)) return NextResponse.json({ message: '이미 사용 중인 전화번호입니다' }, { status: 400 })
  const user = { id: db.nextId.user++, name, phone, password: simpleHash(password), email: email || null, birthDate: null, address: null, profileImage: null, createdAt: new Date().toISOString(), updatedAt: new Date().toISOString() }
  db.users.push(user)
  return NextResponse.json(toUserDto(user))
}
