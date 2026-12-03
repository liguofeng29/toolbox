// タイマー画面のタブ（doc/features/timer/spec.md 4 章「タブ（v2）」）。
// 切り替えても、隠した方のタイマー・ストップウォッチは止めない（中身を隠すだけ）。
(() => {
  'use strict';

  const tabs = Array.from(document.querySelectorAll('.timer-tabs [role="tab"]'));
  const timerPanel = document.getElementById('timer');
  const timerTab = document.getElementById('tab-timer');
  const timerAlert = document.getElementById('tab-timer-alert');

  function select(selectedTab) {
    tabs.forEach((tab) => {
      const selected = tab === selectedTab;
      tab.setAttribute('aria-selected', String(selected));
      // キーボードの Tab キーで止まるのは、選んでいるタブだけにする（WAI-ARIA のタブの形）
      tab.tabIndex = selected ? 0 : -1;
      document.getElementById(tab.getAttribute('aria-controls')).hidden = !selected;
    });
    if (selectedTab === timerTab) {
      hideTimerAlert();
    }
  }

  /** 左右の矢印キーで、となりのタブに移る（WAI-ARIA のタブの形）。 */
  function moveByArrowKey(event) {
    const step = { ArrowRight: 1, ArrowLeft: -1 }[event.key];
    if (step === undefined) {
      return;
    }
    const current = tabs.indexOf(event.currentTarget);
    const next = tabs[(current + step + tabs.length) % tabs.length];
    select(next);
    next.focus();
  }

  /** 隠れているタイマーが 0 になったら、［タイマー］タブに「●」を付ける。 */
  function showTimerAlert() {
    if (timerPanel.hidden) {
      timerAlert.hidden = false;
    }
  }

  function hideTimerAlert() {
    timerAlert.hidden = true;
  }

  tabs.forEach((tab) => {
    tab.addEventListener('click', () => select(tab));
    tab.addEventListener('keydown', moveByArrowKey);
  });
  timerPanel.addEventListener('timer:finished', showTimerAlert);
  timerPanel.addEventListener('timer:reset', hideTimerAlert);
})();
