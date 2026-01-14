# Kelog 백엔드 개발 체크리스트

## ✅ 완료된 항목

### 프로젝트 구조
- [x] Maven 프로젝트 설정 (pom.xml)
- [x] 디렉토리 구조 생성
- [x] application.yml 설정
- [x] Main Application 클래스

### Entity & Database
- [x] User 엔티티
- [x] Post 엔티티
- [x] Comment 엔티티
- [x] Tag 엔티티
- [x] PostLike 엔티티
- [x] CommentLike 엔티티
- [x] Follow 엔티티
- [x] Series 엔티티
- [x] BaseEntity (공통 필드)

### Repository
- [x] UserRepository
- [x] PostRepository
- [x] CommentRepository
- [x] TagRepository
- [x] PostLikeRepository
- [x] CommentLikeRepository
- [x] FollowRepository
- [x] SeriesRepository

### DTO
- [x] UserResponse
- [x] PostResponse
- [x] CommentResponse
- [x] JwtResponse
- [x] AuthRequest (Login, Register)
- [x] PostRequest
- [x] CommentRequest

### Security
- [x] JwtTokenProvider
- [x] JwtAuthenticationFilter
- [x] CustomUserDetailsService
- [x] SecurityConfig
- [x] WebConfig (CORS)

### Docker
- [x] Dockerfile
- [x] docker-compose.yml
- [x] .env.example
- [x] .gitignore

### Documentation
- [x] README.md
- [x] GETTING_STARTED.md
- [x] 체크리스트 (이 파일)

---

## 🚧 구현 필요 항목

### 1. Controller Layer (최우선)

#### AuthController
```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    // POST /api/auth/register
    // POST /api/auth/login
    // POST /api/auth/refresh
    // GET /api/auth/me
    // POST /api/auth/logout
}
```

#### PostController
```java
@RestController
@RequestMapping("/api/posts")
public class PostController {
    // GET /api/posts (목록, 페이징)
    // GET /api/posts/{id}
    // POST /api/posts
    // PUT /api/posts/{id}
    // DELETE /api/posts/{id}
    // GET /api/posts/search
    // GET /api/posts/trending
    // POST /api/posts/{id}/like
    // DELETE /api/posts/{id}/like
}
```

#### CommentController
```java
@RestController
@RequestMapping("/api")
public class CommentController {
    // GET /api/posts/{postId}/comments
    // POST /api/posts/{postId}/comments
    // PUT /api/comments/{id}
    // DELETE /api/comments/{id}
    // POST /api/comments/{id}/like
    // DELETE /api/comments/{id}/like
}
```

#### UserController
```java
@RestController
@RequestMapping("/api/users")
public class UserController {
    // GET /api/users/{username}
    // PUT /api/users/me
    // GET /api/users/{username}/posts
    // POST /api/users/{username}/follow
    // DELETE /api/users/{username}/follow
    // GET /api/users/{username}/followers
    // GET /api/users/{username}/following
}
```

#### FileController
```java
@RestController
@RequestMapping("/api/files")
public class FileController {
    // POST /api/files/upload
    // DELETE /api/files/{id}
}
```

#### TagController
```java
@RestController
@RequestMapping("/api/tags")
public class TagController {
    // GET /api/tags
    // GET /api/tags/{name}/posts
}
```

#### SeriesController
```java
@RestController
@RequestMapping("/api/series")
public class SeriesController {
    // GET /api/series/{id}
    // POST /api/series
    // PUT /api/series/{id}
    // DELETE /api/series/{id}
    // GET /api/users/{username}/series
}
```

### 2. Service Layer

- [ ] AuthService
  - 회원가입 로직
  - 로그인 로직
  - 토큰 갱신
  - 이메일 중복 체크
  - 사용자명 중복 체크

- [ ] PostService
  - 게시글 CRUD
  - Slug 생성
  - 조회수 증가
  - 좋아요 토글
  - 검색 기능
  - 트렌딩 알고리즘

- [ ] CommentService
  - 댓글 CRUD
  - 대댓글 처리
  - 좋아요 토글

- [ ] UserService
  - 사용자 정보 조회
  - 프로필 수정
  - 팔로우/언팔로우
  - 통계 정보

- [ ] FileUploadService
  - 로컬 파일 업로드
  - S3 업로드 (선택)
  - 파일 삭제
  - 파일 타입 검증

- [ ] TagService
  - 태그 생성/조회
  - 인기 태그
  - 태그별 게시글

- [ ] SeriesService
  - 시리즈 CRUD
  - 시리즈 내 게시글 관리

### 3. Exception Handling

- [ ] CustomException 클래스들
  - ResourceNotFoundException
  - BadRequestException
  - UnauthorizedException
  - DuplicateResourceException

- [ ] GlobalExceptionHandler
  - @RestControllerAdvice
  - Exception별 처리
  - 표준화된 에러 응답

- [ ] ErrorResponse DTO
  - timestamp
  - status
  - error
  - message
  - path

### 4. Utility Classes

- [ ] SlugGenerator
  - 제목 → URL Slug 변환
  - 중복 처리

- [ ] FileValidator
  - 파일 타입 검증
  - 파일 크기 검증

- [ ] PageResponse
  - 페이징 응답 래퍼

### 5. OAuth2 Integration

- [ ] OAuth2UserService
  - 소셜 로그인 처리
  - 사용자 정보 매핑

- [ ] OAuth2AuthenticationSuccessHandler
  - 로그인 성공 처리
  - JWT 발급
  - 리다이렉트

- [ ] OAuth2AuthenticationFailureHandler
  - 로그인 실패 처리

### 6. Testing

- [ ] Unit Tests
  - Service 레이어 테스트
  - Repository 테스트

- [ ] Integration Tests
  - Controller 테스트
  - End-to-end 테스트

- [ ] Test Fixtures
  - 테스트 데이터 생성

### 7. API Documentation

- [ ] Swagger/OpenAPI 설정
  - springdoc-openapi 의존성
  - API 문서 자동 생성
  - UI 접근 설정

### 8. 추가 기능

- [ ] 이메일 인증
- [ ] 비밀번호 재설정
- [ ] 알림 시스템
- [ ] 북마크 기능
- [ ] 게시글 임시저장
- [ ] 검색 자동완성
- [ ] 이미지 리사이징
- [ ] Rate Limiting
- [ ] Caching (Redis)

### 9. 배포 준비

- [ ] 프로덕션 설정 파일
- [ ] Health Check 엔드포인트
- [ ] Actuator 설정
- [ ] 로깅 설정 (파일, 레벨)
- [ ] 환경별 프로파일 (dev, prod)

---

## 📝 개발 우선순위

### Phase 1: 핵심 기능 (1-2주)
1. AuthController & AuthService (회원가입, 로그인)
2. PostController & PostService (게시글 CRUD)
3. Exception Handling
4. 기본 테스트

### Phase 2: 추가 기능 (1주)
1. CommentController & CommentService
2. UserController & UserService
3. 좋아요 기능
4. 파일 업로드

### Phase 3: 고급 기능 (1주)
1. OAuth2 통합
2. 검색 기능
3. 트렌딩 알고리즘
4. 시리즈 기능

### Phase 4: 최적화 & 문서화 (1주)
1. 성능 최적화
2. API 문서화
3. 통합 테스트
4. 배포 준비

---

## 💡 개발 팁

1. **먼저 Controller와 Service부터 구현하세요**
   - 이미 Entity와 Repository는 완성되어 있습니다
   - Service 로직을 구현하면 바로 API가 작동합니다

2. **Postman Collection 만들기**
   - API 테스트를 위한 Postman Collection
   - 예제 요청 저장

3. **Git Branch 전략**
   - feature/auth
   - feature/posts
   - feature/comments
   - 등으로 분리하여 개발

4. **로깅 활용**
   - 디버깅을 위해 적절한 로깅 추가
   - 중요한 비즈니스 로직에 로그 기록

5. **트랜잭션 관리**
   - @Transactional 적절히 사용
   - 읽기 전용은 readOnly = true

---

이 체크리스트를 참고하여 단계적으로 개발을 진행하세요!
