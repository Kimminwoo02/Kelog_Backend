# Kelog Backend

개발자를 위한 블로그 플랫폼 Kelog의 백엔드 서버입니다.

## 🚀 기술 스택

- **Framework**: Spring Boot 3.2.1
- **Language**: Java 21
- **Database**: MySQL 8.0
- **Security**: Spring Security + JWT
- **ORM**: Spring Data JPA (Hibernate)
- **Build Tool**: Maven
- **Container**: Docker & Docker Compose
- **CI/CD**: Jenkins
- **Monitoring**: Prometheus + Grafana

## 📋 주요 기능

### 1. 인증 및 사용자 관리
- 이메일/비밀번호 기반 로그인
- 소셜 로그인 (Google, GitHub, Kakao)
- JWT 기반 인증
- 사용자 프로필 관리
- 팔로우/언팔로우 기능

### 2. 게시글 관리
- 게시글 CRUD (생성, 조회, 수정, 삭제)
- 마크다운 지원
- 썸네일 이미지 업로드
- 공개/비공개 설정
- URL Slug 자동 생성
- 조회수 카운팅
- 태그 시스템

### 3. 댓글 시스템
- 댓글 작성 및 삭제
- 대댓글(답글) 지원
- 댓글 좋아요

### 4. 검색 및 필터링
- 게시글 제목 검색
- 태그별 필터링
- 트렌딩 게시글 (일간/주간/월간)

### 5. 시리즈 기능
- 게시글 시리즈 생성 및 관리
- 시리즈별 게시글 그룹화

### 6. 소셜 기능
- 게시글 좋아요
- 사용자 팔로우
- 팔로워/팔로잉 목록

---

## 🏗️ 아키텍처

### 레이어드 아키텍처 (DDD 기반)

```
┌─────────────────────────────────────────────────────────────┐
│                      Interfaces Layer                        │
│  (Controller, Request/Response DTO, Security Filter)        │
├─────────────────────────────────────────────────────────────┤
│                     Application Layer                        │
│  (Service, Command/Result DTO, Mapper)                      │
├─────────────────────────────────────────────────────────────┤
│                       Domain Layer                           │
│  (Entity, Domain Service, Repository Interface)             │
├─────────────────────────────────────────────────────────────┤
│                    Infrastructure Layer                      │
│  (Repository Impl, Config, External API)                    │
└─────────────────────────────────────────────────────────────┘
```

### 프로젝트 구조

```
src/main/java/com/kelog/
├── interfaces/              # 외부 인터페이스 (API)
│   ├── api/
│   │   ├── auth/
│   │   │   ├── AuthController.java
│   │   │   └── dto/
│   │   │       ├── request/     # API 요청 DTO
│   │   │       │   ├── LoginRequest.java
│   │   │       │   └── RegisterRequest.java
│   │   │       └── response/    # API 응답 DTO
│   │   │           └── JwtResponse.java
│   │   ├── post/
│   │   ├── user/
│   │   ├── comment/
│   │   └── common/              # 공통 응답 (ApiResponse, PageResponse)
│   └── security/                # JWT 필터, UserDetails
│
├── application/             # 애플리케이션 서비스
│   ├── auth/
│   │   ├── AuthService.java
│   │   └── dto/
│   │       ├── command/         # 서비스 입력 DTO
│   │       │   ├── LoginCommand.java
│   │       │   └── RegisterCommand.java
│   │       └── result/          # 서비스 출력 DTO
│   │           └── AuthResult.java
│   ├── post/
│   │   ├── PostService.java
│   │   └── mapper/              # Entity ↔ DTO 변환
│   │       └── PostMapper.java
│   └── user/
│
├── domain/                  # 도메인 (핵심 비즈니스)
│   ├── user/
│   │   ├── entity/
│   │   │   └── User.java
│   │   ├── repository/
│   │   │   └── UserRepository.java
│   │   └── service/
│   │       └── UserDomainService.java
│   ├── post/
│   └── comment/
│
├── infrastructure/          # 인프라 (외부 시스템)
│   └── config/
│       ├── SecurityConfig.java
│       └── JpaConfig.java
│
└── global/                  # 전역 유틸리티
    ├── exception/
    └── util/
```

---


## 🔧 환경 설정

### 1. 사전 요구사항

- Java 21
- Maven 3.6+
- Docker & Docker Compose
- MySQL 8.0 (Docker로 실행하지 않는 경우)

### 2. 환경 변수 설정

`.env.example` 파일을 복사하여 `.env` 파일을 생성하고 실제 값으로 수정합니다:

```bash
cp .env.example .env
```

필수 환경 변수:
- `JWT_SECRET`: JWT 토큰 서명에 사용할 시크릿 키 (최소 256비트)
- OAuth2 클라이언트 ID 및 Secret (소셜 로그인 사용 시)
- AWS 자격 증명 (S3 파일 업로드 사용 시)

## 🚀 실행 방법

### Docker Compose로 실행 (권장)

```bash
# 백엔드 + MySQL + 프론트엔드 컨테이너 시작
docker-compose up --build

# 백그라운드 실행
docker-compose up -d

# 로그 확인
docker-compose logs -f backend

# 중지
docker-compose down

# 볼륨까지 삭제 (데이터베이스 초기화)
docker-compose down -v
```

서버는 `http://localhost:8080/api`에서 실행됩니다.

### 로컬에서 직접 실행

1. MySQL 실행 (Docker 사용):
```bash
docker-compose up -d mysql
```

2. Spring Boot 애플리케이션 실행:
```bash
./mvnw spring-boot:run
```

또는

```bash
./mvnw clean package
java -jar target/kelog-backend-0.0.1-SNAPSHOT.jar
```

## 🧪 테스트

```bash
# 전체 테스트 실행
./mvnw test

# 특정 테스트 클래스 실행
./mvnw test -Dtest=AuthControllerTest

# 테스트 커버리지 리포트 생성
./mvnw jacoco:report
```

### 테스트 구조

```
src/test/java/com/kelog/
├── domain/           # 도메인 서비스 단위 테스트
│   ├── user/
│   ├── post/
│   └── follow/
├── interfaces/       # 컨트롤러 슬라이스 테스트
│   └── api/
│       ├── auth/
│       ├── post/
│       └── user/
└── config/           # 테스트 설정
    └── TestSecurityConfig.java
```

테스트는 **BDD 스타일** (Given-When-Then)로 작성:

```java
@Test
@DisplayName("유효한 요청이면 201 Created와 JWT 토큰을 반환한다")
void shouldReturn201_WhenValidRequest() {
    // Given
    RegisterRequest request = new RegisterRequest(...);
    given(authService.register(any())).willReturn(authResult);

    // When & Then
    mockMvc.perform(post("/api/auth/register")...)
           .andExpect(status().isCreated());
}
```

---

## 📡 API 엔드포인트

### 인증 API
- `POST /api/auth/register` - 회원가입
- `POST /api/auth/login` - 로그인
- `POST /api/auth/refresh` - 토큰 갱신

### 게시글 API
- `GET /api/posts` - 게시글 목록 조회
- `GET /api/posts/{id}` - 게시글 상세 조회
- `GET /api/posts/slug/{slug}` - Slug로 조회
- `POST /api/posts` - 게시글 작성
- `PUT /api/posts/{id}` - 게시글 수정
- `DELETE /api/posts/{id}` - 게시글 삭제
- `GET /api/posts/search` - 게시글 검색
- `GET /api/posts/trending` - 트렌딩 게시글
- `GET /api/posts/tag/{tagName}` - 태그별 조회

### 댓글 API
- `GET /api/comments/post/{postId}` - 댓글 목록
- `POST /api/comments/post/{postId}` - 댓글 작성
- `PUT /api/comments/{id}` - 댓글 수정
- `DELETE /api/comments/{id}` - 댓글 삭제

### 사용자 API
- `GET /api/users/{username}` - 사용자 프로필
- `GET /api/users/{username}/posts` - 사용자 게시글
- `GET /api/users/me` - 내 프로필
- `PUT /api/users/me` - 프로필 수정
- `POST /api/users/{username}/follow` - 팔로우
- `DELETE /api/users/{username}/follow` - 언팔로우

### 시리즈 API
- `GET /api/series/{id}` - 시리즈 조회
- `GET /api/series/user/{username}` - 사용자 시리즈 목록
- `POST /api/series` - 시리즈 생성
- `PUT /api/series/{id}` - 시리즈 수정
- `DELETE /api/series/{id}` - 시리즈 삭제

### Swagger UI
API 문서: `http://localhost:8080/swagger-ui.html`

---

## 🔐 보안

- JWT 기반 인증 (Access Token + Refresh Token)
- Spring Security를 통한 인가 처리
- CORS 설정
- SQL Injection 방지 (Prepared Statements)
- XSS 방지
- Password 암호화 (BCrypt)

---

## 📊 모니터링

### Actuator 엔드포인트
- `GET /api/actuator/health` - 헬스 체크
- `GET /api/actuator/prometheus` - 메트릭 (Prometheus 형식)

### Grafana 대시보드
프로덕션 환경에서 모니터링 활성화:

```bash
cd deploy
docker-compose -f docker-compose.prod.yml --profile monitoring up -d
```

- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:9000` (admin / admin123)

---

## 🗄️ 데이터베이스 스키마

### ERD (Entity Relationship Diagram)

```mermaid
erDiagram
    USERS {
        bigint id PK
        varchar username UK "unique"
        varchar name
        varchar email UK "unique"
        varchar password
        varchar bio
        varchar avatar
        varchar github_url
        varchar twitter_url
        varchar website_url
        enum provider "LOCAL|GOOGLE|GITHUB|KAKAO"
        varchar provider_id
        enum role "USER|ADMIN"
        datetime created_at
        datetime updated_at
    }

    POSTS {
        bigint id PK
        varchar title
        varchar slug UK "unique"
        varchar description
        text content
        varchar thumbnail
        int view_count "default 0"
        boolean is_public "default true"
        bigint author_id FK
        bigint series_id FK "nullable"
        datetime created_at
        datetime updated_at
    }

    SERIES {
        bigint id PK
        varchar title
        varchar description
        varchar thumbnail
        bigint user_id FK
        datetime created_at
        datetime updated_at
    }

    TAGS {
        bigint id PK
        varchar name UK "unique"
    }

    POST_TAGS {
        bigint id PK
        bigint post_id FK
        bigint tag_id FK
        datetime created_at
        datetime updated_at
    }

    COMMENTS {
        bigint id PK
        text content
        boolean is_deleted "default false"
        bigint post_id FK
        bigint user_id FK
        bigint parent_id FK "nullable, self-ref"
        datetime created_at
        datetime updated_at
    }

    POST_LIKES {
        bigint id PK
        bigint post_id FK
        bigint user_id FK
        datetime created_at
    }

    COMMENT_LIKES {
        bigint id PK
        bigint comment_id FK
        bigint user_id FK
        datetime created_at
    }

    FOLLOWS {
        bigint id PK
        bigint follower_id FK
        bigint following_id FK
        datetime created_at
    }

    %% Relationships
    USERS ||--o{ POSTS : "writes"
    USERS ||--o{ SERIES : "creates"
    USERS ||--o{ COMMENTS : "writes"
    USERS ||--o{ POST_LIKES : "likes"
    USERS ||--o{ COMMENT_LIKES : "likes"
    USERS ||--o{ FOLLOWS : "follower"
    USERS ||--o{ FOLLOWS : "following"

    POSTS ||--o{ POST_TAGS : "has"
    POSTS ||--o{ COMMENTS : "has"
    POSTS ||--o{ POST_LIKES : "has"
    POSTS }o--|| SERIES : "belongs to"

    TAGS ||--o{ POST_TAGS : "has"

    COMMENTS ||--o{ COMMENTS : "replies"
    COMMENTS ||--o{ COMMENT_LIKES : "has"
```

### 테이블 상세 설명

| 테이블 | 설명 | 주요 관계 |
|--------|------|-----------|
| `users` | 사용자 정보 (로컬/소셜 로그인) | 1:N posts, comments, series |
| `posts` | 게시글 (마크다운 콘텐츠) | N:1 user, N:1 series, M:N tags |
| `series` | 게시글 시리즈 (연재물) | N:1 user, 1:N posts |
| `tags` | 태그 마스터 | M:N posts |
| `post_tags` | 게시글-태그 매핑 (Join Table) | N:1 post, N:1 tag |
| `comments` | 댓글 (대댓글 지원) | N:1 post, N:1 user, self-ref |
| `post_likes` | 게시글 좋아요 | N:1 post, N:1 user |
| `comment_likes` | 댓글 좋아요 | N:1 comment, N:1 user |
| `follows` | 팔로우 관계 | N:1 user (follower), N:1 user (following) |

### 제약 조건 (Constraints)

```sql
-- Unique Constraints
ALTER TABLE users ADD CONSTRAINT uk_username UNIQUE (username);
ALTER TABLE users ADD CONSTRAINT uk_email UNIQUE (email);
ALTER TABLE posts ADD CONSTRAINT uk_slug UNIQUE (slug);
ALTER TABLE tags ADD CONSTRAINT uk_tag_name UNIQUE (name);

-- Composite Unique Constraints (중복 방지)
ALTER TABLE post_tags ADD CONSTRAINT uk_post_tag UNIQUE (post_id, tag_id);
ALTER TABLE post_likes ADD CONSTRAINT uk_post_like UNIQUE (post_id, user_id);
ALTER TABLE comment_likes ADD CONSTRAINT uk_comment_like UNIQUE (comment_id, user_id);
ALTER TABLE follows ADD CONSTRAINT uk_follow UNIQUE (follower_id, following_id);
```

### 인덱스 전략

```sql
-- 자주 사용되는 조회 쿼리 최적화
CREATE INDEX idx_posts_author ON posts(author_id);
CREATE INDEX idx_posts_series ON posts(series_id);
CREATE INDEX idx_posts_created_at ON posts(created_at DESC);
CREATE INDEX idx_comments_post ON comments(post_id);
CREATE INDEX idx_comments_parent ON comments(parent_id);
CREATE INDEX idx_follows_follower ON follows(follower_id);
CREATE INDEX idx_follows_following ON follows(following_id);
```

---

## 📝 개발 진행 상황

### ✅ 완료
- [x] 프로젝트 초기 설정 (DDD 아키텍처)
- [x] Entity 모델 설계
- [x] Repository 인터페이스
- [x] DTO 정의 (Record 문법 적용)
- [x] Controller 구현
- [x] Service 로직 구현
- [x] Security 설정 (JWT)
- [x] Docker 설정
- [x] 테스트 코드 작성 (BDD 스타일)
- [x] CI/CD 파이프라인 (Jenkins)
- [x] 모니터링 설정 (Prometheus + Grafana)

### 🚧 진행 중
- [ ] OAuth2 소셜 로그인 완성
- [ ] 파일 업로드 서비스 (S3)

### 📅 예정
- [ ] 캐싱 (Redis)
- [ ] 검색 최적화 (Elasticsearch)
- [ ] 알림 기능

---

## 🤝 기여 방법

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 라이선스

This project is licensed under the MIT License.

## 📞 문의

프로젝트 관련 문의사항이 있으시면 이슈를 등록해주세요.
