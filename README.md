# StudyFit

**학습 성향 기반 스터디 팀 매칭 플랫폼**

학습 성향 설문을 기반으로 나에게 맞는 스터디 팀을 추천하고, 팀 구성 이후의 일정·목표·출석까지 관리하는 스터디 매칭 서비스입니다.

> 데이터베이스 프로그래밍 수업 팀 프로젝트 (Spring MVC + JSP, JDBC/MyBatis)

---

## 서비스 소개

공부 시간, 공부 방식, 소통 빈도가 다르면 모임을 꾸준히 이어가기 어렵습니다. StudyFit은 **나의 학습 성향에 맞는 스터디 팀**을 찾아주고, 가입한 뒤의 활동까지 한곳에서 관리합니다.

| 서비스 | 내용 |
| --- | --- |
| 회원과 학습 성향 | 6문항 설문으로 8가지 유형 중 하나를 계산 |
| 팀 생성과 가입 | 팀을 만들거나 가입 신청, 팀장이 승인·거절 |
| 팀 추천과 매칭 | 항목별 근거를 보여주고 적합도 순으로 상위 5개 팀 추천 |
| 일정과 활동 | 가능 시간, 일정, 목표, 출석을 한곳에서 관리 |

### 사용자별 이용 흐름

| 사용자 | 흐름 |
| --- | --- |
| 비회원 | 회원가입 → 학습 성향 설문 |
| 회원 | 팀 추천 및 근거 확인 → 가입 신청 / 가입 후 일정·목표 확인 |
| 팀장 | 지원자 적합도 확인 → 승인·거절 / 일정 등록·출석 기록 |

### 가입 및 운영 규칙

- 설문의 모든 문항은 필수 응답입니다.
- 같은 팀에 대기 중인 신청이 있으면 다시 신청할 수 없습니다.
- 이미 승인·거절한 신청은 다시 처리할 수 없습니다.
- 진행 중이거나 종료된 일정은 변경이 제한됩니다.

---

## 주요 화면

| **도입 화면** | **학습 성향 검사** |
| :---: | :---: |
| ![도입 화면](docs/wireframes/01-intro.png) | ![학습 성향 검사](docs/wireframes/02-survey.png) |

| **검사 결과** | **홈** |
| :---: | :---: |
| ![검사 결과](docs/wireframes/03-survey-result.png) | ![홈](docs/wireframes/04-home.png) |

| **나의 FiT 찾기** | **추천 근거** |
| :---: | :---: |
| ![나의 FiT 찾기](docs/wireframes/05-recommendation.png) | ![추천 근거](docs/wireframes/06-recommendation-reason.png) |

| **팀 홈 (팀장)** | **팀 공통 가능 시간** |
| :---: | :---: |
| ![팀 홈 (팀장)](docs/wireframes/07-team-home.png) | ![팀 공통 가능 시간](docs/wireframes/08-common-time.png) |

---

## 프로젝트 개요

| 항목 | 내용 |
| --- | --- |
| 주제 | 데이터베이스를 이용하는 응용 프로그램(서비스) 개발 |
| 분류 | Matching / 추천 + 커뮤니티 관리(스터디그룹) |
| 팀 구성 | 4인 1팀 |
| 시스템 구조 | 웹 기반 client-server, 3-tier, MVC |
| Presentation Layer | HTML, CSS, JSP, JavaScript |
| Business Layer | Java (Controller / Manager) |
| Persistence Layer | SQL, JDBC, MyBatis |
| 개발 환경 | Eclipse, Oracle, SQL Developer, Erwin, Tomcat, GitHub |

### 설계 방향

- 학습 성향 설문 결과로 8가지 `StudyType` 중 하나를 정하고, 개인 성향·활동 이력을 팀원들의 성향과 비교해 팀을 추천합니다.
- 팀 가입 이후에도 가능 시간 조율, 일정, 목표, 출석을 관리하고, 그 결과를 활동 점수로 만들어 추천에 다시 반영합니다.

---

## 주요 기능

| 구분 | 기능 |
| --- | --- |
| 회원 (FR-A) | 회원가입, 로그인·로그아웃, 학습 성향 설문 및 재검사, 마이페이지, 이름·전공 수정, 비밀번호 변경, 회원 탈퇴 |
| 팀 (FR-B) | 팀 생성, 팀 검색, 팀 상세·팀 홈, 팀 찜, 가입 신청, 가입 승인·거절, 신청 결과 조회 |
| 추천·매칭 (FR-C) | 맞춤형 팀 추천, 추천 상세, 후보자 매칭 결과 조회, 팀 구성 균형 분석 |
| 팀 활동 (FR-D) | 활동 가능 시간 등록, 팀 공통 가능 시간 계산, 팀 일정 등록·수정·삭제, 팀·개인 목표 관리, 출석 기록(팀장), 출석률·목표 달성률·활동 점수 조회 |

---

## 핵심 로직

### 학습 유형

설문의 세 가지 축을 조합해 8가지 유형을 만듭니다.

| 시간 | 계획 | 함께 | 혼자 |
| --- | --- | --- | --- |
| 아침형 | 계획형 | 부지런한 다람쥐 | 꼼꼼한 비버 |
| 아침형 | 유연형 | 활기찬 수달 | 느긋한 토끼 |
| 밤형 | 계획형 | 든든한 늑대 | 집중하는 판다 |
| 밤형 | 유연형 | 열정적인 부엉이 | 자유로운 고양이 |

### 매칭 점수

비교할 수 있는 항목만 가중 평균합니다.

| 항목 | 가중치 |
| --- | --- |
| 학습 시간대 / 학습 방식 | 각 20 |
| 계획 성향 / 소통 빈도 / 학습 강도 / 대면 여부 | 각 15 |
| 활동 이력 (반영을 선택하고 활동 점수가 있을 때) | 10 |

### 활동 점수

- 출석률 = (출석 1 + 지각 0.5 + 결석 0) ÷ 출석 기록 수
- 목표 달성률 = 달성한 목표 수 ÷ 대상 목표 수
- 활동 점수 = (출석률 × 0.5 + 목표 달성률 × 0.5) × 100

기록이 없어 계산할 수 없는 지표는 0점이 아니라 미집계로 표시합니다.

### 공통 가능 시간

요일별로 팀원들이 입력한 시간의 교집합을 구하고, 맞닿은 구간은 하나로 병합합니다.

---

## 기술 스택

| 구분 | 내용 |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 4.0.9, Spring MVC (`spring-boot-starter-webmvc`) |
| Library | Lombok, JSTL, Apache Commons DBCP2 |
| View | JSP, HTML, CSS, JavaScript |
| Data Access | JDBC (`JDBCUtil`), MyBatis (팀 일정) |
| Database | Oracle (SQL Developer, Erwin으로 설계) |
| WAS | Tomcat (Spring Boot 내장) |
| IDE / 협업 | Eclipse, GitHub |
| Build | Gradle (group: `com.DBP`) |

---

## 기본 요구사항 구현

| 요구사항 | StudyFit에서의 구현 |
| --- | --- |
| MVC 구조 | `Controller → Manager → DAO` 3계층 + JSP View |
| 테이블 5개 이상 | 13개: `member`, `study_profile`, `team`, `team_member`, `team_bookmark`, `join_application`, `availability`, `team_schedule`, `attendance_record`, `activity_goal`, `recommendation`, `match_result`, `criterion_score` |
| 다양한 관계 | 1:1 (`member`–`study_profile`), 1:N (`team`–`team_schedule`, `match_result`–`criterion_score`), M:N (`member`–`team`: 연결 테이블 `team_member`, `recommendation`–`team`: 연결 테이블 `match_result`) |
| 스키마 객체·제약 | Table, Sequence, PK / FK / NOT NULL / UNIQUE / CHECK |
| 데이터 관리·검색 | 회원·일정·목표·출석 데이터 관리, 조건별 팀 검색 (JDBC, MyBatis) |
| 트랜잭션 | 팀 생성 + 팀장 등록, 회원 탈퇴 + 대기 중인 가입 신청 거절 |
| Business Logic | 학습 유형 계산, 팀 매칭 점수 산정, 팀 균형 분석, 공통 가능 시간 계산, 출석률·활동 점수 산출 |

---

## 프로젝트 구조

요청은 `Controller → Manager → DAO` 순서로 처리됩니다.

```
src/
├─ main/java/com/DBP/StudyFit/
│  ├─ controller/    # 요청 처리, View 선택
│  ├─ manager/       # 비즈니스 로직
│  ├─ dao/           # DB 접근
│  ├─ domain/        # 도메인 클래스, enum
│  ├─ dto/           # 화면·요청용 Form / DTO
│  ├─ exception/     # 사용자 정의 예외
│  └─ JDBCUtil.java  # JDBC 공통 처리
├─ main/resources/
│  ├─ application.yml, dbinfo.properties   # 설정
│  ├─ mapper/        # MyBatis mapper XML
│  └─ static/        # CSS, JavaScript, 이미지
├─ main/webapp/WEB-INF/views/              # JSP
└─ test/java/com/DBP/StudyFit/             # 테스트
```

---

## 주요 처리 흐름

| 기능 | 요청 | 처리 |
| --- | --- | --- |
| 학습 성향 설문 | `POST /profile/survey` | 응답 검증 → 3자리 유형 코드 계산 → 프로필 저장 → 결과 화면 |
| 팀 가입 승인 | `POST /teams/{teamId}/applications/{applicationId}/approve` | 팀장 권한·대기 상태·정원 확인 → 신청 상태 변경 + 팀원 등록 (한 트랜잭션) |
| 맞춤 팀 추천 | `POST /recommendations/teams` | 정원이 남은 미가입 팀 조회 → 항목별 점수·순위 계산 → 3개 테이블에 저장 (한 트랜잭션) → Top 5 표시 |
| 가능 시간 저장 | `POST /availability/save` | 요일·시간·겹침 검사 → 기존 구간 삭제 후 새 구간 저장 |
| 팀 일정 등록 | `POST /schedule/create` | 팀장 권한·일정 검증 → MyBatis XML로 INSERT |

---

## 실행 방법

### 준비

- JDK 21
- 프로젝트 테이블과 시퀀스가 생성된 Oracle DB (접속 주소는 `application.yml`, `dbinfo.properties`에서 설정)
- DB 계정 환경 변수 `DB_USERNAME`, `DB_PASSWORD`

```bash
# macOS / Linux
export DB_USERNAME=계정
export DB_PASSWORD=비밀번호
./gradlew bootRun
```

```powershell
# Windows PowerShell
$env:DB_USERNAME="계정"
$env:DB_PASSWORD="비밀번호"
.\gradlew.bat bootRun
```

Eclipse에서는 `StudyFitApplication` 실행 구성의 Environment 탭에 두 환경 변수를 등록한 뒤 실행합니다.

실행 후 http://localhost:8080 에 접속합니다.

### 테스트

```bash
./gradlew test
```

---

## 주요 화면 주소

| 주소 | 화면 |
| --- | --- |
| `/` | 도입 화면 (로그인 후에는 홈) |
| `/user/join`, `/user/login` | 회원가입, 로그인 |
| `/profile/survey` | 학습 성향 설문 |
| `/mypage` | 마이페이지 |
| `/teams`, `/teams/new` | 팀 검색, 팀 생성 |
| `/teams/{teamId}` | 팀 상세 / 팀 홈 |
| `/my/applications`, `/my/bookmarks` | 내 신청 결과, 찜 목록 |
| `/recommendations/teams/form` | 맞춤형 팀 추천 |
| `/availability/edit?teamId=` | 활동 가능 시간 등록 |
| `/schedule/list?teamId=` | 팀 일정 |
| `/goal/list?teamId=` | 목표 |
| `/activity/score?teamId=` | 활동 점수 |


---

## 팀원 및 담당 역할

<div align="center">
<table>
  <tr>
    <td align="center" width="200">
      <a href="https://github.com/ylly5">
        <img src="https://github.com/seoapark1600.png" width="120" alt="박서아 프로필"/>
        <br/>
        <b>박서아</b>
      </a>
      <br/>
      <sub>@seoapark1600</sub>
    </td>
    <td align="center" width="200">
      <a href="https://github.com/SooyeonMoon">
        <img src="https://github.com/SooyeonMoon.png" width="120" alt="문수연 프로필"/>
        <br/>
        <b>문수연</b>
      </a>
      <br/>
      <sub>@SooyeonMoon</sub>
    </td>
    <td align="center" width="200">
      <a href="https://github.com/Eda3399">
        <img src="https://github.com/Eda3399.png" width="120" alt="김보영 프로필"/>
        <br/>
        <b>김보영</b>
      </a>
      <br/>
      <sub>@Eda3399</sub>
    </td>
    <td align="center" width="200">
      <a href="https://github.com/lojhbm">
        <img src="https://github.com/lojhbm.png" width="120" alt="임가영 프로필"/>
        <br/>
        <b>임가영</b>
      </a>
      <br/>
      <sub>@lojhbm</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="200">
       A · 회원/프로필
    </td>
    <td align="center" width="200">
      B · 팀 관리
    </td>
    <td align="center" width="200">
      C · 추천/매칭
    </td>
    <td align="center" width="200">
      D · 일정/활동
    </td>
  </tr>
  <tr>
    <td align="center" width="200">
      회원·설문 기능    
    </td>
    <td align="center" width="200">
       팀 생성·가입 처리     
    </td>
    <td align="center" width="200">
      추천·후보 적합도    
    </td>
    <td align="center" width="200">
      가능 시간·일정·목표·출석 <br> 프론트엔드·백엔드 연동   
    </td>
  </tr>
</table>
</div>

---

## 개발 컨벤션

### 브랜치 유형

| 유형 | 용도 | 브랜치명 예시 |
| --- | --- | --- |
| `feat` | 새로운 기능 | `feat/12-teamSearch` |
| `fix` | 버그 수정 | `fix/18-joinDuplicateUserId` |
| `refactor` | 동작 변경 없는 코드 개선 | `refactor/23-teamManager` |
| `chore` | 설정·의존성·배포·데이터 관리 | `chore/3-projectSetup` |
| `docs` | 문서 작성·수정 | `docs/5-readme` |
| `test` | 테스트 추가·수정 | `test/25-userDao` |
| `style` | 들여쓰기·공백 등 코드 서식 변경 | `style/26-codeFormat` |

---

### 브랜치 네이밍 컨벤션

`prefix/(이슈번호)-개발내용`

- 개발 내용은 **camelCase**로 작성합니다.

`feat/12-studySurvey`

---

### 커밋 컨벤션

`prefix: 커밋 내용(#이슈번호)`

`feat: UserDAO 작성(#3)`

`fix: 회원가입 아이디 중복 검사 오류 수정(#18)`

---

### 이슈 / PR 제목 컨벤션

`[Type] 구현 내용`

PR 제목도 이슈 제목과 동일하게 작성합니다.

`[Feat] 학습 성향 설문 구현`

`[Fix] 회원가입 아이디 중복 검사 오류 수정`
