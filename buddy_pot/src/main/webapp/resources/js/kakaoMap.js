/*
 * 카카오 지도 : 출발지 → 도착지를 마커 2개와 선으로 표시
 *   - 장소 이름(예: "강남역", "KSPO DOME")을 키워드 검색해서 좌표를 찾는다
 *   - "고척스카이돔 3번 게이트" 처럼 못 찾으면 뒤 단어를 하나씩 빼고 다시 검색
 *   - 사용 : BuddyMap.drawRoute('mapDivId', '출발지', '도착지', 'resultTextId')
 */
var BuddyMap = (function () {

	var maps = {}; // 화면에 이미 만든 지도 재사용

	function search(places, keyword, callback) {
		var words = (keyword || '').trim().split(/\s+/);
		(function tryNext(n) {
			if (n === 0 || !words[0]) { callback(null); return; }
			var q = words.slice(0, n).join(' ');
			places.keywordSearch(q, function (data, status) {
				if (status === kakao.maps.services.Status.OK) {
					callback({ name: data[0].place_name, address: data[0].road_address_name || data[0].address_name,
						latlng: new kakao.maps.LatLng(data[0].y, data[0].x) });
				} else {
					tryNext(n - 1);
				}
			});
		})(words.length);
	}

	function marker(map, latlng, label, color) {
		new kakao.maps.Marker({ map: map, position: latlng });
		new kakao.maps.CustomOverlay({
			map: map, position: latlng, yAnchor: 2.3,
			content: '<div class="map-label" style="background:' + color + '">' + label + '</div>'
		});
	}

	function drawRoute(mapId, depart, arrive, resultId) {
		var el = document.getElementById(mapId);
		var resultEl = resultId ? document.getElementById(resultId) : null;
		function fail(msg) {
			if (resultEl) resultEl.textContent = '⚠ ' + msg;
			console.warn('[BuddyMap] ' + msg);
		}
		if (!el) return;
		if (typeof kakao === 'undefined' || !kakao.maps) {
			fail('카카오 지도 SDK를 불러오지 못했어요. (JavaScript 키 / 도메인 등록 확인)');
			return;
		}
		if (resultEl) resultEl.textContent = '지도를 불러오는 중…';

		// 5초 안에 지도가 안 뜨면 원인 안내 (카카오맵 사용 설정 OFF, 도메인 미등록 등)
		var loaded = false;
		setTimeout(function () {
			if (!loaded) fail('지도를 불러오지 못했어요. 카카오디벨로퍼스에서 [카카오맵] 사용 설정 ON, JavaScript SDK 도메인(http://localhost:8080)을 확인해 주세요.');
		}, 5000);

		kakao.maps.load(function () {
			loaded = true;
			el.innerHTML = '';
			var map = new kakao.maps.Map(el, { center: new kakao.maps.LatLng(37.5665, 126.978), level: 7 });
			maps[mapId] = map;
			var places = new kakao.maps.services.Places();
			var result = resultId ? document.getElementById(resultId) : null;

			search(places, depart, function (from) {
				search(places, arrive, function (to) {
					var bounds = new kakao.maps.LatLngBounds();
					var msg = [];
					if (from) { marker(map, from.latlng, '출발', '#14897e'); bounds.extend(from.latlng); msg.push('출발: ' + from.name); }
					else { msg.push('출발지를 지도에서 찾지 못했어요'); }
					if (to) { marker(map, to.latlng, '도착', '#4a5c9e'); bounds.extend(to.latlng); msg.push('도착: ' + to.name); }
					else { msg.push('도착지를 지도에서 찾지 못했어요'); }

					if (from && to) {
						new kakao.maps.Polyline({ map: map, path: [from.latlng, to.latlng],
							strokeWeight: 4, strokeColor: '#26305a', strokeOpacity: 0.8, strokeStyle: 'shortdash' });
					}
					if (from || to) map.setBounds(bounds, 60, 60, 60, 60);
					if (result) result.textContent = msg.join('  ·  ');
				});
			});
		});
	}

	return { drawRoute: drawRoute };
})();
