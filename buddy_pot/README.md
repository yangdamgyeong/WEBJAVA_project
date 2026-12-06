# 동행팟 (buddy_pot) — 공연 교통 동행 모집 게시판

수업 실습(Mission-WEB-MVC)과 같은 **직접 만든 MVC 구조**로 만들었다.

```
*.do 요청 → DispatcherServlet → HandlerMapping(URI → Controller)
         → Controller → Service → DAO(JDBC) → Oracle
         → JSP 경로 반환이면 forward, "redirect:/..." 이면 sendRedirect
         → 업무 규칙 위반(BizException)은 알림창(msg.jsp) 후 이전 페이지로
```

## 실행 방법

1. **DB** : SQL Developer 에서 hr 계정으로 `sql/buddy_pot.sql` 전체 실행 (F5)
   - 처음 실행할 때 나오는 DROP 오류는 무시해도 된다.
   - 접속 정보가 다르면 `com.buddypot.util.ConnectionFactory` 의 URL·계정을 수정
2. **Eclipse** : `buddy_pot` 폴더를 기존 위치에 덮어쓰거나 Import → Existing Projects
   - jar 는 저장소에 없으므로 `src/main/webapp/WEB-INF/lib` 에 직접 넣는다 : `ojdbc11.jar`, `jakarta.servlet.jsp.jstl-3.0.1.jar`, `jakarta.servlet.jsp.jstl-api-3.0.2.jar`
   - Tomcat 10.1 (Jakarta) 서버에 추가 후 실행
3. `http://localhost:8080/buddy_pot/` 접속

### 테스트 계정
| 아이디 | 비밀번호 | 비고 |
|---|---|---|
| admin | admin1234 | 관리자 (공연 등록·상태 변경) |
| user1 | user1234 | 여성, 샘플 팟 작성자 |
| user2 | user1234 | 여성, 샘플 팟 작성자 |

## 패키지 구조

```
com.buddypot
├─ framework   DispatcherServlet, HandlerMapping
├─ controller  Controller 인터페이스 + 기능별 컨트롤러 27개
├─ member      vo / dao / service   회원가입·로그인·마이페이지
├─ event       vo / dao / service   공연 (관리자 등록)
├─ board       vo / dao / service   동행 모집글 + 검색·페이징
├─ comment     vo / dao / service   댓글 (논리 삭제)
├─ apply       vo / dao / service   동행 신청·수락·취소
├─ listener    AutoStatusListener   10분마다 출발 지난 글 자동 종료
└─ util        ConnectionFactory, JDBCClose, WebUtil, PasswordUtil(SHA-256),
               ContentFilter(금칙어·전화번호·계좌번호 차단), BizException
```

## URI 정보

| 기능 | URI | Controller | View |
|---|---|---|---|
| 메인 | /main.do | MainController | /main.jsp |
| 회원가입 폼 / 처리 | /member/joinForm.do, /member/join.do | MemberJoinForm·MemberJoin | /member/joinForm.jsp |
| 로그인 폼 / 처리 | /member/loginForm.do, /member/login.do | LoginForm·LoginProcess | /member/loginForm.jsp |
| 로그아웃 | /member/logout.do | LogoutController | → 메인 |
| 마이페이지 | /member/myPage.do | MyPageController | /member/myPage.jsp |
| 정보 수정 | /member/modifyForm.do, /member/modify.do | MemberModifyForm·MemberModify | /member/modifyForm.jsp |
| 공연 목록 / 공연별 팟 | /event/list.do, /event/detail.do | EventList·EventDetail | /event/list.jsp, detail.jsp |
| 공연 등록 (관리자) | /admin/event/writeForm.do, /admin/event/write.do | AdminEventWriteForm·AdminEventWrite | /admin/event/writeForm.jsp |
| 공연 상태 변경 (관리자) | /admin/event/status.do | AdminEventStatus | → 공연 상세 |
| 동행 목록 (필터·검색·페이징) | /board/list.do | BoardListController | /board/list.jsp |
| 동행 상세 | /board/detail.do | BoardDetailController | /board/detail.jsp |
| 동행 등록 | /board/writeForm.do, /board/write.do | BoardWriteForm·BoardWrite | /board/writeForm.jsp |
| 동행 수정 | /board/modifyForm.do, /board/modify.do | BoardModifyForm·BoardModify | /board/writeForm.jsp (재사용) |
| 동행 삭제 | /board/delete.do | BoardDeleteController | → 목록 |
| 조기 마감 / 재오픈 | /board/status.do | BoardStatusController | → 상세 |
| 댓글 작성 / 삭제 | /comment/write.do, /comment/delete.do | CommentWrite·CommentDelete | → 상세 |
| 동행 신청 | /apply/request.do | ApplyRequestController | → 상세 |
| 신청 수락 / 거절 | /apply/decide.do | ApplyDecideController | → 상세 |
| 신청 취소 | /apply/cancel.do | ApplyCancelController | → 상세 / 마이페이지 |

## 명세서 대비 구현 범위

**구현함**
- USER-FUNC-01 회원가입 (중복 검사, SHA-256 암호화, 이용 수칙 동의) — 이메일 인증은 향후 확장
- USER-FUNC-02 로그인 (정지 계정 차단, 5회 실패 시 5분 제한), COMMON-FUNC-01 로그아웃
- USER-FUNC-03/04 마이페이지 조회·수정 (작성 팟, 신청 내역, 매너 온도)
- USER-FUNC-06 목록 (공연·방향·이동수단·키워드·모집중 필터, 페이징, 남은 자리·1인 비용)
- USER-FUNC-07 상세 (조회수, 만남 장소·오픈채팅은 수락자에게만 공개, 비슷한 팟 3건)
- USER-FUNC-08/09/10 등록·수정·삭제 (금칙어·연락처 필터, 하루 3건 제한, 중복 글 차단,
  자차 실비 동의, 수락 인원 있으면 삭제 대신 취소)
- USER-FUNC-11 모집 상태 (정원 도달 시 자동 마감, 조기 마감, 재오픈)
- USER-FUNC-12/25 댓글 작성·논리 삭제
- USER-FUNC-13 공연 목록·공연별 팟 (갈 때 / 올 때)
- USER-FUNC-14/15/16 신청·수락/거절·취소 (동성 조건, 시간대 중복, **트랜잭션 + FOR UPDATE 로
  정원 초과 방지**, 출발 3시간 이내 수락 취소는 '늦은 취소' + 매너 온도 감점)
- USER-FUNC-18 비용 분담 계산 (JS + 서버 재계산)
- ADMIN-FUNC-05 공연 관리 (등록, 상태 변경 시 팟 자동 취소·마감)
- SYSTEM-FUNC-01 출발 시간 지난 글 자동 종료 (ServletContextListener + ScheduledExecutorService)

**향후 확장** : 이메일 인증, 참여 확정·탑승 확인·정산, 노쇼 신고·소명, 후기, 신고·블라인드,
알림, 북마크, 관리자 회원 제재·금칙어 DB 관리·공지사항·대시보드

## 외부 API 키 설정 (카카오 지도 · KOPIS)

`src/main/webapp/WEB-INF/keys.properties.example` 을 같은 폴더에 `keys.properties` 로 복사하고 값을 넣은 뒤 서버를 재시작한다.
`keys.properties` 는 `.gitignore` 에 들어 있어서 GitHub 에 올라가지 않는다. (`KeyConfigListener` 가 읽어서 context-param 으로 등록)

| 키 이름 | 어디서 받나 | 쓰이는 곳 |
|---|---|---|
| `kakaoJsKey` | developers.kakao.com → 내 애플리케이션 → 앱 키 → **JavaScript 키** (카카오맵 사용 설정 ON, JavaScript SDK 도메인에 `http://localhost:8080` 등록) | 동행 상세 화면 경로 지도, 글쓰기 화면 "지도에서 확인" |
| `kopisKey` | kopis.or.kr → Open API 인증키 신청 | 관리자 "KOPIS 에서 가져오기" 버튼, 하루 1회 자동 가져오기 |

키가 비어 있으면 지도 자리에는 안내 문구가 나오고, KOPIS 버튼은 안내 메시지만 띄운다.
DB 는 `sql/add_avatar.sql`, `sql/add_kopis.sql` 을 한 번씩 실행해야 한다.
