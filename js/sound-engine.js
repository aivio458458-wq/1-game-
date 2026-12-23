/**
 * WonderKids AI — Web Audio Synthesizer (js/sound-engine.js)
 * Zero external audio files required. Strictly muted until enabled by the user.
 */

class SoundEngine {
  constructor() {
    this.ctx = null;
    this.soundEnabled = false;
    this.musicEnabled = false;
    this.musicTimer = null;
    this.step = 0;
  }

  ensureContext() {
    if (!this.ctx && typeof window !== 'undefined') {
      const AC = window.AudioContext || window.webkitAudioContext;
      if (AC) this.ctx = new AC();
    }
    if (this.ctx && this.ctx.state === 'suspended') {
      this.ctx.resume().catch(() => {});
    }
  }

  tone(freq, durationMs, gainPeak = 0.14, type = 'sine') {
    if (!this.ctx) return;
    const now = this.ctx.currentTime;
    const osc = this.ctx.createOscillator();
    const gain = this.ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freq, now);
    gain.gain.setValueAtTime(0.001, now);
    gain.gain.exponentialRampToValueAtTime(gainPeak, now + 0.015);
    gain.gain.exponentialRampToValueAtTime(0.001, now + durationMs / 1000);
    osc.connect(gain);
    gain.connect(this.ctx.destination);
    osc.start(now);
    osc.stop(now + durationMs / 1000 + 0.02);
  }

  playTap() {
    if (!this.soundEnabled) return;
    this.ensureContext();
    this.tone(523.25, 70, 0.12, 'triangle');
  }

  playCorrect() {
    if (!this.soundEnabled) return;
    this.ensureContext();
    this.tone(523.25, 90, 0.14);
    setTimeout(() => this.tone(659.25, 90, 0.14), 80);
    setTimeout(() => this.tone(783.99, 140, 0.15), 160);
  }

  playWrong() {
    if (!this.soundEnabled) return;
    this.ensureContext();
    this.tone(293.66, 110, 0.12, 'sawtooth');
    setTimeout(() => this.tone(220, 140, 0.12, 'sawtooth'), 100);
  }

  playVictory() {
    if (!this.soundEnabled) return;
    this.ensureContext();
    [523.25, 659.25, 783.99, 1046.5].forEach((f, idx) => {
      setTimeout(() => this.tone(f, idx === 3 ? 280 : 100, 0.16), idx * 95);
    });
  }

  setMusicEnabled(enabled) {
    this.musicEnabled = Boolean(enabled);
    if (this.musicEnabled) {
      this.ensureContext();
      if (!this.musicTimer) {
        const notes = [392, 440, 523.25, 440, 392, 329.63];
        this.musicTimer = setInterval(() => {
          if (!this.musicEnabled) return;
          this.tone(notes[this.step % notes.length], 220, 0.035, 'sine');
          this.step++;
        }, 480);
      }
    } else if (this.musicTimer) {
      clearInterval(this.musicTimer);
      this.musicTimer = null;
    }
  }
}

export const soundEngine = new SoundEngine();
