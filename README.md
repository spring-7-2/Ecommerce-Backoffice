# 고객 및 상품 관리 시스템 프로젝트

## 프로젝트 소개
고객, 상품, 주문, 리뷰 데이터를 통합적으로 관리하는 이커머스 백오피스 백엔드 시스템입니다.

### 프로젝트 목표
이커머스 서비스 운영에 필요한 관리자, 고객, 상품, 주문 및 리뷰 정보를 효율적으로 관리할 수 있는 백오피스 시스템을 구축합니다.
도메인별 비즈니스 로직을 명확히 설계하고, 정합성과 일관성을 갖춘 안정적인 백엔드 서비스를 제공하는 것을 목표로 합니다.

- RESTful API 기반의 백엔드 시스템 구축
- 도메인별 책임 분리 및 객체지향 설계 적용
- Spring Security와 JWT 기반의 관리자 인증 및 역할(`Role`)별 접근 제어
- 공통 응답(`ApiResponseDto`) 및 전역 예외 처리(`GlobalExceptionHandler`)를 통한 API 일관성 확보
- 비관적 락(`Pessimistic Lock`)을 활용한 주문·재고 동시성 제어
- 리뷰 통계 및 통합 대시보드 API 지원
- GitHub PR 및 코드 리뷰 기반의 협업 경험

## 주요 기능

| 도메인 | 주요 기능 |
| :--- | :--- |
| **관리자 관리** | 회원가입 신청, 로그인/로그아웃, 가입 승인/거절, 내 정보·비밀번호 수정, 역할·상태 관리 |
| **고객 관리** | 고객 목록/상세 조회(검색·상태 필터·정렬·페이징), 정보 수정, 상태 관리, 논리 삭제 |
| **상품 관리** | 상품 등록, 목록/상세 조회(리뷰 요약 포함), 정보 수정, 재고 증감 및 판매 상태 관리, 논리 삭제 |
| **주문 관리** | 주문 생성, 목록/상세 조회, 주문 상태 변경, 주문 취소 및 재고 동시성 제어 |
| **리뷰 관리** | 리뷰 목록(검색·별점 필터)/상세 조회, 리뷰 삭제, 상품 상세 조회 시 리뷰 통계 제공 |
| **대시보드** | 전체 요약 지표, 매출·주문·재고 위젯, 분포 차트 데이터 및 최근 주문 조회 |

## 도메인 정책

### 1. 관리자 관리
- **JWT 기반 인증**: 로그인 시 Access Token을 발급하며, `JwtAuthenticationFilter`를 통해 요청별 인증 정보를 검증합니다.
- **권한(`AdminRole`) 및 상태(`AdminStatus`) 제어**:
  - 역할: `SUPER_ADMIN`(슈퍼 관리자, 전체 하위 역할 포함), `OPERATION_ADMIN`(운영 관리자), `CS_ADMIN`(CS 관리자)
  - 상태: `PENDING`(승인 대기), `ACTIVE`(활성), `INACTIVE`(비활성), `SUSPENDED`(정지), `REJECTED`(거절)
  - 활성(`ACTIVE`) 상태의 관리자만 로그인 가능하며, 가입 승인/거절·역할/상태 변경·타 관리자 삭제는 `SUPER_ADMIN`만 수행할 수 있습니다. (자기 자신의 역할·상태 변경 및 삭제 불가)

### 2. 고객 관리
- 고객 목록 조회 시 이름/이메일 키워드 검색, 상태(`ACTIVE`, `INACTIVE`, `SUSPENDED`) 필터링, 정렬(`name`, `email`, `createdAt`) 및 페이징을 지원합니다.
- 고객 정보 수정 시 이메일 중복 여부를 정규화하여 검증합니다.
- 고객 삭제는 논리 삭제(Soft Delete)로 처리되며 `SUPER_ADMIN` 권한이 필요합니다.

### 3. 상품 관리
- 카테고리(`ELECTRONIC`, `FASHION`, `FOOD`) 및 판매 상태(`ON_SALE`, `SOLD_OUT`, `DISCONTINUED`)를 관리합니다.
- 재고 변동 시 판매 중단(`DISCONTINUED`) 상태를 제외하고 재고가 0 이하이면 `SOLD_OUT`, 1 이상이면 `ON_SALE`로 상태가 자동 동기화됩니다.
- 상품 등록/수정/조회/재고·상태 변경/삭제는 `OPERATION_ADMIN` 이상(`SUPER_ADMIN` 포함) 권한이 필요합니다.

### 4. 주문 관리
- 주문 생성 및 취소 시 `ProductRepository`(`@Lock(LockModeType.PESSIMISTIC_WRITE)`)와 `OrderRepository`에 비관적 쓰기 잠금을 적용하여 재고 정합성을 보장합니다.
- 주문 상태 전환은 `PENDING`(준비 중) → `SHIPPING`(배송 중) → `DELIVERED`(배송 완료) 순서로만 허용됩니다.
- 주문 취소(`CANCELED`)는 `PENDING` 상태에서만 가능하며, 취소 사유를 필수로 입력하고 차감된 상품 재고를 복구합니다.

### 5. 리뷰 관리
- 리뷰 목록 조회 시 키워드 검색, 별점(`1~5`) 필터링 및 페이징을 지원하며, 삭제는 논리 삭제로 처리됩니다(`OPERATION_ADMIN` 이상).
- 상품 상세 조회(`GET /api/products/{productId}`) 시 해당 상품의 리뷰 요약 정보를 함께 제공합니다.
  - **리뷰 통계**: 상품별 평균 평점, 전체 리뷰 개수, 별점별 개수 분포
  - **최신 리뷰**: 최근 리뷰 최대 3건의 고객명, 평점, 내용, 작성일

### 6. 대시보드
- 관리자·고객·상품·주문·리뷰 전체 요약 수치(`summary`)와 매출·주문 상태·재고 경고 위젯(`widgets`), 상태/카테고리/별점 분포(`charts`), 최근 주문 목록(`recentOrders`)을 단일 API로 제공합니다.

## 시연 영상

> [![유튜브](https://img.youtube.com/vi/hE4kBHkL1Kw/maxresdefault.jpg)](https://www.youtube.com/watch?v=hE4kBHkL1Kw)

## 데모 페이지

> [데모 페이지](https://ecommerce-frontend-production-e04d26bf.up.railway.app)
> 
> 테스트용 계정<br>
> 이메일 : test@example.com<br> 
> 패스워드: 1q2w3e4r

## 팀원 소개

| 이름 | 담당 도메인 | 주요 구현 기능 |
| :---: | :---: | :--- |
| **이상혁** | 관리자 · 리뷰 · 대시보드 | JWT 인증 및 권한 관리, 관리자·리뷰·대시보드 API |
| **김영준** | 고객 관리 | 고객 목록/상세 조회, 수정, 상태 변경 및 삭제 API |
| **배채윤** | 상품 관리 | 상품 CRUD, 재고/판매 상태 관리 및 필터 조회 API |
| **강동석** | 주문 관리 | 주문 생성/조회/상태 변경/취소 API 및 재고 동시성 제어 |

## 시스템 설계 및 구현

### 기술 스택

| 구분 | 기술 |
| :--- | :--- |
| **Language** | Java 17 |
| **Framework** | Spring Boot 4.2.0, Spring Security, Spring Validation |
| **ORM** | Spring Data JPA, Hibernate |
| **Database** | MySQL |
| **Auth / Security** | JWT (`jjwt 0.13.0`), BCrypt (`at.favre.lib:bcrypt`) |
| **Library** | Lombok |
| **Version Control** | Git, GitHub |

### ERD
- 도메인(`Admin`, `Customer`, `Product`, `Order`, `Review`) 간 연관관계를 정의하고 외래 키를 활용하여 데이터의 참조 무결성을 유지하도록 설계했습니다.

> ![ERD](./docs/Ecommerce-Backoffice_ERD.png)


### 패키지 구조
3-Layer Architecture를 기반으로 각 계층의 책임을 분리하여 유지보수성과 확장성을 고려한 도메인 중심 패키지로 설계했습니다.

```text
src/main/java/com/example/backoffice
├── admin       # 관리자 인증 및 계정 관리
├── customer    # 고객 관리
├── product     # 상품 및 재고 관리
├── order       # 주문 및 동시성 제어
├── review      # 리뷰 및 상품 리뷰 통계
├── dashboard   # 운영 현황 대시보드
└── common      # 공통 응답, 전역 예외 처리, JWT/Security 설정, 초기 데이터
```

| 구성 요소 | 역할 |
| :--- | :--- |
| **Controller** | 클라이언트 HTTP 요청 매핑, 입력값 검증(`@Valid`) 및 응답 반환 |
| **Service** | 비즈니스 로직 수행 및 트랜잭션 경계 관리 |
| **Repository** | Spring Data JPA 및 JPQL 기반 데이터 접근·잠금 처리 |
| **Entity** | 데이터베이스 테이블 매핑 및 도메인 상태 검증/전이 |
| **DTO** | 계층 간 데이터 전달 및 요청/응답 스펙 정의 |

### 공통 응답 구조
API 응답의 일관성을 확보하기 위해 `ApiResponseDto<T>`를 활용하여 응답 형식을 표준화했습니다.

- `success`, `status`, `code`(실패 시), `message`, `data` 필드로 성공 및 실패 응답을 명확히 구분합니다.

```json
{
  "success": true,
  "status": 200,
  "message": "요청이 성공했습니다.",
  "data": { }
}
```

### 전역 예외 처리
`BusinessException`, `ErrorCode`, `GlobalExceptionHandler`를 활용하여 전역 예외 처리 구조를 구현했습니다.

- 도메인별 에러 코드(`Axxx`, `Cxxx`, `Oxxx`, `Rxxx`, `Exxx`) 관리
- 예외 상황(인증/인가 실패, 입력값 검증 실패, 상태 전이 오류 등)에 적합한 HTTP 상태 코드 및 일관된 메시지 반환
- 비즈니스 로직과 예외 응답 처리의 책임 분리

## 주요 API

> 전체 상세 명세: [API 상세 명세서](./docs/API_Specification.md)

### 1. 관리자 인증 및 관리 (`/api/admins`)
| 기능 | Method | Endpoint | 권한 |
| :--- | :---: | :--- | :---: |
| 관리자 가입 신청 | `POST` | `/api/admins/signup` | 전체 |
| 관리자 로그인 (JWT 발급) | `POST` | `/api/admins/login` | 전체 |
| 관리자 로그아웃 | `POST` | `/api/admins/logout` | 전체 |
| 관리자 목록 조회 | `GET` | `/api/admins` | 인증 필요 |
| 관리자 상세 조회 | `GET` | `/api/admins/{adminId}` | 인증 필요 |
| 내 정보 상세 조회 | `GET` | `/api/admins/me` | 인증 필요 |
| 내 정보 수정 | `PATCH` | `/api/admins/me/info` | 인증 필요 |
| 내 비밀번호 변경 | `PATCH` | `/api/admins/me/password` | 인증 필요 |
| 관리자 가입 승인 | `PATCH` | `/api/admins/{adminId}/approve` | `SUPER_ADMIN` |
| 관리자 가입 거절 | `PATCH` | `/api/admins/{adminId}/reject` | `SUPER_ADMIN` |
| 관리자 역할 변경 | `PATCH` | `/api/admins/{adminId}/role` | `SUPER_ADMIN` |
| 관리자 상태 변경 | `PATCH` | `/api/admins/{adminId}/status` | `SUPER_ADMIN` |
| 관리자 정보 수정 | `PATCH` | `/api/admins/{adminId}/info` | `SUPER_ADMIN` |
| 관리자 삭제 | `DELETE` | `/api/admins/{adminId}` | `SUPER_ADMIN` |

### 2. 고객 관리 (`/api/customers`)
| 기능 | Method | Endpoint | 권한 |
| :--- | :---: | :--- | :---: |
| 고객 목록 조회 | `GET` | `/api/customers` | 인증 필요 |
| 고객 상세 조회 | `GET` | `/api/customers/{customerId}` | 인증 필요 |
| 고객 정보 수정 | `PATCH` | `/api/customers/{customerId}` | 인증 필요 |
| 고객 상태 변경 | `PATCH` | `/api/customers/{customerId}/status` | 인증 필요 |
| 고객 삭제 | `DELETE` | `/api/customers/{customerId}` | `SUPER_ADMIN` |

### 3. 상품 관리 (`/api/products`)
| 기능 | Method | Endpoint | 권한 |
| :--- | :---: | :--- | :---: |
| 상품 등록 | `POST` | `/api/products` | `OPERATION_ADMIN` 이상 |
| 상품 목록 조회 | `GET` | `/api/products` | `OPERATION_ADMIN` 이상 |
| 상품 상세 조회 (리뷰 요약 포함) | `GET` | `/api/products/{productId}` | `OPERATION_ADMIN` 이상 |
| 상품 정보 수정 | `PATCH` | `/api/products/{productId}` | `OPERATION_ADMIN` 이상 |
| 상품 재고 증감 변경 | `PATCH` | `/api/products/{productId}/stock` | `OPERATION_ADMIN` 이상 |
| 상품 판매 상태 변경 | `PATCH` | `/api/products/{productId}/status` | `OPERATION_ADMIN` 이상 |
| 상품 삭제 | `DELETE` | `/api/products/{productId}` | `OPERATION_ADMIN` 이상 |

### 4. 주문 관리 (`/api/orders`)
| 기능 | Method | Endpoint | 권한 |
| :--- | :---: | :--- | :---: |
| 주문 생성 | `POST` | `/api/orders` | 인증 필요 |
| 주문 목록 조회 | `GET` | `/api/orders` | 인증 필요 |
| 주문 상세 조회 | `GET` | `/api/orders/{orderId}` | 인증 필요 |
| 주문 상태 변경 | `PATCH` | `/api/orders/{orderId}/status` | 인증 필요 |
| 주문 취소 | `PATCH` | `/api/orders/{orderId}/cancel` | 인증 필요 |

### 5. 리뷰 및 대시보드 (`/api/reviews`, `/api/dashboard`)
| 기능 | Method | Endpoint | 권한 |
| :--- | :---: | :--- | :---: |
| 리뷰 목록 조회 | `GET` | `/api/reviews` | 인증 필요 |
| 리뷰 상세 조회 | `GET` | `/api/reviews/{reviewId}` | 인증 필요 |
| 리뷰 삭제 | `DELETE` | `/api/reviews/{reviewId}` | `OPERATION_ADMIN` 이상 |
| 대시보드 데이터 조회 | `GET` | `/api/dashboard` | 인증 필요 |

## 협업 규칙

### 브랜치 전략
1. 로컬 `develop` 브랜치 최신화 후 개인 작업 브랜치 생성
2. 작업 후 커밋 및 원격 저장소 푸시
3. GitHub에서 PR 생성 (**개인 브랜치 → `develop`**, `main`이 아닌 `develop` 대상으로 생성)
4. 팀 코드 리뷰 후 `develop`에 머지
5. 머지 후 로컬 브랜치 정리 및 다음 작업 준비

- **브랜치명 통일**: 케밥 케이스(`kebab-case`)로 목적을 명확히 표기 (예: `feat/common-response`, `feat/order-cancel`)
- 작업 완료 후 로컬 테스트 통과 확인 뒤 머지
- 최소 1명 이상 코드 리뷰 후 머지
- 새 브랜치 생성 전 항상 최신 `develop` 브랜치 `pull`
- 리뷰 및 충돌 해결이 원활하도록 기능 단위로 브랜치를 분리해 작업

### 커밋 컨벤션

| 타입 | 설명 |
| :--- | :--- |
| `feat` | 새로운 기능 추가 |
| `fix` | 버그 수정 |
| `refactor` | 코드 리팩토링 |
| `docs` | 문서 작성 및 수정 |
| `chore` | 빌드, 설정, 기타 작업 |

- 커밋은 기능 단위로 나누어 작업하고, 사소한 수정 사항은 묶어서 한 번에 커밋합니다.
