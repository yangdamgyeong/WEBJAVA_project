/*
 * 가로로 넘기는 판 (메인 : 다가오는 공연 / POT 모집)
 *   <div class="board carousel">
 *     <button class="nav prev">←</button> <div class="track">카드들</div> <button class="nav next">→</button>
 *   </div>
 *   → 를 누르면 보이는 너비의 80% 만큼 부드럽게 옆으로 넘어간다.
 */
document.addEventListener('DOMContentLoaded', function () {
	document.querySelectorAll('.carousel').forEach(function (box) {
		const track = box.querySelector('.track');
		const prev = box.querySelector('.nav.prev');
		const next = box.querySelector('.nav.next');
		if (!track) return;

		function step() {
			return Math.max(track.clientWidth * 0.8, 240);
		}

		// 처음/끝에서는 버튼을 흐리게
		function update() {
			const max = track.scrollWidth - track.clientWidth - 2;
			if (prev) prev.classList.toggle('off', track.scrollLeft <= 2);
			if (next) next.classList.toggle('off', track.scrollLeft >= max);
		}

		if (prev) prev.addEventListener('click', function () { track.scrollBy({ left: -step(), behavior: 'smooth' }); });
		if (next) next.addEventListener('click', function () { track.scrollBy({ left: step(), behavior: 'smooth' }); });
		track.addEventListener('scroll', update);
		window.addEventListener('resize', update);
		update();
	});
});
