// タイマー画面の処理（doc/features/timer/spec.md）。
// 状態: idle（待機中）→ running（動作中）⇔ paused（一時停止中）→ finished（終了）。リセットで idle に戻る。
(() => {
  'use strict';

  const TICK_MS = 200;
  const ALARM_INTERVAL_MS = 1000;
  const ALARM_MAX_MS = 60 * 1000;

  const root = document.getElementById('timer');
  const display = document.getElementById('timer-display');
  const message = document.getElementById('timer-message');
  const minutesInput = document.getElementById('timer-minutes');
  const secondsInput = document.getElementById('timer-seconds');
  const soundCheckbox = document.getElementById('timer-sound');
  const presetButtons = root.querySelectorAll('[data-minutes]');
  const buttons = {
    start: document.getElementById('timer-start'),
    pause: document.getElementById('timer-pause'),
    resume: document.getElementById('timer-resume'),
    reset: document.getElementById('timer-reset'),
  };
  const baseTitle = document.title;

  let state = 'idle';
  let lastStartedSeconds = 0;
  // 残り時間は「終わる時刻 − 今の時刻」で計算する。裏のタブで処理が間引かれてもずれないようにするため
  let endTime = 0;
  let pausedRemainingMs = 0;
  let tickTimerId = null;
  let alarm = null;
  let audioContext = null;

  // --- 操作 ---------------------------------------------------------------

  function start() {
    const seconds = readInputSeconds();
    if (seconds === null) {
      return;
    }
    // 音はユーザーの操作の中で準備しないと、ブラウザが鳴らすのを止めるため、ここで作る
    prepareAudio();
    lastStartedSeconds = seconds;
    runFor(seconds * 1000);
  }

  function pause() {
    pausedRemainingMs = remainingMs();
    stopTicking();
    changeState('paused');
  }

  function resume() {
    runFor(pausedRemainingMs);
  }

  function reset() {
    stopTicking();
    stopAlarm();
    setInputSeconds(lastStartedSeconds);
    changeState('idle');
    // タブの「●」を消すため、タブの処理（timer-tabs.js）に知らせる
    root.dispatchEvent(new CustomEvent('timer:reset'));
  }

  function choosePreset(minutes) {
    setInputSeconds(minutes * 60);
  }

  // --- 時間を数える ---------------------------------------------------------

  function runFor(durationMs) {
    endTime = Date.now() + durationMs;
    changeState('running');
    tick();
    tickTimerId = setInterval(tick, TICK_MS);
  }

  function tick() {
    const remaining = remainingMs();
    if (remaining <= 0) {
      finish();
      return;
    }
    showRemaining(remaining);
  }

  function remainingMs() {
    return Math.max(0, endTime - Date.now());
  }

  function stopTicking() {
    clearInterval(tickTimerId);
    tickTimerId = null;
  }

  function finish() {
    stopTicking();
    changeState('finished');
    if (soundCheckbox.checked) {
      startAlarm();
    }
    // 隠れていてもわかるようにタブに「●」を付けるため、タブの処理（timer-tabs.js）に知らせる
    root.dispatchEvent(new CustomEvent('timer:finished'));
  }

  // --- 入力欄 ---------------------------------------------------------------

  /** 入力欄の合計秒数。誤りがあればメッセージを出して null を返す。 */
  function readInputSeconds() {
    const minutes = parseInRange(minutesInput);
    const seconds = parseInRange(secondsInput);
    if (minutes === null || seconds === null) {
      showMessage(root.dataset.msgOutOfRange);
      return null;
    }
    const total = minutes * 60 + seconds;
    if (total === 0) {
      showMessage(root.dataset.msgEmpty);
      return null;
    }
    return total;
  }

  function readInputSecondsOrZero() {
    return (parseInRange(minutesInput) ?? 0) * 60 + (parseInRange(secondsInput) ?? 0);
  }

  /** 入力欄の min〜max の整数なら、その値。そうでなければ null。 */
  function parseInRange(input) {
    if (!/^\d+$/.test(input.value)) {
      return null;
    }
    const value = Number(input.value);
    return value >= Number(input.min) && value <= Number(input.max) ? value : null;
  }

  function setInputSeconds(totalSeconds) {
    minutesInput.value = Math.floor(totalSeconds / 60);
    secondsInput.value = totalSeconds % 60;
    showInputTime();
  }

  /** 入力を直したら、前の入力の誤りのメッセージは消す。 */
  function showInputTime() {
    showMessage('');
    display.textContent = formatTime(readInputSecondsOrZero());
  }

  // --- 表示 ---------------------------------------------------------------

  function changeState(newState) {
    state = newState;
    buttons.start.hidden = state !== 'idle';
    buttons.pause.hidden = state !== 'running';
    buttons.resume.hidden = state !== 'paused';
    buttons.reset.hidden = state === 'idle';

    const editable = state === 'idle';
    minutesInput.disabled = !editable;
    secondsInput.disabled = !editable;
    presetButtons.forEach((button) => (button.disabled = !editable));

    display.classList.toggle('timer-finished', state === 'finished');
    if (state === 'finished') {
      display.textContent = formatTime(0);
      showMessage(root.dataset.msgFinished);
      document.title = `${root.dataset.msgFinished} - ${baseTitle}`;
    } else {
      showMessage('');
      if (state === 'idle') {
        document.title = baseTitle;
      }
    }
  }

  function showRemaining(remaining) {
    // 秒は切り上げる。スタート直後に設定した時間がそのまま見え、00:00 の瞬間が終了になるようにするため
    const text = formatTime(Math.ceil(remaining / 1000));
    display.textContent = text;
    document.title = `${text} - ${baseTitle}`;
  }

  function showMessage(text) {
    message.textContent = text;
  }

  /** 秒数を MM:SS（分も 2 桁）にする。 */
  function formatTime(totalSeconds) {
    const minutes = String(Math.floor(totalSeconds / 60)).padStart(2, '0');
    const seconds = String(totalSeconds % 60).padStart(2, '0');
    return `${minutes}:${seconds}`;
  }

  // --- 音 -----------------------------------------------------------------

  function prepareAudio() {
    if (audioContext === null && window.AudioContext) {
      audioContext = new AudioContext();
    }
    audioContext?.resume();
  }

  function startAlarm() {
    beep();
    const intervalId = setInterval(beep, ALARM_INTERVAL_MS);
    const timeoutId = setTimeout(stopAlarm, ALARM_MAX_MS);
    alarm = { intervalId, timeoutId };
  }

  function stopAlarm() {
    if (alarm === null) {
      return;
    }
    clearInterval(alarm.intervalId);
    clearTimeout(alarm.timeoutId);
    alarm = null;
  }

  /** 短い電子音を 2 回（ピピッ）鳴らす。 */
  function beep() {
    if (audioContext === null) {
      return;
    }
    const now = audioContext.currentTime;
    playTone(now, 0.1);
    playTone(now + 0.15, 0.1);
  }

  function playTone(startAt, durationSeconds) {
    const oscillator = audioContext.createOscillator();
    const gain = audioContext.createGain();
    oscillator.type = 'square';
    oscillator.frequency.value = 880;
    gain.gain.value = 0.1;
    oscillator.connect(gain).connect(audioContext.destination);
    oscillator.start(startAt);
    oscillator.stop(startAt + durationSeconds);
  }

  // --- 画面の部品と操作を結びつける -------------------------------------------

  buttons.start.addEventListener('click', start);
  buttons.pause.addEventListener('click', pause);
  buttons.resume.addEventListener('click', resume);
  buttons.reset.addEventListener('click', reset);
  presetButtons.forEach((button) =>
    button.addEventListener('click', () => choosePreset(Number(button.dataset.minutes))),
  );
  minutesInput.addEventListener('input', showInputTime);
  secondsInput.addEventListener('input', showInputTime);
  soundCheckbox.addEventListener('change', () => {
    if (!soundCheckbox.checked) {
      stopAlarm();
    }
  });
})();
