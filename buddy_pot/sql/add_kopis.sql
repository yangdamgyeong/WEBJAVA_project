-- =========================================================
--  KOPIS 공연 자동 가져오기용 컬럼 추가 (이미 만든 DB에 한 번만 실행)
--  SQL Developer 에서 hr 계정으로 F5(스크립트 실행)
-- =========================================================
ALTER TABLE bp_event ADD (kopis_id VARCHAR2(20), poster VARCHAR2(500));

-- 같은 KOPIS 공연이 두 번 들어가지 않게 (NULL 은 여러 개 허용)
CREATE UNIQUE INDEX ux_bp_event_kopis ON bp_event(kopis_id);

COMMIT;
