# 일정공유 앱 (Schedule Share)

업무 일정을 공유하고 함께 협업하는 모바일 웹 앱

## 기술 스택

| 계층 | 기술 |
|------|------|
| Frontend | Next.js 14 + TypeScript + Tailwind CSS |
| Backend | Spring Boot 3.3 + Kotlin |
| Database | PostgreSQL 16 |
| Realtime | Spring WebSocket / STOMP + SockJS |
| Cache | Redis 7 |
| Queue | Kafka |
| Proxy | Nginx |
| Local Dev | Docker Compose |

## 빠른 시작

```bash
cd D:\project\claude\schedule

# 환경 변수 확인 (.env 파일)
# 전체 스택 실행
docker compose up -d

# 접속
# 앱: http://localhost
# 프론트엔드 직접: http://localhost:3000
# 백엔드 API: http://localhost:8080/api
```

## 개발 모드 (로컬 실행)

### 프론트엔드
```bash
cd frontend
npm install
npm run dev   # http://localhost:3000
```

### 백엔드
```bash
# Docker로 PostgreSQL + Redis 먼저 실행
docker compose up -d postgres redis kafka

cd backend
./gradlew bootRun
```

## 주요 기능

### 일정 탭 (Tab 1)
- 일별/주별/월별 뷰 전환
- ◀ ▶ 버튼으로 기간 이동
- 어제/오늘/내일, 지난주/이번주/다음주 빠른 선택
- 4가지 일정 유형: 일일, 기간(프로젝트), 반복, 특별

### 친구 탭 (Tab 2)
- 전화번호로 친구 추가/삭제
- 이름/전화번호 검색

### 관리 탭 (Tab 3)
- 회원가입 / 로그인 / 비밀번호 변경
- 나의 정보 확인/수정 (이름, 생년월일, 연락처, 주소)
- 결재 정보 등록/수정 (카드사, 카드번호, 가입자)

### 채팅 기능
- 일정에 친구 초대 → 자동 그룹채팅방 생성
- 실시간 채팅 (WebSocket/STOMP)
- 파일/이미지 첨부
- 기간 일정(프로젝트) 진행률 업데이트 (10%~100%)

## API 엔드포인트

| Method | URL | 설명 |
|--------|-----|------|
| POST | /api/auth/register | 회원가입 |
| POST | /api/auth/login | 로그인 |
| GET | /api/auth/me | 내 정보 |
| PUT | /api/auth/me | 정보 수정 |
| PUT | /api/auth/password | 비밀번호 변경 |
| GET | /api/schedules | 일정 목록 |
| POST | /api/schedules | 일정 생성 |
| POST | /api/schedules/{id}/invite | 친구 초대 |
| PUT | /api/schedules/{id}/progress | 진행률 업데이트 |
| GET | /api/chat/rooms/{id}/messages | 메시지 조회 |
| POST | /api/chat/rooms/{id}/files | 파일 업로드 |
| GET | /api/friends | 친구 목록 |
| POST | /api/friends | 친구 추가 |
| GET | /api/payment | 결재 정보 |
| POST | /api/payment | 결재 정보 등록 |

## WebSocket

- 연결: `ws://localhost/ws` (SockJS)
- 메시지 발행: `/app/chat/{roomId}`
- 메시지 구독: `/topic/chat/{roomId}`
