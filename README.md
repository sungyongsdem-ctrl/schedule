# 일정공유 앱 (Schedule Share)

업무 일정을 공유하고 함께 협업하는 모바일 웹 앱

## 기술 스택

| 계층 | 기술 |
|------|------|
| Frontend | Next.js 14 + TypeScript + Tailwind CSS |
| Backend | Spring Boot 3.3 + Kotlin |
| Database | MySQL 8.4 + MyBatis |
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

MySQL 접속 정보: `localhost:3306`, 데이터베이스 `scheduledb`, 계정 `root` / `1234` (비밀번호 기본값은 `.env`의 `MYSQL_ROOT_PASSWORD`로 변경할 수 있습니다).

## 개발 모드 (로컬 실행)

### 프론트엔드
```bash
cd frontend
npm install
npm run dev   # http://localhost:3000
```
로컬 개발 시 프런트엔드 API 요청은 기본적으로 `http://localhost:8080/api` 백엔드로 전달됩니다.

### 백엔드
```bash
# Docker로 MySQL + Redis 먼저 실행
docker compose up -d mysql redis kafka

cd backend
./gradlew bootRun
```

로컬 백엔드를 직접 `bootRun`할 때는 저장소 루트의 `.env`에 `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`를 설정합니다. 이때 DB 주소는 `localhost:3306`입니다. Docker Compose의 백엔드 컨테이너는 로컬 MySQL 컨테이너에 서비스 이름 `mysql`로 접속합니다. `.env.example`을 참고하되 실제 비밀번호가 Git에 커밋되지 않도록 주의하세요.

## 주요 기능

### 일정 탭 (Tab 1)
- 일별/주별/월별 뷰 전환
- ◀ ▶ 버튼으로 기간 이동
- 어제/오늘/내일, 지난주/이번주/다음주 빠른 선택
- 4가지 일정 유형: 일일, 기간(프로젝트), 반복, 특별

### 계획 탭 (Tab 2)
- 일일계획, 기간계획, 반복계획, 특별계획 탭별로 나의 계획과 2단계 하위 계획을 트리 형태로 조회
- 최상위 계획 등록 시 계획 구분을 선택하고 하위 계획은 상위 계획의 구분을 따름
- 최상위 계획 및 하위 계획 추가, 계획명/기간 수정
- 상위 계획 삭제 시 하위 계획도 함께 삭제
- 계획 데이터는 `JTS_JOB_TMPLT`에 저장

### 친구 탭 (Tab 3)
- JTS 사용자 이름 또는 아이디 검색 후 선택해 친구 추가/삭제
- `JTS_USER_FRIEND` 테이블에 친구 관계 저장

### 관리 탭 (Tab 4)
- 회원가입 / 로그인 / 비밀번호 변경 (JTS 사용자 ID 및 사용자 구분)
- 나의 정보 확인/수정 (생년월일, 핸드폰번호, 주소, 상세주소, 우편번호, 이메일)
- 결재 정보 등록/수정 (카드사, 카드번호, 가입자)

회원가입 필수 항목은 사용자 ID(`USER_ID`), 사용자 구분(`USER_SE_CD`: `01` 사용자 / `02` 관리자), 비밀번호(`USER_PWD`), 이름(`USER_NM`)입니다. 생년월일, 핸드폰번호, 주소, 상세주소, 우편번호, 이메일은 로그인 후 회원정보 수정에서 입력할 수 있습니다.

### 채팅 기능
- 일정에 친구 초대 → 자동 그룹채팅방 생성
- 채팅창에서 일정 소유자가 친구를 선택해 `JTS_JOB_MBR` 참여자로 추가
- 실시간 채팅 (WebSocket/STOMP)
- 파일/이미지 첨부
- 기간 일정(프로젝트) 진행률 업데이트 (10%~100%)

## API 엔드포인트

| Method | URL | 설명 |
|--------|-----|------|
| POST | /api/auth/register | 회원가입 |
| POST | /api/auth/login | `jts_user`의 `USER_ID`, `USER_PWD`로 로그인 (`USER_SEQ`는 `users.id`와 연결) |
| GET | /api/auth/me | 내 정보 |
| PUT | /api/auth/me | 정보 수정 |
| PUT | /api/auth/password | 비밀번호 변경 |
| GET | /api/schedules | 일정 목록 |
| POST | /api/schedules | 일정 생성 |
| GET | /api/schedules/{id}/todos | 일정의 내 할일 목록 |
| POST | /api/schedules/{id}/todos | 계획 할일 추가 (그룹 선택 시 하위 할일 추가) |
| PATCH | /api/schedules/{id}/todos/{todoJobSeq} | 할일 완료 상태 수정 |
| DELETE | /api/schedules/{id}/todos/{todoJobSeq} | 일정 할일 삭제 |
| POST | /api/schedules/{id}/invite | 친구를 `JTS_JOB_MBR` 일정 참여자로 추가 |
| PUT | /api/schedules/{id}/progress | 진행률 업데이트 |
| GET | /api/chat/rooms/{id}/messages | 메시지 조회 |
| POST | /api/chat/rooms/{id}/files | 파일 업로드 |
| GET | /api/friends | 친구 목록 |
| GET | /api/friends/search?keyword={nameOrId} | JTS 사용자 검색 |
| POST | /api/friends | 친구 추가 |
| GET | /api/payment | 결재 정보 |
| POST | /api/payment | 결재 정보 등록 |

### JTS 일정 데이터 CRUD

JWT 인증이 필요한 `/api/jts/{resource}` API로 제공된 7개 테이블을 관리합니다. 데이터는 로그인 사용자의 `USER_SEQ` 범위로 제한되며, 요청/응답 필드명은 테이블의 대문자 컬럼명을 사용합니다. `USER_SEQ`는 로그인 사용자 ID로 서버가 설정합니다.

| Resource | 테이블 |
|----------|--------|
| users | jts_user |
| cowork-templates | jts_cowork_tmplt |
| job-templates | jts_job_tmplt |
| special-templates | jts_spcl_tmplt |
| todo-templates | jts_todo_tmplt |
| daily-jobs | jts_day_job |
| daily-todo-jobs | jts_day_todo_job |

| Method | URL | 설명 |
|--------|-----|------|
| GET | /api/jts/{resource} | 사용자 소유 데이터 목록 |
| GET | /api/jts/{resource}/item?{PK}=... | 기본키로 단건 조회 |
| POST | /api/jts/{resource} | 생성 |
| PATCH | /api/jts/{resource}/item?{PK}=... | 전달한 필드 수정 |
| DELETE | /api/jts/{resource}/item?{PK}=... | 기본키로 삭제 |

단건 조회/수정/삭제에서는 `USER_SEQ`를 제외한 모든 기본키를 쿼리 파라미터로 전달합니다. 예를 들어 협업 템플릿은 `?COWORK_SEQ=...`를 사용합니다. 시스템 감사 컬럼은 서버가 기록하고, 사용자 조회 응답에서는 비밀번호와 개인키(`USER_PWD`, `CVAL`)를 제외합니다. `USER_PWD`는 저장 시 BCrypt로 인코딩됩니다.

계획 탭은 `job-templates` CRUD를 사용합니다. 생성 요청에서 `JOB_SEQ`는 생략할 수 있으며 서버가 사용자별 번호를 생성합니다. 최상위 계획의 `UP_JOB_SEQ`는 `0`이고, 하위 계획은 최상위 계획의 `JOB_SEQ`를 지정합니다. 깊이는 2단계로 제한되며, 상위 계획 삭제 시 하위 계획도 함께 삭제됩니다.

## WebSocket

- 연결: `ws://localhost/ws` (SockJS)
- 메시지 발행: `/app/chat/{roomId}`
- 메시지 구독: `/topic/chat/{roomId}`
