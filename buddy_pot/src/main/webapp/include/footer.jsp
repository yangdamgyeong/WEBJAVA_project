<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%-- 하단 : 타자 효과 인사말 + 시계 --%>
<footer class="site-footer">
	<span><span id="typewriter"></span> &nbsp;✷</span>
	<span class="notice">선입금 요구·수익 목적 운행 금지 · 연락처는 수락 후 오픈채팅으로</span>
	<span id="clock"></span>
</footer>
<script>
	(function () {
		// 타자 효과
		const text = 'Welcome to BUDDYPOT';
		const el = document.getElementById('typewriter');
		let i = 0;
		(function type() {
			if (i < text.length) {
				el.textContent += text[i++];
				setTimeout(type, 140);
			}
		})();

		// 시계 (한국 시간)
		const clock = document.getElementById('clock');
		function tick() {
			clock.textContent = new Date().toLocaleTimeString('ko-KR',
					{ timeZone: 'Asia/Seoul', hour: '2-digit', minute: '2-digit' });
		}
		tick();
		setInterval(tick, 1000);
	})();
</script>
