-- =========================================================
--  동행팟(buddy_pot) 게시판 DDL + 샘플 데이터
--  Oracle 23ai Free / 계정 hr  (ConnectionFactory 와 동일)
--  수업 실습 테이블(t_board 등)과 겹치지 않게 bp_ 접두사 사용
-- =========================================================

-- 재실행용 삭제 (처음 실행 시 오류 나도 무시)
DROP TABLE bp_apply   CASCADE CONSTRAINTS;
DROP TABLE bp_comment CASCADE CONSTRAINTS;
DROP TABLE bp_board   CASCADE CONSTRAINTS;
DROP TABLE bp_event   CASCADE CONSTRAINTS;
DROP TABLE bp_member  CASCADE CONSTRAINTS;
DROP SEQUENCE seq_bp_member_no;
DROP SEQUENCE seq_bp_event_no;
DROP SEQUENCE seq_bp_board_no;
DROP SEQUENCE seq_bp_comment_no;
DROP SEQUENCE seq_bp_apply_no;

-- 회원
CREATE TABLE bp_member (
    no           NUMBER         PRIMARY KEY,
    id           VARCHAR2(30)   NOT NULL UNIQUE,
    password     VARCHAR2(64)   NOT NULL,              -- SHA-256 hex
    nickname     VARCHAR2(30)   NOT NULL UNIQUE,
    email        VARCHAR2(100)  NOT NULL UNIQUE,
    gender       CHAR(1)        NOT NULL CHECK (gender IN ('M','F')),
    intro        VARCHAR2(500),
    fav_artist   VARCHAR2(100),
    manner_score NUMBER(3,1)    DEFAULT 36.5 NOT NULL,
    role         CHAR(1)        DEFAULT 'U' NOT NULL CHECK (role IN ('U','A')),
    status       VARCHAR2(10)   DEFAULT 'ACTIVE' NOT NULL
                 CHECK (status IN ('ACTIVE','SUSPENDED','WITHDRAWN')),
    reg_date     DATE           DEFAULT SYSDATE
);

-- 공연 (관리자가 등록)
CREATE TABLE bp_event (
    no          NUMBER         PRIMARY KEY,
    title       VARCHAR2(200)  NOT NULL,
    event_date  DATE           NOT NULL,
    venue       VARCHAR2(200)  NOT NULL,
    category    VARCHAR2(30)   DEFAULT '콘서트',
    status      VARCHAR2(10)   DEFAULT 'SCHEDULED' NOT NULL
                CHECK (status IN ('SCHEDULED','POSTPONED','CANCELED','ENDED')),
    reg_date    DATE           DEFAULT SYSDATE
);

-- 동행 모집글
CREATE TABLE bp_board (
    no              NUMBER          PRIMARY KEY,
    event_no        NUMBER          NOT NULL REFERENCES bp_event(no),
    writer_no       NUMBER          NOT NULL REFERENCES bp_member(no),
    title           VARCHAR2(200)   NOT NULL,
    transport       VARCHAR2(10)    NOT NULL CHECK (transport IN ('CAR','TAXI','ETC')),
    direction       VARCHAR2(10)    NOT NULL CHECK (direction IN ('GO','BACK','ROUND')),
    depart_place    VARCHAR2(100)   NOT NULL,
    arrive_place    VARCHAR2(100)   NOT NULL,
    depart_time     DATE            NOT NULL,
    capacity        NUMBER(2)       NOT NULL CHECK (capacity BETWEEN 1 AND 10), -- 모집 인원(작성자 제외)
    total_cost      NUMBER(8)       DEFAULT 0,
    cost_per_person NUMBER(8)       DEFAULT 0,
    gender_limit    VARCHAR2(5)     DEFAULT 'ANY' CHECK (gender_limit IN ('ANY','SAME')),
    content         VARCHAR2(2000),
    meet_place      VARCHAR2(200),     -- 수락된 참여자에게만 공개
    chat_link       VARCHAR2(300),     -- 수락된 참여자에게만 공개
    status          VARCHAR2(10)    DEFAULT 'OPEN' NOT NULL
                    CHECK (status IN ('OPEN','CLOSED','DONE','CANCEL')),
    hit             NUMBER          DEFAULT 0,
    reg_date        DATE            DEFAULT SYSDATE
);

-- 댓글 (논리 삭제)
CREATE TABLE bp_comment (
    no         NUMBER          PRIMARY KEY,
    board_no   NUMBER          NOT NULL REFERENCES bp_board(no) ON DELETE CASCADE,
    writer_no  NUMBER          NOT NULL REFERENCES bp_member(no),
    content    VARCHAR2(1000)  NOT NULL,
    deleted    CHAR(1)         DEFAULT 'N' CHECK (deleted IN ('Y','N')),
    reg_date   DATE            DEFAULT SYSDATE
);

-- 동행 신청
CREATE TABLE bp_apply (
    no         NUMBER         PRIMARY KEY,
    board_no   NUMBER         NOT NULL REFERENCES bp_board(no) ON DELETE CASCADE,
    member_no  NUMBER         NOT NULL REFERENCES bp_member(no),
    message    VARCHAR2(300),
    status     VARCHAR2(12)   DEFAULT 'WAIT' NOT NULL
               CHECK (status IN ('WAIT','ACCEPT','REJECT','CANCEL','LATE_CANCEL')),
    reg_date   DATE           DEFAULT SYSDATE
);

CREATE SEQUENCE seq_bp_member_no  START WITH 1 NOCACHE;
CREATE SEQUENCE seq_bp_event_no   START WITH 1 NOCACHE;
CREATE SEQUENCE seq_bp_board_no   START WITH 1 NOCACHE;
CREATE SEQUENCE seq_bp_comment_no START WITH 1 NOCACHE;
CREATE SEQUENCE seq_bp_apply_no   START WITH 1 NOCACHE;

-- ---------------------------------------------------------
-- 샘플 데이터
--   관리자 admin / admin1234,  일반 user1, user2 / user1234
-- ---------------------------------------------------------
INSERT INTO bp_member(no, id, password, nickname, email, gender, role, intro, fav_artist)
VALUES (seq_bp_member_no.nextval, 'admin',
        'admin',
        '운영자', 'admin@buddypot.com', 'M', 'A', '동행팟 운영자입니다.', NULL);
INSERT INTO bp_member(no, id, password, nickname, email, gender, intro, fav_artist)
VALUES (seq_bp_member_no.nextval, 'user1',
        'user1',
        '막차구조대', 'user1@buddypot.com', 'F', '콘서트 끝나고 같이 택시 타요!', '혁오');
INSERT INTO bp_member(no, id, password, nickname, email, gender, intro, fav_artist)
VALUES (seq_bp_member_no.nextval, 'user2',
        'user2',
        '수원러', 'user2@buddypot.com', 'F', '수원에서 출발해요', '아이브');

INSERT INTO bp_event(no, title, event_date, venue, category)
VALUES (seq_bp_event_no.nextval, '2026 혁오 콘서트 - 체조',
        TO_DATE('2026-12-20 18:00','YYYY-MM-DD HH24:MI'), '고척스카이돔', '콘서트');
INSERT INTO bp_event(no, title, event_date, venue, category)
VALUES (seq_bp_event_no.nextval, '아이브 5주년 팬미팅',
        TO_DATE('2026-12-27 17:00','YYYY-MM-DD HH24:MI'), '인천 인스파이어 아레나', '팬미팅');
INSERT INTO bp_event(no, title, event_date, venue, category)
VALUES (seq_bp_event_no.nextval, '연말 페스티벌 2026',
        TO_DATE('2026-12-31 20:00','YYYY-MM-DD HH24:MI'), 'KSPO DOME', '페스티벌');

INSERT INTO bp_board(no, event_no, writer_no, title, transport, direction, depart_place, arrive_place,
                     depart_time, capacity, total_cost, cost_per_person, gender_limit, content, meet_place, chat_link)
VALUES (seq_bp_board_no.nextval, 1, 2, '공연 끝나고 강남역까지 택시 같이 타요', 'TAXI', 'BACK',
        '고척스카이돔 3번 게이트', '강남역', TO_DATE('2026-12-20 21:30','YYYY-MM-DD HH24:MI'),
        3, 32000, 8000, 'SAME', '앵콜 끝나고 바로 나갈 분만 신청해 주세요.', '3번 게이트 편의점 앞',
        'https://open.kakao.com/o/sample1');
INSERT INTO bp_board(no, event_no, writer_no, title, transport, direction, depart_place, arrive_place,
                     depart_time, capacity, total_cost, cost_per_person, gender_limit, content, meet_place, chat_link)
VALUES (seq_bp_board_no.nextval, 2, 3, '수원역 출발 자차 왕복 2자리', 'CAR', 'ROUND',
        '수원역', '인스파이어 아레나', TO_DATE('2026-12-27 13:00','YYYY-MM-DD HH24:MI'),
        2, 45000, 15000, 'ANY', '유류비·통행료 실비만 나눠요. 짐은 작은 가방만!', '수원역 4번 출구',
        'https://open.kakao.com/o/sample2');

COMMIT;
