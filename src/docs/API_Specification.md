## 인증 상세

### 01. 관리자 회원가입

**POST `/api/admins/signup`**

- 권한: 인증 불필요
- 성공: HTTP 201
- Path 변수: 없음
- Query: 없음
- 처리 규칙: 모든 필드 필수. 이름 50자 이하, 이메일 형식, 비밀번호 8자 이상, 전화번호 010-XXXX-XXXX. 이메일 소문자 정규화 후 중복 확인, 비밀번호 암호화, 초기 PENDING. role은 AdminRole 열거값.
**Request Body**

```json
{
  "name": "홍길동",
  "email": "admin@example.com",
  "password": "Example123!",
  "phone": "010-1234-5678",
  "role": "OPERATION_ADMIN"
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 409 A001 (이미 등록된 이메일입니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 201,
  "message": "관리자 계정 등록 신청이 완료되었습니다.",
  "data": {
    "id": 1,
    "name": "홍길동",
    "email": "admin@example.com",
    "phone": "010-1234-5678",
    "role": "OPERATION_ADMIN",
    "status": "PENDING",
    "createdAt": "2026-12-15T10:00:00"
  }
}
```

### 02. 관리자 로그인

**POST `/api/admins/login`**

- 권한: 인증 불필요
- 성공: HTTP 200
- Path 변수: 없음
- Query: 없음
- 처리 규칙: email과 password 필수. ACTIVE 상태의 관리자만 로그인할 수 있으며, 인증 성공 시 JWT Access Token을 발급한다.
**Request Body**

```json
{
  "success": true,
  "status": 200,
  "message": "로그인되었습니다.",
  "data": {
    "grantType": "Bearer",
    "accessToken": "{발급된 JWT Access Token}"
  }
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 401 A002 (이메일 또는 비밀번호가 일치하지 않습니다.); 403 A003 (계정 승인대기 중입니다.); 403 A004 (계정 신청이 거부되었습니다.); 403 A005 (계정이 정지되었습니다.); 403 A006 (계정이 비활성화되었습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "로그인되었습니다.",
  "data": {
    "adminId": 1,
    "email": "admin@example.com",
    "role": "OPERATION_ADMIN"
  }
}
```

### 03. 관리자 로그아웃

**POST `/api/admins/logout`**

- 권한: 인증 불필요
- 성공: HTTP 200
- Path 변수: 없음
- Query: 없음
- 처리 규칙: 인증 여부와 관계없이 호출할 수 있으며 성공 응답을 반환한다. 클라이언트에서 Access Token을 제거해야 한다. 서버 측 토큰 무효화는 현재 구현되어 있지 않다.
- Request Body: 없음
**주요 오류:** 별도 도메인 오류 없음(공통 오류 적용)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "로그아웃되었습니다."
}
```

### 04. 관리자 가입 승인

**PATCH `/api/admins/{adminId}/approve`**

- 권한: SUPER_ADMIN
- 성공: HTTP 200
- Path 변수: adminId (Long, 필수)
- Query: 없음
- 처리 규칙: PENDING → ACTIVE; 승인 일시 저장.
- Request Body: 없음
**주요 오류:** 409 A009 (현재 상태에서는 해당 상태로 변경할 수 없습니다.); 404 A010 (해당 관리자 계정이 존재하지 않습니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "관리자 가입이 승인되었습니다.",
  "data": {
    "id": 1,
    "name": "홍길동",
    "email": "admin@example.com",
    "phone": "010-1234-5678",
    "role": "OPERATION_ADMIN",
    "status": "ACTIVE",
    "createdAt": "2026-12-15T10:00:00"
  }
}
```

### 05. 관리자 가입 거절

**PATCH `/api/admins/{adminId}/reject`**

- 권한: SUPER_ADMIN
- 성공: HTTP 200
- Path 변수: adminId (Long, 필수)
- Query: 없음
- 처리 규칙: rejectReason 필수, 255자 이하. PENDING → REJECTED; 거절 일시·사유 저장.
**Request Body**

```json
{
  "rejectReason": "신청 조건 미충족"
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 409 A009 (현재 상태에서는 해당 상태로 변경할 수 없습니다.); 404 A010 (해당 관리자 계정이 존재하지 않습니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "관리자 가입이 거절되었습니다.",
  "data": {
    "id": 1,
    "name": "홍길동",
    "email": "admin@example.com",
    "phone": "010-1234-5678",
    "role": "OPERATION_ADMIN",
    "status": "REJECTED",
    "createdAt": "2026-12-15T10:00:00"
  }
}
```
## 관리자 관리 상세

### 06. 관리자 목록 조회

**GET `/api/admins`**

- 권한: SUPER_ADMIN
- 성공: HTTP 200
- Path 변수: 없음
- Query: keyword(String, 선택: 이름/이메일 부분 검색), role(AdminRole, 선택), status(AdminStatus, 선택), page(int=0), size(int=10), sort(String=createdAt,desc)
- 처리 규칙: 논리삭제 제외; Spring Pageable(0부터 시작).
- Request Body: 없음
주요 오류: 400 E001 (입력값이 올바르지 않습니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)

**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "관리자 목록을 조회했습니다.",
  "data": {
    "content": [
      {
        "id": 1,
        "name": "홍길동",
        "email": "admin@example.com",
        "phone": "010-1234-5678",
        "role": "OPERATION_ADMIN",
        "status": "ACTIVE",
        "createdAt": "2026-12-15T10:00:00",
        "approvedAt": "2026-12-15T10:00:00"
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 10,
      "sort": {
        "empty": false,
        "sorted": true,
        "unsorted": false
      },
      "offset": 0,
      "paged": true,
      "unpaged": false
    },
    "totalElements": 1,
    "totalPages": 1,
    "last": true,
    "size": 10,
    "number": 0,
    "sort": {
      "empty": false,
      "sorted": true,
      "unsorted": false
    },
    "first": true,
    "numberOfElements": 1,
    "empty": false
  }
}
```

### 07. 관리자 상세 조회

**GET `/api/admins/{adminId}`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 200
- Path 변수: adminId (Long, 필수)
- Query: 없음
- 처리 규칙: 상세 DTO에는 id가 포함되지 않음.
- Request Body: 없음
**주요 오류:** 404 A010 (해당 관리자 계정이 존재하지 않습니다.); 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "관리자 상세 정보를 조회했습니다.",
  "data": {
    "name": "홍길동",
    "email": "admin@example.com",
    "phone": "010-1234-5678",
    "role": "OPERATION_ADMIN",
    "status": "ACTIVE",
    "createdAt": "2026-12-15T10:00:00",
    "approvedAt": "2026-12-15T10:00:00"
  }
}
```

### 08. 관리자 역할 변경

**PATCH `/api/admins/{adminId}/role`**

- 권한: SUPER_ADMIN
- 성공: HTTP 200
- Path 변수: adminId (Long, 필수)
- Query: 없음
- 처리 규칙: role 필수. 자기 자신 변경 금지; PENDING/REJECTED 및 기존 역할과 동일한 값 불가. 기존에 발급된 JWT의 역할 정보는 즉시 갱신되지 않음.
**Request Body**

```json
{
  "role": "CS_ADMIN"
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 409 A009 (현재 상태에서는 해당 상태로 변경할 수 없습니다.); 404 A010 (해당 관리자 계정이 존재하지 않습니다.); 409 A011 (이미 해당 역할입니다.); 403 A012 (자기 자신의 역할, 상태 변경이나 삭제는 할 수 없습니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "관리자 역할이 변경되었습니다.",
  "data": {
    "id": 1,
    "name": "홍길동",
    "email": "admin@example.com",
    "phone": "010-1234-5678",
    "role": "CS_ADMIN",
    "status": "ACTIVE",
    "createdAt": "2026-12-15T10:00:00"
  }
}
```

### 09. 관리자 상태 변경

**PATCH `/api/admins/{adminId}/status`**

- 권한: SUPER_ADMIN
- 성공: HTTP 200
- Path 변수: adminId (Long, 필수)
- Query: 없음
- 처리 규칙: status 필수. 자기 자신 변경 금지; 승인된 관리자의 ACTIVE/INACTIVE/SUSPENDED 간 변경만 가능하며 동일 상태 변경 불가. 기존 JWT의 즉시 무효화는 구현되어 있지 않음.
**Request Body**

```json
{
  "status": "SUSPENDED"
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 409 A009 (현재 상태에서는 해당 상태로 변경할 수 없습니다.); 404 A010 (해당 관리자 계정이 존재하지 않습니다.); 403 A012 (자기 자신의 역할, 상태 변경이나 삭제는 할 수 없습니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "관리자 상태가 변경되었습니다.",
  "data": {
    "id": 1,
    "name": "홍길동",
    "email": "admin@example.com",
    "phone": "010-1234-5678",
    "role": "OPERATION_ADMIN",
    "status": "SUSPENDED",
    "createdAt": "2026-12-15T10:00:00"
  }
}
```

### 10. 관리자 정보 수정

**PATCH `/api/admins/{adminId}/info`**

- 권한: SUPER_ADMIN
- 성공: HTTP 200
- Path 변수: adminId (Long, 필수)
- Query: 없음
- 처리 규칙: name/email/phone 중 하나 이상. name 50자 이하 및 공백 금지, email 형식·중복 확인, phone 010-XXXX-XXXX 형식. 누락 필드는 유지.
**Request Body**

```json
{
  "name": "홍관리자"
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 409 A001 (이미 등록된 이메일입니다.); 404 A010 (해당 관리자 계정이 존재하지 않습니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "관리자 정보가 변경되었습니다.",
  "data": {
    "id": 1,
    "name": "홍관리자",
    "email": "admin@example.com",
    "phone": "010-1234-5678",
    "role": "OPERATION_ADMIN",
    "status": "ACTIVE",
    "createdAt": "2026-12-15T10:00:00"
  }
}
```

### 11. 관리자 삭제

**DELETE `/api/admins/{adminId}`**

- 권한: SUPER_ADMIN
- 성공: HTTP 200
- Path 변수: adminId (Long, 필수)
- Query: 없음
- 처리 규칙: 자기 자신 삭제 불가. 논리삭제 방식 적용. 기존 JWT의 즉시 무효화는 구현되어 있지 않음.
- Request Body: 없음
**주요 오류:** 404 A010 (해당 관리자 계정이 존재하지 않습니다.); 403 A012 (자기 자신의 역할, 상태 변경이나 삭제는 할 수 없습니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "관리자가 삭제되었습니다."
}
```

### 12. 내 프로필 조회

**GET `/api/admins/me`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 200
- Path 변수: 없음
- Query: 없음
- 처리 규칙: JWT에서 인증된 관리자 ID를 사용하여 본인의 프로필 정보를 조회한다.
- Request Body: 없음
**주요 오류:** 404 A010 (해당 관리자 계정이 존재하지 않습니다.); 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "내 상세 정보를 조회했습니다.",
  "data": {
    "name": "홍길동",
    "email": "admin@example.com",
    "phone": "010-1234-5678",
    "role": "OPERATION_ADMIN",
    "status": "ACTIVE",
    "createdAt": "2026-12-15T10:00:00",
    "approvedAt": "2026-12-15T10:00:00"
  }
}
```

### 13. 내 비밀번호 변경

**PATCH `/api/admins/me/password`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 200
- Path 변수: 없음
- Query: 없음
- 처리 규칙: 두 값 필수, 새 비밀번호 8자 이상. 기존 비밀번호 검증 및 동일 비밀번호 차단.
**Request Body**

```json
{
  "currentPassword": "Example123!",
  "newPassword": "NewExample123!"
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 404 A010 (해당 관리자 계정이 존재하지 않습니다.); 401 A013 (비밀번호가 일치하지 않습니다.); 400 A014 (현재 비밀번호와 동일한 비밀번호로 변경할 수 없습니다.); 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "비밀번호가 변경되었습니다."
}
```

### 14. 내 프로필 수정

**PATCH `/api/admins/me/info`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 200
- Path 변수: 없음
- Query: 없음
- 처리 규칙: 관리자 정보 수정과 동일한 검증 규칙을 적용한다. JWT에서 인증된 관리자 ID를 사용하여 본인의 정보를 수정한다.
**Request Body**

```json
{
  "phone": "010-5555-6666"
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 409 A001 (이미 등록된 이메일입니다.); 404 A010 (해당 관리자 계정이 존재하지 않습니다.); 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "정보가 변경되었습니다.",
  "data": {
    "id": 1,
    "name": "홍길동",
    "email": "admin@example.com",
    "phone": "010-5555-6666",
    "role": "OPERATION_ADMIN",
    "status": "ACTIVE",
    "createdAt": "2026-12-15T10:00:00"
  }
}
```

## 고객 관리 상세

### 15. 고객 목록 조회

**GET `/api/customers`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 200
- Path 변수: 없음
- Query: keyword(String, 선택), page(int=1), size(int=10), sortBy(String=createdAt; name/email/createdAt), direction(String=desc; asc/desc), status(CustomerStatus, 선택)
- 처리 규칙: page/size ≥ 1. 논리삭제 제외; 키워드·상태 필터링.
- Request Body: 없음
**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "조회가 완료되었습니다.",
  "data": {
    "customers": [
      {
        "id": 1,
        "name": "김고객",
        "email": "customer@example.com",
        "phoneNumber": "010-1111-2222",
        "status": "ACTIVE",
        "createdAt": "2026-12-15T10:00:00"
      }
    ],
    "pagination": {
      "currentPage": 1,
      "pageSize": 10,
      "totalElements": 1,
      "totalPages": 1
    }
  }
}
```
### 16. 고객 상세 조회

**GET `/api/customers/{customerId}`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 200
- Path 변수: customerId (Long, 필수)
- Query: 없음
- 처리 규칙: 논리삭제 고객 제외.
- Request Body: 없음
**주요 오류:** 404 C001 (존재하지 않는 고객입니다.); 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "조회가 완료 되었습니다",
  "data": {
    "id": 1,
    "name": "김고객",
    "email": "customer@example.com",
    "phoneNumber": "010-1111-2222",
    "status": "ACTIVE",
    "createdAt": "2026-12-15T10:00:00"
  }
}
```

### 17. 고객 정보 수정

**PATCH `/api/customers/{customerId}`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 200
- Path 변수: customerId (Long, 필수)
- Query: 없음
- 처리 규칙: name/email/phoneNumber 선택, 입력한 값은 공백 불가, 이메일 형식 확인 및 중복 검사. 현재 구현은 중복 시 A001(고객용 C002가 아님).
**Request Body**

```json
{
  "name": "김수정"
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 404 C001 (존재하지 않는 고객입니다.); 409 A001 (이미 등록된 이메일입니다.); 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "수정이 완료 되었습니다",
  "data": {
    "name": "김수정",
    "email": "customer@example.com",
    "phoneNumber": "010-1111-2222",
    "status": "ACTIVE",
    "createdAt": "2026-12-15T10:00:00",
    "customerId": 1,
    "updatedAt": "2026-12-15T10:00:00"
  }
}
```

### 18. 고객 상태 변경

**PATCH `/api/customers/{customerId}/status`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 200
- Path 변수: customerId (Long, 필수)
- Query: 없음
- 처리 규칙: status 필수; ACTIVE/INACTIVE/SUSPENDED.
**Request Body**

```json
{
  "status": "INACTIVE"
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 404 C001 (존재하지 않는 고객입니다.); 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "상태 변경이 완료 되었습니다.",
  "data": {
    "name": "김고객",
    "email": "customer@example.com",
    "phoneNumber": "010-1111-2222",
    "status": "INACTIVE",
    "createdAt": "2026-12-15T10:00:00",
    "customerId": 1,
    "updatedAt": "2026-12-15T10:00:00"
  }
}
```

### 19. 고객 삭제

**DELETE `/api/customers/{customerId}`**

- 권한: SUPER_ADMIN
- 성공: HTTP 200
- Path 변수: customerId (Long, 필수)
- Query: 없음
- 처리 규칙: 논리삭제, 삭제 일시 기록.
- Request Body: 없음
**주요 오류:** 404 C001 (존재하지 않는 고객입니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "삭제 되었습니다"
}
```

## 상품 관리 상세

### 20. 상품 등록

**POST `/api/products`**

- 권한: OPERATION_ADMIN 또는 SUPER_ADMIN
- 성공: HTTP 201
- Path 변수: 없음
- Query: 없음
- 처리 규칙: 모든 필드 필수. name 공백 불가, price/stock ≥ 0. 관리자 ID는 JWT에서 취득하며 요청 본문에 adminId는 불필요하다.
**Request Body**

```json
{
  "name": "기계식 키보드",
  "category": "ELECTRONIC",
  "price": 120000,
  "stock": 15,
  "status": "ON_SALE"
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 201,
  "message": "상품을 등록했습니다.",
  "data": {
    "id": 1,
    "name": "기계식 키보드",
    "category": "ELECTRONIC",
    "price": 120000,
    "stock": 15,
    "status": "ON_SALE",
    "createdAt": "2026-12-15T10:00:00"
  }
}
```

### 21. 상품 목록 조회

**GET `/api/products`**

- 권한: OPERATION_ADMIN 또는 SUPER_ADMIN
- 성공: HTTP 200
- Path 변수: 없음
- Query: keyword(String, 선택: 상품명), page(int=1), size(int=10), sort(String=created; price/stock/created), order(String=desc; asc/desc), category(ProductCategory, 선택), status(ProductStatus, 선택)
- 처리 규칙: page/size ≥ 1. 삭제 제외. 동순위 id 오름차순.
- Request Body: 없음
**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "리스트를 조회했습니다.",
  "data": {
    "products": [
      {
        "id": 1,
        "name": "기계식 키보드",
        "category": "ELECTRONIC",
        "price": 120000,
        "stock": 15,
        "status": "ON_SALE",
        "createdAt": "2026-12-15T10:00:00",
        "adminName": "홍길동"
      }
    ],
    "page": 1,
    "size": 10,
    "totalElements": 1,
    "totalPages": 1
  }
}
```

### 22. 상품 상세 조회

**GET `/api/products/{productId}`**

- 권한: OPERATION_ADMIN 또는 SUPER_ADMIN
- 성공: HTTP 200
- Path 변수: productId (Long, 필수)
- Query: 없음
- 처리 규칙: 논리삭제 제외. 리뷰 요약(평균, 개수, 1~5점 분포, 최근 3개) 포함. 응답에는 id 없음.
- Request Body: 없음
**주요 오류:** 404 E002 (대상을 찾을 수 없습니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "상품을 조회했습니다.",
  "data": {
    "name": "기계식 키보드",
    "category": "ELECTRONIC",
    "price": 120000,
    "stock": 15,
    "status": "ON_SALE",
    "createdAt": "2026-12-15T10:00:00",
    "adminName": "홍길동",
    "adminEmail": "admin@example.com",
    "reviewSummary": {
      "averageRating": 5.0,
      "totalCount": 1,
      "ratingCounts": {
        "1": 0,
        "2": 0,
        "3": 0,
        "4": 0,
        "5": 1
      },
      "recentReviews": [
        {
          "customerName": "김고객",
          "rating": 5,
          "content": "만족합니다.",
          "createdAt": "2026-12-15T10:00:00"
        }
      ]
    }
  }
}
```

### 23. 상품 정보 수정

**PATCH `/api/products/{productId}`**

- 권한: OPERATION_ADMIN 또는 SUPER_ADMIN
- 성공: HTTP 200
- Path 변수: productId (Long, 필수)
- Query: 없음
- 처리 규칙: name/category/price 모두 필수; price ≥ 0. 재고·상태는 별도 API.
**Request Body**

```json
{
  "name": "기계식 키보드 V2",
  "category": "ELECTRONIC",
  "price": 125000
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 404 E002 (대상을 찾을 수 없습니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "상품 정보를 변경했습니다.",
  "data": {
    "id": 1,
    "name": "기계식 키보드 V2",
    "category": "ELECTRONIC",
    "price": 125000
  }
}
```

### 24. 상품 재고 변경

**PATCH `/api/products/{productId}/stock`**

- 권한: OPERATION_ADMIN 또는 SUPER_ADMIN
- 성공: HTTP 200
- Path 변수: productId (Long, 필수)
- Query: 없음
- 처리 규칙: stockDelta 필수(양수 증가, 음수 감소, 0 가능). 결과는 0~Integer.MAX_VALUE. 단종은 유지하고 그 외 재고 0이면 SOLD_OUT, 양수면 ON_SALE.
**Request Body**

```json
{
  "stockDelta": -2
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 404 E002 (대상을 찾을 수 없습니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "상품 재고를 변경했습니다.",
  "data": {
    "productId": 1,
    "stock": 13,
    "status": "ON_SALE"
  }
}
```

### 25. 상품 상태 변경

**PATCH `/api/products/{productId}/status`**

- 권한: OPERATION_ADMIN 또는 SUPER_ADMIN
- 성공: HTTP 200
- Path 변수: productId (Long, 필수)
- Query: 없음
- 처리 규칙: status 필수; 재고 양수일 때 SOLD_OUT 불가, 0 이하일 때 ON_SALE 불가.
**Request Body**

```json
{
  "status": "DISCONTINUED"
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 404 E002 (대상을 찾을 수 없습니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "상품 상태를 변경했습니다.",
  "data": {
    "id": 1,
    "name": "기계식 키보드",
    "category": "ELECTRONIC",
    "stock": 15,
    "status": "DISCONTINUED"
  }
}
```

### 26. 상품 삭제

**DELETE `/api/products/{productId}`**

- 권한: OPERATION_ADMIN 또는 SUPER_ADMIN
- 성공: HTTP 200
- Path 변수: productId (Long, 필수)
- Query: 없음
- 처리 규칙: 상품 논리삭제.
- Request Body: 없음
**주요 오류:** 404 E002 (대상을 찾을 수 없습니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "상품을 삭제했습니다."
}
```

## 주문 관리 상세

### 27. 주문 생성

**POST `/api/orders`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 201
- Path 변수: 없음
- Query: 없음
- 처리 규칙: 모든 값 필수이며 1 이상. 고객·상품 미삭제, 상품 ON_SALE 및 충분한 재고 조건을 검증한다. JWT에서 인증된 관리자 ID를 사용하며 주문번호 자동 생성, 주문 당시 단가 및 총액 계산, 초기 PENDING 상태 설정, 트랜잭션과 상품 비관적 쓰기 잠금을 통한 재고 차감을 처리한다.
**Request Body**

```json
{
  "customerId": 1,
  "productId": 1,
  "quantity": 2
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 404 C001 (존재하지 않는 고객입니다.); 404 E002 (대상을 찾을 수 없습니다.); 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 201,
  "message": "주문이 생성되었습니다.",
  "data": {
    "orderId": 1,
    "orderNumber": "ORD-20261215-0123456789ABCDEF0123456789ABCDEF",
    "customerId": 1,
    "adminId": 1,
    "productId": 1,
    "quantity": 2,
    "unitPrice": 120000,
    "totalPrice": 240000,
    "status": "PENDING",
    "createdAt": "2026-12-15T10:00:00"
  }
}
```

### 28. 주문 목록 조회

**GET `/api/orders`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 200
- Path 변수: 없음
- Query: keyword(String, 선택: 주문번호/고객명), customerId(Long, 선택), status(OrderStatus, 선택), page(int=1), size(int=10; 최대 100), sort(String=createdAt,desc; createdAt/updatedAt/totalPrice/id 및 asc/desc)
- 처리 규칙: 유효한 page/size 및 정렬 검증. 빈 결과도 200, content 빈 배열.
- Request Body: 없음
**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "주문 목록을 조회했습니다.",
  "data": {
    "content": [
      {
        "orderId": 1,
        "orderNumber": "ORD-20261215-0123456789ABCDEF0123456789ABCDEF",
        "customerId": 1,
        "adminId": 1,
        "productId": 1,
        "quantity": 2,
        "totalPrice": 240000,
        "status": "PENDING",
        "createdAt": "2026-12-15T10:00:00",
        "customerName": "김고객",
        "productName": "기계식 키보드",
        "adminName": "홍길동",
        "adminEmail": "admin@example.com",
        "adminRole": "OPERATION_ADMIN"
      }
    ],
    "page": 1,
    "size": 10,
    "totalElements": 1,
    "totalPages": 1
  }
}
```

### 29. 주문 상세 조회

**GET `/api/orders/{orderId}`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 200
- Path 변수: orderId (Long, 필수)
- Query: 없음
- 처리 규칙: 고객·상품·관리자 정보 및 당시 단가, 취소 사유 제공. admin 관련 필드와 cancelReason은 null 가능.
- Request Body: 없음
**주요 오류:** 404 O001 (존재하지 않는 주문입니다.); 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "주문 상세 정보를 조회했습니다.",
  "data": {
    "orderId": 1,
    "orderNumber": "ORD-20261215-0123456789ABCDEF0123456789ABCDEF",
    "customerId": 1,
    "adminId": 1,
    "productId": 1,
    "quantity": 2,
    "totalPrice": 240000,
    "status": "PENDING",
    "createdAt": "2026-12-15T10:00:00",
    "customerName": "김고객",
    "productName": "기계식 키보드",
    "adminName": "홍길동",
    "adminEmail": "admin@example.com",
    "adminRole": "OPERATION_ADMIN",
    "unitPrice": 120000,
    "customerEmail": "customer@example.com",
    "cancelReason": null,
    "updatedAt": "2026-12-15T10:00:00"
  }
}
```

### 30. 주문 상태 변경

**PATCH `/api/orders/{orderId}/status`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 200
- Path 변수: orderId (Long, 필수)
- Query: 없음
- 처리 규칙: status 필수. PENDING → SHIPPING → DELIVERED만 허용; 취소는 별도 API. 주문 비관적 쓰기 잠금.
**Request Body**

```json
{
  "status": "SHIPPING"
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 404 O001 (존재하지 않는 주문입니다.); 409 O002 (변경할 수 없는 주문 상태입니다.); 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "주문 상태가 변경되었습니다.",
  "data": {
    "orderId": 1,
    "orderNumber": "ORD-20261215-0123456789ABCDEF0123456789ABCDEF",
    "status": "SHIPPING",
    "updatedAt": "2026-12-15T10:00:00"
  }
}
```

### 31. 주문 취소

**PATCH `/api/orders/{orderId}/cancel`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 200
- Path 변수: orderId (Long, 필수)
- Query: 없음
- 처리 규칙: cancelReason 필수·255자 이하. PENDING만 취소 가능, 재고 복구, 주문과 상품 비관적 쓰기 잠금. 중복 취소 및 배송중/배송완료 취소 불가.
**Request Body**

```json
{
  "cancelReason": "고객 요청"
}
```

**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 404 O001 (존재하지 않는 주문입니다.); 409 O003 (준비중인 주문만 취소할 수 있습니다.); 404 E002 (대상을 찾을 수 없습니다.); 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "주문이 취소되었습니다.",
  "data": {
    "orderId": 1,
    "orderNumber": "ORD-20261215-0123456789ABCDEF0123456789ABCDEF",
    "status": "CANCELED",
    "cancelReason": "고객 요청",
    "updatedAt": "2026-12-15T10:00:00"
  }
}
```

## 리뷰 관리 상세

### 32. 리뷰 목록 조회

**GET `/api/reviews`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 200
- Path 변수: 없음
- Query: keyword(String, 선택: 고객명/상품명), rating(Integer, 선택: 1~5), page(int=0), size(int=10), sort(String=createdAt,desc)
- 처리 규칙: 논리삭제 제외, Spring Pageable(0부터 시작).
- Request Body: 없음
**주요 오류:** 400 E001 (입력값이 올바르지 않습니다.); 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "리뷰 목록을 조회했습니다.",
  "data": {
    "content": [
      {
        "id": 1,
        "orderNumber": "ORD-20261215-0123456789ABCDEF0123456789ABCDEF",
        "customerName": "김고객",
        "productName": "기계식 키보드",
        "rating": 5,
        "content": "만족합니다.",
        "createdAt": "2026-12-15T10:00:00"
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 10,
      "sort": {
        "empty": false,
        "sorted": true,
        "unsorted": false
      },
      "offset": 0,
      "paged": true,
      "unpaged": false
    },
    "totalElements": 1,
    "totalPages": 1,
    "last": true,
    "size": 10,
    "number": 0,
    "sort": {
      "empty": false,
      "sorted": true,
      "unsorted": false
    },
    "first": true,
    "numberOfElements": 1,
    "empty": false
  }
}
```

### 33. 리뷰 상세 조회

**GET `/api/reviews/{reviewId}`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 200
- Path 변수: reviewId (Long, 필수)
- Query: 없음
- 처리 규칙: 삭제된 리뷰 제외. 상세 응답에는 id/orderNumber 없음.
- Request Body: 없음
**주요 오류:** 404 R001 (해당 리뷰가 존재하지 않습니다.); 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "리뷰 상세 정보를 조회했습니다.",
  "data": {
    "productName": "기계식 키보드",
    "customerName": "김고객",
    "createdAt": "2026-12-15T10:00:00",
    "rating": 5,
    "content": "만족합니다.",
    "customerEmail": "customer@example.com"
  }
}
```

### 34. 리뷰 삭제

**DELETE `/api/reviews/{reviewId}`**

- 권한: OPERATION_ADMIN 또는 SUPER_ADMIN
- 성공: HTTP 200
- Path 변수: reviewId (Long, 필수)
- Query: 없음
- 처리 규칙: 논리삭제 및 삭제 관리자 ID(deleted_by) 기록.
- Request Body: 없음
**주요 오류:** 404 R001 (해당 리뷰가 존재하지 않습니다.); 401 A007 (로그인이 필요합니다.); 403 A008 (해당 작업에 대한 권한이 없습니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "리뷰가 삭제되었습니다."
}
```

## 대시보드 상세

### 35. 대시보드 조회

**GET `/api/dashboard`**

- 권한: 로그인 관리자(모든 역할)
- 성공: HTTP 200
- Path 변수: 없음
- Query: 없음
- 처리 규칙: 전체/오늘 통계, 재고 5 이하 저재고, 0 이하 품절, 취소 주문 제외 금액 합계(결제 완료 매출 의미 아님), 최근 주문 10건. 오늘은 서버 LocalDate 기준, 논리삭제 가능한 도메인은 삭제 제외.
- Request Body: 없음
**주요 오류:** 401 A007 (로그인이 필요합니다.)
**Response 예시**

```json
{
  "success": true,
  "status": 200,
  "message": "대시보드 데이터를 조회했습니다.",
  "data": {
    "summary": {
      "totalAdmins": 1,
      "activeAdmins": 1,
      "totalCustomers": 1,
      "activeCustomers": 1,
      "totalProducts": 1,
      "lowStockProducts": 0,
      "totalOrders": 1,
      "todayOrders": 1,
      "totalReviews": 1,
      "averageRating": 5.0
    },
    "widgets": {
      "totalSales": 240000,
      "todaySales": 240000,
      "pendingOrders": 1,
      "shippingOrders": 0,
      "deliveredOrders": 0,
      "lowStockProducts": 0,
      "outOfStockProducts": 0
    },
    "charts": {
      "reviewRatingDistribution": {
        "1": 0,
        "2": 0,
        "3": 0,
        "4": 0,
        "5": 1
      },
      "customerStatusDistribution": {
        "ACTIVE": 1,
        "INACTIVE": 0,
        "SUSPENDED": 0
      },
      "productCategoryDistribution": {
        "ELECTRONIC": 1,
        "FASHION": 0,
        "FOOD": 0
      }
    },
    "recentOrders": [
      {
        "orderId": 1,
        "orderNumber": "ORD-20261215-0123456789ABCDEF0123456789ABCDEF",
        "customerName": "김고객",
        "productName": "기계식 키보드",
        "totalPrice": 240000,
        "status": "PENDING"
      }
    ]
  }
}
```