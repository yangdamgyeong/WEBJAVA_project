-- =========================================================
--  동물 이모지 프로필 컬럼 추가 (이미 만든 DB에 한 번만 실행)
--  SQL Developer 에서 hr 계정으로 F5(스크립트 실행)
-- =========================================================

-- 이모지는 한 글자가 여러 바이트라서 CHAR 단위로 길이 지정
ALTER TABLE bp_member ADD (avatar VARCHAR2(10 CHAR) DEFAULT '🐰');

-- 기존 회원에게 캐릭터 하나씩 (원하는 이모지로 바꿔도 됨)
UPDATE bp_member SET avatar = '🦉' WHERE id = 'admin';
UPDATE bp_member SET avatar = '🐰' WHERE id = 'user1';
UPDATE bp_member SET avatar = '🦊' WHERE id = 'user2';

COMMIT;

-- 확인 : 이모지가 ? 로 나오면 DB 문자셋 문제 → SELECT * FROM nls_database_parameters WHERE parameter = 'NLS_CHARACTERSET';
SELECT id, nickname, avatar FROM bp_member;
