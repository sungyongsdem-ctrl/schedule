import { NextRequest, NextResponse } from 'next/server'
import { db, getUserFromToken, toScheduleDto } from '@/lib/mockDb'

export async function GET(req: NextRequest, { params }: { params: { id: string } }) {
  const token = req.headers.get('authorization')?.replace('Bearer ', '')
  const user = token ? getUserFromToken(token) : null
  if (!user) return NextResponse.json({ message: '인증 필요' }, { status: 401 })
  const schedule = db.schedules.find(s => s.id === Number(params.id))
  if (!schedule) return NextResponse.json({ message: '일정 없음' }, { status: 404 })
  return NextResponse.json(toScheduleDto(schedule))
}

export async function DELETE(req: NextRequest, { params }: { params: { id: string } }) {
  const token = req.headers.get('authorization')?.replace('Bearer ', '')
  const user = token ? getUserFromToken(token) : null
  if (!user) return NextResponse.json({ message: '인증 필요' }, { status: 401 })
  const idx = db.schedules.findIndex(s => s.id === Number(params.id))
  if (idx === -1) return NextResponse.json({ message: '일정 없음' }, { status: 404 })
  db.schedules.splice(idx, 1)
  return new NextResponse(null, { status: 204 })
}
