// ストップウォッチの処理（doc/features/timer/spec.md 4 章「ストップウォッチ（v2）」・5 章）。
// 状態: idle（待機中）→ running（計測中）⇔ stopped（停止中）。リセットで idle に戻る。
(() => {
  'use strict';

  const MAX_ELAPSED_MS = (99 * 3600 + 59 * 60 + 59) * 1000 + 990; // 99:59:59.99
  const MAX_LAPS = 99;
  // 1/100 秒の桁がなめらかに動いて見える間隔
  const TICK_MS = 30;

  const display = document.getElementById('stopwatch-display');
  const lapTable = document.getElementById('stopwatch-laps');
  const lapRows = document.getElementById('stopwatch-lap-rows');
  const buttons = {
    start: document.getElementById('stopwatch-start'),
    stop: document.getElementById('stopwatch-stop'),
    resume: document.getElementById('stopwatch-resume'),
    lap: document.getElementById('stopwatch-lap'),
    reset: document.getElementById('stopwatch-reset'),
  };

  let state = 'idle';
  // 経過時間は「止めるまでにたまった時間 ＋（今の時刻 − スタート・再開した時刻）」で計算する。
  // 裏のタブで処理が間引かれてもずれないようにするため
  let accumulatedMs = 0;
  let runningSince = 0;
  let lastLapElapsedMs = 0;
  let lapCount = 0;
  let tickTimerId = null;

  // --- 操作 ---------------------------------------------------------------

  function start() {
    run();
  }

  function stop() {
    accumulatedMs = elapsedMs();
    stopTicking();
    showElapsed(accumulatedMs);
    changeState('stopped');
  }

  function resume() {
    run();
  }

  function lap() {
    const elapsed = elapsedMs();
    lapCount += 1;
    addLapRow(lapCount, elapsed - lastLapElapsedMs, elapsed);
    lastLapElapsedMs = elapsed;
    updateLapButton();
  }

  function reset() {
    accumulatedMs = 0;
    lastLapElapsedMs = 0;
    lapCount = 0;
    lapRows.replaceChildren();
    lapTable.hidden = true;
    showElapsed(0);
    changeState('idle');
  }

  // --- 時間を数える ---------------------------------------------------------

  function run() {
    runningSince = Date.now();
    changeState('running');
    tick();
    tickTimerId = setInterval(tick, TICK_MS);
  }

  function tick() {
    const elapsed = elapsedMs();
    if (elapsed >= MAX_ELAPSED_MS) {
      stopAtLimit();
      return;
    }
    showElapsed(elapsed);
  }

  function elapsedMs() {
    if (state !== 'running') {
      return accumulatedMs;
    }
    return accumulatedMs + (Date.now() - runningSince);
  }

  /** 上限（99:59:59.99）を超えたら、上限の時間で止める。 */
  function stopAtLimit() {
    accumulatedMs = MAX_ELAPSED_MS;
    stopTicking();
    showElapsed(accumulatedMs);
    changeState('stopped');
  }

  function stopTicking() {
    clearInterval(tickTimerId);
    tickTimerId = null;
  }

  // --- 表示 ---------------------------------------------------------------

  function changeState(newState) {
    state = newState;
    buttons.start.hidden = state !== 'idle';
    buttons.stop.hidden = state !== 'running';
    buttons.lap.hidden = state !== 'running';
    buttons.resume.hidden = state !== 'stopped';
    buttons.reset.hidden = state !== 'stopped';
    updateLapButton();
  }

  function updateLapButton() {
    buttons.lap.disabled = lapCount >= MAX_LAPS;
  }

  function showElapsed(elapsed) {
    display.textContent = formatElapsed(elapsed);
  }

  /** 新しいラップを一覧の一番上に足す。 */
  function addLapRow(number, lapMs, totalMs) {
    const row = document.createElement('tr');
    [String(number), formatElapsed(lapMs), formatElapsed(totalMs)].forEach((text) => {
      const cell = document.createElement('td');
      cell.textContent = text;
      row.append(cell);
    });
    lapRows.prepend(row);
    lapTable.hidden = false;
  }

  /** ミリ秒を、1 時間未満は MM:SS.CC、1 時間以上は H:MM:SS.CC にする（1/100 秒未満は切り捨て）。 */
  function formatElapsed(ms) {
    const totalCentiseconds = Math.floor(ms / 10);
    const centiseconds = totalCentiseconds % 100;
    const totalSeconds = Math.floor(totalCentiseconds / 100);
    const seconds = totalSeconds % 60;
    const minutes = Math.floor(totalSeconds / 60) % 60;
    const hours = Math.floor(totalSeconds / 3600);

    const minutesAndSeconds = `${pad2(minutes)}:${pad2(seconds)}.${pad2(centiseconds)}`;
    return hours === 0 ? minutesAndSeconds : `${hours}:${minutesAndSeconds}`;
  }

  function pad2(value) {
    return String(value).padStart(2, '0');
  }

  // --- 画面の部品と操作を結びつける -------------------------------------------

  buttons.start.addEventListener('click', start);
  buttons.stop.addEventListener('click', stop);
  buttons.resume.addEventListener('click', resume);
  buttons.lap.addEventListener('click', lap);
  buttons.reset.addEventListener('click', reset);
})();
