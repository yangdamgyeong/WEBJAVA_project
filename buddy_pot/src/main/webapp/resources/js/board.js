/*
 * 동행 글 작성·수정 화면 스크립트
 *  - USER-FUNC-18 비용 분담 계산 (총비용 ÷ (모집 인원 + 작성자), 100원 단위 올림)
 *  - 자차 선택 시 실비 분담 안내 + 동의 체크 표시
 *  - 제출 전 입력값 검증
 */
document.addEventListener('DOMContentLoaded', function () {
	const form = document.querySelector('#boardForm');
	if (!form) return;

	const totalCost = form.querySelector('[name=totalCost]');
	const capacity = form.querySelector('[name=capacity]');
	const costResult = document.querySelector('#costResult');
	const carNotice = document.querySelector('#carNotice');
	const carAgree = form.querySelector('[name=carAgree]');
	const transports = form.querySelectorAll('[name=transport]');

	function calcCost() {
		const total = Number(totalCost.value);
		const cap = Number(capacity.value);
		if (!totalCost.value || isNaN(total) || total < 0 || !cap || cap < 1) {
			costResult.textContent = '총비용과 모집 인원을 입력하면 1인당 금액이 계산됩니다.';
			return;
		}
		const people = cap + 1; // 작성자 포함
		const per = Math.ceil(total / people / 100) * 100;
		costResult.textContent = '1인당 약 ' + per.toLocaleString() + '원 (총 ' + people + '명 기준)';
	}

	function toggleCar() {
		const checked = form.querySelector('[name=transport]:checked');
		const isCar = checked && checked.value === 'CAR';
		carNotice.style.display = isCar ? 'block' : 'none';
	}

	totalCost.addEventListener('input', calcCost);
	capacity.addEventListener('input', calcCost);
	transports.forEach(r => r.addEventListener('change', toggleCar));
	calcCost();
	toggleCar();

	form.addEventListener('submit', function (e) {
		const msg = validate();
		if (msg) {
			e.preventDefault();
			alert(msg);
		}
	});

	function validate() {
		const v = name => (form.querySelector('[name=' + name + ']').value || '').trim();
		if (!v('eventNo')) return '공연을 선택해 주세요.';
		if (!v('title')) return '제목을 입력해 주세요.';
		if (!form.querySelector('[name=transport]:checked')) return '이동수단을 선택해 주세요.';
		if (!form.querySelector('[name=direction]:checked')) return '방향을 선택해 주세요.';
		if (!v('departPlace') || !v('arrivePlace')) return '출발지와 도착지를 입력해 주세요.';
		if (!v('departTime')) return '출발 일시를 입력해 주세요.';
		if (new Date(v('departTime')) < new Date()) return '출발 일시는 현재 이후여야 합니다.';
		const cap = Number(v('capacity'));
		if (!cap || cap < 1 || cap > 10) return '모집 인원은 1~10명입니다.';
		if (v('totalCost') && (isNaN(Number(v('totalCost'))) || Number(v('totalCost')) < 0)) {
			return '예상 비용은 0 이상의 숫자로 입력해 주세요.';
		}
		const checked = form.querySelector('[name=transport]:checked');
		if (checked.value === 'CAR' && !carAgree.checked) {
			return '자차 동행은 실비 분담 안내에 동의해야 합니다.';
		}
		return null;
	}
});

/* 삭제·상태 변경 같은 POST 폼 확인창 */
function confirmSubmit(form, msg) {
	return confirm(msg);
}
