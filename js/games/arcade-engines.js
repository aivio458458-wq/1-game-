/**
 * WonderKids AI — Interactive Game Mode Renderers (js/games/arcade-engines.js)
 * Renders playable UI for Memory Match, Maze Adventure, Smart Sorter,
 * Spot the Odd One, Word Builder, Missing Letters, Story Reader,
 * Magic Drawing, Coloring World, Shape Designer, Pattern Maker, and Emoji Art.
 */

import {
  generateMaze,
  generateMemoryDeck,
  generatePatterns,
  generateQuiz,
  generateSortRound,
  generateSpotRounds,
  generateStory,
  generateWordPuzzles,
} from '../question-generator.js';
import { soundEngine } from '../sound-engine.js';

function el(tag, attrs = {}, children = []) {
  const node = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs)) {
    if (k === 'class') node.className = v;
    else if (k === 'style') node.style.cssText = v;
    else if (k.startsWith('on') && typeof v === 'function') node.addEventListener(k.slice(2).toLowerCase(), v);
    else if (v !== false && v !== null && v !== undefined) node.setAttribute(k, v === true ? '' : String(v));
  }
  for (const ch of (Array.isArray(children) ? children : [children])) {
    if (ch === null || ch === undefined || ch === false) continue;
    node.append(typeof ch === 'string' || typeof ch === 'number' ? document.createTextNode(String(ch)) : ch);
  }
  return node;
}

const BRUSH_COLORS = ['#2563EB', '#FF5C7C', '#FBBF24', '#10B981', '#8B5CF6', '#F97316', '#06B6D4', '#1E293B'];

export function mountGame(container, game, spec, hooks) {
  const { onProgress, onFinish, onHintRegister } = hooks;
  const cleanup = [];
  container.innerHTML = '';

  switch (game.engine) {
    case 'quiz':
    case 'math_race':
      mountQuiz(container, spec, game.engine === 'math_race', onProgress, onFinish, onHintRegister, cleanup);
      break;
    case 'word_builder':
    case 'missing_letter':
      mountWord(container, spec, game.engine === 'missing_letter', onProgress, onFinish, onHintRegister);
      break;
    case 'story':
      mountStory(container, spec, onProgress, onFinish);
      break;
    case 'memory':
      mountMemory(container, spec, onProgress, onFinish);
      break;
    case 'maze':
      mountMaze(container, spec, onProgress, onFinish, cleanup);
      break;
    case 'sorter':
      mountSorter(container, spec, onProgress, onFinish);
      break;
    case 'spot':
      mountSpot(container, spec, onProgress, onFinish);
      break;
    case 'pattern':
      mountPattern(container, spec, onProgress, onFinish);
      break;
    case 'drawing':
      mountDrawing(container, onFinish);
      break;
    case 'coloring':
      mountColoring(container, onFinish);
      break;
    case 'shape':
      mountShapeDesigner(container, onFinish);
      break;
    case 'emoji_art':
      mountEmojiArt(container, onFinish);
      break;
    default:
      mountQuiz(container, spec, false, onProgress, onFinish, onHintRegister, cleanup);
  }

  return () => cleanup.forEach((fn) => fn());
}

function mountQuiz(container, spec, isRace, onProgress, onFinish, onHintRegister, cleanup) {
  const questions = generateQuiz(spec);
  let idx = 0;
  let score = 0;
  let mistakes = 0;
  let showHint = false;
  let locked = false;
  let timeLeft = spec.speedBonusSeconds;

  onHintRegister(() => { showHint = true; render(); });

  let timerId = null;
  if (isRace) {
    timerId = setInterval(() => {
      if (timeLeft > 0) {
        timeLeft--;
        const tNode = container.querySelector('#race-time');
        if (tNode) tNode.textContent = `⏱️ ${timeLeft}s bonus`;
      }
    }, 1000);
    cleanup.push(() => clearInterval(timerId));
  }

  const optClasses = ['', 'btn-grape', 'btn-tangerine', 'btn-aqua'];

  function render() {
    const q = questions[idx];
    if (!q) return;
    container.innerHTML = '';

    if (isRace) {
      container.append(el('div', { class: 'card', style: 'background:#fef3c7;border-color:#fbbf24;' }, [
        el('div', { class: 'row-between' }, [
          el('strong', {}, '🚀 Rocket Race'),
          el('span', { id: 'race-time', style: 'color:#d63256;font-weight:800;' }, `⏱️ ${timeLeft}s bonus`),
        ]),
        el('div', { class: 'progress-track', style: 'margin-top:6px;' }, [
          el('div', { class: 'progress-fill', style: `width:${(idx / questions.length) * 100}%;background:#10b981;` }),
        ]),
      ]));
    }

    const visual = q.countTotal
      ? el('div', { class: 'count-grid' }, Array.from({ length: q.countTotal }, () => el('span', {}, q.emoji)))
      : el('div', { class: 'visual-badge' }, q.emoji);

    const card = el('div', { class: 'card', style: 'text-align:center;' }, [
      el('div', { class: 'subtitle', style: 'color:#2563eb;margin-bottom:8px;' }, `Question ${idx + 1} of ${questions.length}`),
      visual,
      el('h2', { style: 'font-size:21px;white-space:pre-line;' }, q.prompt),
      showHint ? el('div', { class: 'hint-box' }, `💡 Hint: ${q.hint}`) : null,
    ]);
    container.append(card);

    const status = el('div', { id: 'quiz-msg', style: 'text-align:center;font-weight:800;font-size:13px;color:#526580;' }, 'Tap the best answer!');
    const grid = el('div', { class: 'grid-2' });

    q.options.forEach((opt, i) => {
      const btn = el('button', {
        type: 'button',
        class: `btn-3d ${optClasses[i % optClasses.length]}`,
        onClick: () => {
          if (locked) return;
          if (opt === q.answer) {
            locked = true;
            soundEngine.playCorrect();
            btn.className = 'btn-3d btn-emerald';
            score += spec.targetScorePerItem;
            status.textContent = `Awesome! +${spec.targetScorePerItem} pts ⭐`;
            status.style.color = '#047857';
            onProgress(idx + 1, questions.length, score);
            setTimeout(() => {
              idx++;
              showHint = false;
              locked = false;
              if (idx >= questions.length) {
                if (timerId) clearInterval(timerId);
                onFinish(questions.length, questions.length, mistakes, score + (isRace ? timeLeft * 10 : 0));
              } else {
                render();
              }
            }, 600);
          } else {
            soundEngine.playWrong();
            mistakes++;
            btn.className = 'btn-3d btn-coral';
            status.textContent = 'Almost! Try another option or tap Hint 💡';
            status.style.color = '#d63256';
          }
        },
      }, opt);
      grid.append(btn);
    });

    container.append(grid, status);
  }
  render();
}

function mountWord(container, spec, isMissing, onProgress, onFinish, onHintRegister) {
  const puzzles = generateWordPuzzles(spec);
  let idx = 0, score = 0, mistakes = 0, picked = [], showHint = false;
  onHintRegister(() => { showHint = true; render(); });

  function render() {
    const p = puzzles[idx];
    if (!p) return;
    container.innerHTML = '';

    const slots = el('div', { class: 'word-slots' });
    if (isMissing) {
      p.word.split('').forEach((ch, pos) => {
        const blank = pos === p.missingIndex;
        slots.append(el('div', { class: `word-slot ${blank ? 'blank' : 'filled'}` }, blank ? '?' : ch));
      });
    } else {
      for (let pos = 0; pos < p.word.length; pos++) {
        const letter = picked[pos] !== undefined ? p.scrambled[picked[pos]] : '';
        slots.append(el('div', { class: `word-slot ${letter ? 'filled' : ''}` }, letter));
      }
    }

    container.append(el('div', { class: 'card', style: 'text-align:center;' }, [
      el('div', { class: 'subtitle', style: 'color:#ff5c7c;margin-bottom:6px;' }, `Word ${idx + 1} of ${puzzles.length}`),
      el('div', { class: 'visual-badge' }, p.emoji),
      el('h3', { style: 'font-size:18px;' }, p.clue),
      slots,
      showHint ? el('div', { class: 'hint-box' }, isMissing ? `💡 Try the letter '${p.missingChar}'!` : `💡 Starts with '${p.word[0]}' and ends with '${p.word[p.word.length - 1]}'.`) : null,
    ]));

    const msg = el('div', { style: 'text-align:center;font-weight:800;font-size:13px;color:#526580;' });

    if (isMissing) {
      const choicesRow = el('div', { class: 'row' });
      p.missingChoices.forEach((ch) => {
        choicesRow.append(el('button', {
          type: 'button',
          class: 'btn-3d',
          onClick: () => {
            if (ch === p.missingChar) {
              soundEngine.playCorrect();
              score += spec.targetScorePerItem;
              onProgress(idx + 1, puzzles.length, score);
              idx++; showHint = false;
              if (idx >= puzzles.length) onFinish(puzzles.length, puzzles.length, mistakes, score);
              else render();
            } else {
              soundEngine.playWrong();
              mistakes++;
              msg.textContent = 'Try another letter!';
              msg.style.color = '#d63256';
            }
          },
        }, ch));
      });
      container.append(choicesRow, msg);
    } else {
      const tiles = el('div', { style: 'display:flex;flex-wrap:wrap;justify-content:center;gap:8px;' });
      p.scrambled.forEach((ch, tIdx) => {
        const used = picked.includes(tIdx);
        tiles.append(el('button', {
          type: 'button',
          class: 'letter-tile',
          disabled: used,
          onClick: () => {
            soundEngine.playTap();
            picked.push(tIdx);
            if (picked.length === p.word.length) {
              const built = picked.map((i) => p.scrambled[i]).join('');
              if (built === p.word) {
                soundEngine.playCorrect();
                score += spec.targetScorePerItem;
                onProgress(idx + 1, puzzles.length, score);
                idx++; picked = []; showHint = false;
                if (idx >= puzzles.length) onFinish(puzzles.length, puzzles.length, mistakes, score);
                else render();
              } else {
                soundEngine.playWrong();
                mistakes++;
                picked = [];
                render();
              }
            } else {
              render();
            }
          },
        }, ch));
      });
      container.append(
        tiles,
        el('div', { class: 'row' }, [
          el('button', { type: 'button', class: 'btn-3d btn-gold', disabled: picked.length === 0, onClick: () => { picked.pop(); render(); } }, 'Undo'),
          el('button', { type: 'button', class: 'btn-3d btn-coral', disabled: picked.length === 0, onClick: () => { picked = []; render(); } }, 'Clear'),
        ]),
        msg
      );
    }
  }
  render();
}

function mountStory(container, spec, onProgress, onFinish) {
  const story = generateStory(spec);
  let mistakes = 0;
  const card = el('div', { class: 'card', style: 'background:#fffbeb;border-color:#fbbf24;' }, [
    el('div', { class: 'row' }, [
      el('span', { style: 'font-size:36px;' }, story.emoji),
      el('h2', { style: 'font-size:20px;' }, story.title),
    ]),
    ...story.p.map((txt) => el('p', { style: 'margin:10px 0 0;font-size:15px;line-height:1.45;' }, txt)),
    el('div', { style: 'margin-top:10px;padding:9px 12px;border-radius:12px;background:#fff;font-size:13px;font-weight:800;color:#2563eb;' }, `✨ Moral: ${story.moral}`),
  ]);
  const msg = el('div', { style: 'text-align:center;font-weight:800;color:#d63256;' });
  container.append(card, el('h3', { style: 'font-size:17px;' }, story.q));
  story.options.forEach((opt) => {
    container.append(el('button', {
      type: 'button',
      class: 'btn-3d',
      onClick: () => {
        if (opt === story.a) {
          soundEngine.playCorrect();
          onProgress(1, 1, spec.targetScorePerItem + 50);
          onFinish(1, 1, mistakes, spec.targetScorePerItem + 50);
        } else {
          soundEngine.playWrong();
          mistakes++;
          msg.textContent = 'Check the story clue and try again!';
        }
      },
    }, opt));
  });
  container.append(msg);
}

function mountMemory(container, spec, onProgress, onFinish) {
  const cards = generateMemoryDeck(spec);
  const totalPairs = cards.length / 2;
  let first = null, checking = false, matched = 0, mistakes = 0;

  function render() {
    container.innerHTML = '';
    container.append(el('div', { class: 'card row-between' }, [
      el('strong', { style: 'color:#2563eb;' }, `Matched: ${matched} / ${totalPairs}`),
      el('span', { class: 'subtitle' }, `Misses: ${mistakes}`),
    ]));
    const grid = el('div', { class: 'grid-4' });
    cards.forEach((c, i) => {
      const open = c.flipped || c.matched;
      grid.append(el('button', {
        type: 'button',
        class: `memory-card ${c.matched ? 'matched' : open ? 'open' : ''}`,
        onClick: () => {
          if (open || checking) return;
          soundEngine.playTap();
          c.flipped = true;
          if (first === null) {
            first = i;
            render();
          } else {
            checking = true;
            const prev = first;
            render();
            setTimeout(() => {
              if (cards[prev].key === c.key) {
                soundEngine.playCorrect();
                cards[prev].matched = true;
                c.matched = true;
                matched++;
                onProgress(matched, totalPairs, matched * 120);
                if (matched === totalPairs) {
                  onFinish(totalPairs, totalPairs, mistakes, matched * 120 + Math.max(0, 10 - mistakes) * 20);
                  return;
                }
              } else {
                soundEngine.playWrong();
                mistakes++;
                cards[prev].flipped = false;
                c.flipped = false;
              }
              first = null;
              checking = false;
              render();
            }, 520);
          }
        },
      }, open ? c.display : '❓'));
    });
    container.append(grid);
  }
  render();
}

function mountMaze(container, spec, onProgress, onFinish, cleanup) {
  const maze = generateMaze(spec);
  let r = 0, c = 0, steps = 0;

  const info = el('div', { style: 'text-align:center;font-weight:800;' }, 'Guide Sunny 🦉 to the ⭐! Steps: 0');
  const canvas = el('canvas', { class: 'maze-canvas', width: 340, height: 340 });
  const ctx = canvas.getContext('2d');

  function draw() {
    const w = canvas.width, h = canvas.height;
    const cw = w / maze.cols, ch = h / maze.rows;
    ctx.clearRect(0, 0, w, h);

    // Goal glow
    ctx.fillStyle = 'rgba(251, 191, 36, 0.4)';
    ctx.beginPath();
    ctx.arc((maze.goalCol + 0.5) * cw, (maze.goalRow + 0.5) * ch, Math.min(cw, ch) * 0.42, 0, Math.PI * 2);
    ctx.fill();
    ctx.font = `${Math.floor(Math.min(cw, ch) * 0.55)}px sans-serif`;
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillText('⭐', (maze.goalCol + 0.5) * cw, (maze.goalRow + 0.5) * ch + 2);

    // Walls
    ctx.strokeStyle = '#1e3a8a';
    ctx.lineWidth = 4;
    ctx.lineCap = 'round';
    ctx.beginPath();
    for (let y = 0; y < maze.rows; y++) {
      for (let x = 0; x < maze.cols; x++) {
        const px = x * cw, py = y * ch, bits = maze.walls[y][x];
        if (bits & 1) { ctx.moveTo(px, py); ctx.lineTo(px + cw, py); }
        if (bits & 2) { ctx.moveTo(px + cw, py); ctx.lineTo(px + cw, py + ch); }
        if (bits & 4) { ctx.moveTo(px, py + ch); ctx.lineTo(px + cw, py + ch); }
        if (bits & 8) { ctx.moveTo(px, py); ctx.lineTo(px, py + ch); }
      }
    }
    ctx.stroke();

    // Player dot
    ctx.fillStyle = '#ff5c7c';
    ctx.beginPath();
    ctx.arc((c + 0.5) * cw, (r + 0.5) * ch, Math.min(cw, ch) * 0.28, 0, Math.PI * 2);
    ctx.fill();
    ctx.strokeStyle = '#fff';
    ctx.lineWidth = 3;
    ctx.stroke();
  }

  function move(dr, dc) {
    const bits = maze.walls[r][c];
    const blocked = (dr === -1 && (bits & 1)) || (dc === 1 && (bits & 2)) || (dr === 1 && (bits & 4)) || (dc === -1 && (bits & 8));
    if (blocked) { soundEngine.playWrong(); return; }
    r = Math.max(0, Math.min(maze.rows - 1, r + dr));
    c = Math.max(0, Math.min(maze.cols - 1, c + dc));
    steps++;
    soundEngine.playTap();
    info.textContent = `Guide Sunny 🦉 to the ⭐! Steps: ${steps}`;
    onProgress(r + c, maze.rows + maze.cols - 2, steps * 10);
    draw();
    if (r === maze.goalRow && c === maze.goalCol) {
      const mistakes = steps <= maze.rows * 3 ? 0 : 2;
      onFinish(1, 1, mistakes, Math.max(150, 600 - steps * 8));
    }
  }

  // Keyboard support
  const keyHandler = (e) => {
    if (e.key === 'ArrowUp') { e.preventDefault(); move(-1, 0); }
    if (e.key === 'ArrowRight') { e.preventDefault(); move(0, 1); }
    if (e.key === 'ArrowDown') { e.preventDefault(); move(1, 0); }
    if (e.key === 'ArrowLeft') { e.preventDefault(); move(0, -1); }
  };
  window.addEventListener('keydown', keyHandler);
  cleanup.push(() => window.removeEventListener('keydown', keyHandler));

  // Touch swipe support
  let sx = 0, sy = 0;
  canvas.addEventListener('pointerdown', (e) => { sx = e.clientX; sy = e.clientY; });
  canvas.addEventListener('pointerup', (e) => {
    const dx = e.clientX - sx, dy = e.clientY - sy;
    if (Math.abs(dx) > Math.abs(dy) && Math.abs(dx) > 22) move(0, dx > 0 ? 1 : -1);
    else if (Math.abs(dy) > 22) move(dy > 0 ? 1 : -1, 0);
  });

  const dpad = el('div', { class: 'dpad' }, [
    el('button', { type: 'button', class: 'dpad-btn', 'aria-label': 'Move up', onClick: () => move(-1, 0) }, '▲'),
    el('div', { class: 'row' }, [
      el('button', { type: 'button', class: 'dpad-btn', 'aria-label': 'Move left', onClick: () => move(0, -1) }, '◀'),
      el('button', { type: 'button', class: 'dpad-btn', 'aria-label': 'Move down', onClick: () => move(1, 0) }, '▼'),
      el('button', { type: 'button', class: 'dpad-btn', 'aria-label': 'Move right', onClick: () => move(0, 1) }, '▶'),
    ]),
  ]);

  container.append(info, canvas, dpad);
  draw();
}

function mountSorter(container, spec, onProgress, onFinish) {
  const round = generateSortRound(spec);
  let idx = 0, mistakes = 0, score = 0, msg = 'Tap the basket where it belongs!';

  function render() {
    const item = round.items[idx];
    if (!item) return;
    container.innerHTML = '';
    container.append(
      el('div', { class: 'card', style: 'text-align:center;' }, [
        el('div', { class: 'subtitle', style: 'color:#2563eb;' }, `Item ${idx + 1} of ${round.items.length}`),
        el('div', { style: 'font-size:66px;margin:10px 0;' }, item.emoji),
        el('h2', { style: 'font-size:24px;' }, item.label),
        el('p', { class: 'subtitle', style: 'margin:6px 0 0;' }, msg),
      ]),
      el('div', { class: 'row' }, [
        el('button', { type: 'button', class: 'btn-3d btn-emerald', onClick: () => pick(true) }, `${round.firstEmoji} ${round.firstLabel}`),
        el('button', { type: 'button', class: 'btn-3d btn-tangerine', onClick: () => pick(false) }, `${round.secondEmoji} ${round.secondLabel}`),
      ])
    );
  }
  function pick(isFirst) {
    if (isFirst === round.items[idx].first) {
      soundEngine.playCorrect();
      score += spec.targetScorePerItem;
      idx++;
      msg = 'Awesome sort! ⭐';
      onProgress(idx, round.items.length, score);
      if (idx >= round.items.length) onFinish(round.items.length, round.items.length, mistakes, score);
      else render();
    } else {
      soundEngine.playWrong();
      mistakes++;
      msg = 'Oops! Try the other basket!';
      render();
    }
  }
  render();
}

function mountSpot(container, spec, onProgress, onFinish) {
  const rounds = generateSpotRounds(spec);
  let idx = 0, mistakes = 0, score = 0;

  function render() {
    const r = rounds[idx];
    container.innerHTML = '';
    const grid = el('div', { class: 'grid-4' });
    for (let i = 0; i < r.cols * r.rows; i++) {
      const odd = i === r.oddIndex;
      grid.append(el('button', {
        type: 'button',
        class: 'spot-tile',
        onClick: () => {
          if (odd) {
            soundEngine.playCorrect();
            score += spec.targetScorePerItem;
            idx++;
            onProgress(idx, rounds.length, score);
            if (idx >= rounds.length) onFinish(rounds.length, rounds.length, mistakes, score);
            else render();
          } else {
            soundEngine.playWrong();
            mistakes++;
          }
        },
      }, odd ? r.odd : r.main));
    }
    container.append(
      el('h3', { style: 'text-align:center;' }, `Spot the Odd One! (${idx + 1}/${rounds.length})`),
      el('div', { class: 'card' }, grid)
    );
  }
  render();
}

function mountPattern(container, spec, onProgress, onFinish) {
  const rounds = generatePatterns(spec);
  let idx = 0, mistakes = 0, score = 0;

  function render() {
    const r = rounds[idx];
    container.innerHTML = '';
    const seqRow = el('div', { class: 'scroll-x', style: 'justify-content:center;margin-top:12px;' }, [
      ...r.seq.map((s) => el('div', { class: 'word-slot', style: 'width:46px;height:46px;background:#fff;' }, s)),
      el('div', { class: 'word-slot blank', style: 'width:46px;height:46px;' }, '❓'),
    ]);
    const choices = el('div', { class: 'row' }, r.choices.map((ch) => el('button', {
      type: 'button',
      class: 'btn-3d',
      onClick: () => {
        if (ch === r.expected) {
          soundEngine.playCorrect();
          score += spec.targetScorePerItem;
          idx++;
          onProgress(idx, rounds.length, score);
          if (idx >= rounds.length) onFinish(rounds.length, rounds.length, mistakes, score);
          else render();
        } else {
          soundEngine.playWrong();
          mistakes++;
        }
      },
    }, ch)));
    container.append(
      el('div', { class: 'card', style: 'text-align:center;' }, [
        el('div', { class: 'subtitle' }, `Pattern ${idx + 1} of ${rounds.length}`),
        el('h2', { style: 'margin-top:6px;' }, 'What comes next?'),
        seqRow,
      ]),
      choices
    );
  }
  render();
}

function mountDrawing(container, onFinish) {
  let color = BRUSH_COLORS[0];
  let size = 10;
  let drawing = false;
  let strokesCount = 0;
  const canvas = el('canvas', { class: 'draw-canvas', width: 340, height: 260 });
  const ctx = canvas.getContext('2d');
  ctx.lineCap = 'round';
  ctx.lineJoin = 'round';

  const getPos = (e) => {
    const rect = canvas.getBoundingClientRect();
    return [(e.clientX - rect.left) * (canvas.width / rect.width), (e.clientY - rect.top) * (canvas.height / rect.height)];
  };

  canvas.addEventListener('pointerdown', (e) => {
    drawing = true; strokesCount++;
    const [x, y] = getPos(e);
    ctx.strokeStyle = color; ctx.lineWidth = size;
    ctx.beginPath(); ctx.moveTo(x, y);
  });
  canvas.addEventListener('pointermove', (e) => {
    if (!drawing) return;
    const [x, y] = getPos(e);
    ctx.lineTo(x, y); ctx.stroke();
  });
  window.addEventListener('pointerup', () => { drawing = false; });

  const palette = el('div', { class: 'scroll-x' });
  BRUSH_COLORS.forEach((c) => {
    const sw = el('button', {
      type: 'button',
      class: `swatch ${c === color ? 'active' : ''}`,
      style: `background:${c};`,
      'aria-label': `Color ${c}`,
      onClick: () => {
        soundEngine.playTap();
        color = c;
        palette.querySelectorAll('.swatch').forEach((n) => n.classList.remove('active'));
        sw.classList.add('active');
      },
    });
    palette.append(sw);
  });

  const slider = el('input', { type: 'range', min: 4, max: 26, value: size, style: 'flex:1;' });
  slider.addEventListener('input', () => { size = Number(slider.value); });

  container.append(
    canvas,
    palette,
    el('div', { class: 'row' }, [el('strong', {}, 'Brush'), slider]),
    el('div', { class: 'row' }, [
      el('button', { type: 'button', class: 'btn-3d btn-coral', onClick: () => { ctx.clearRect(0, 0, canvas.width, canvas.height); strokesCount = 0; } }, 'Clear'),
      el('button', { type: 'button', class: 'btn-3d btn-emerald', onClick: () => onFinish(1, 1, 0, 250 + Math.min(250, strokesCount * 15)) }, 'Done ⭐'),
    ])
  );
}

function mountColoring(container, onFinish) {
  let color = BRUSH_COLORS[2];
  const parts = ['Sky', 'Sun', 'Roof', 'Walls', 'Door', 'Grass'].map((name) => ({ name, fill: '#f1f5f9' }));
  function render() {
    container.innerHTML = '';
    const filled = parts.filter((p) => p.fill !== '#f1f5f9').length;
    const grid = el('div', { style: 'display:grid;grid-template-columns:repeat(3,1fr);gap:8px;' });
    parts.forEach((p) => {
      grid.append(el('button', {
        type: 'button',
        class: 'color-part',
        style: `background:${p.fill};`,
        onClick: () => { soundEngine.playTap(); p.fill = color; render(); },
      }, p.name));
    });
    const palette = el('div', { class: 'scroll-x' }, BRUSH_COLORS.map((c) => el('button', {
      type: 'button',
      class: `swatch ${c === color ? 'active' : ''}`,
      style: `background:${c};`,
      onClick: () => { soundEngine.playTap(); color = c; render(); },
    })));
    container.append(
      el('h3', {}, `Tap sections to paint (${filled}/6)`),
      el('div', { class: 'card' }, grid),
      palette,
      el('button', { type: 'button', class: 'btn-3d btn-emerald', onClick: () => onFinish(Math.max(1, filled), 6, filled >= 4 ? 0 : 2, 100 + filled * 50) }, '🎉 Finish Art!')
    );
  }
  render();
}

function mountShapeDesigner(container, onFinish) {
  const shapes = ['🔺', '🟦', '🟡', '🟢', '⭐', '💎', '❤️', '🌙'];
  let active = shapes[0];
  const board = Array(16).fill('');
  function render() {
    container.innerHTML = '';
    const filled = board.filter(Boolean).length;
    const picker = el('div', { class: 'scroll-x' }, shapes.map((s) => el('button', {
      type: 'button',
      class: `chip ${s === active ? 'active' : ''}`,
      style: 'font-size:20px;',
      onClick: () => { soundEngine.playTap(); active = s; render(); },
    }, s)));
    const grid = el('div', { class: 'grid-4' }, board.map((v, i) => el('button', {
      type: 'button',
      class: 'emoji-cell',
      onClick: () => { soundEngine.playTap(); board[i] = board[i] === active ? '' : active; render(); },
    }, v || '')));
    container.append(
      el('h3', {}, 'Tap tiles to build your shape design!'),
      picker,
      el('div', { class: 'card' }, grid),
      el('div', { class: 'row' }, [
        el('button', { type: 'button', class: 'btn-3d btn-coral', onClick: () => { board.fill(''); render(); } }, 'Clear'),
        el('button', { type: 'button', class: 'btn-3d btn-emerald', onClick: () => onFinish(1, 1, 0, 150 + filled * 20) }, 'Save ⭐'),
      ])
    );
  }
  render();
}

function mountEmojiArt(container, onFinish) {
  const palette = ['🟥', '🟧', '🟨', '🟩', '🟦', '🟪', '⬜', '⭐', '❤️', '🌸', '☁️', '🌳'];
  let active = palette[0];
  const board = Array(25).fill('⬜');
  function render() {
    container.innerHTML = '';
    const painted = board.filter((x) => x !== '⬜').length;
    const picker = el('div', { class: 'scroll-x' }, palette.map((e) => el('button', {
      type: 'button',
      class: `chip ${e === active ? 'active' : ''}`,
      style: 'font-size:18px;',
      onClick: () => { soundEngine.playTap(); active = e; render(); },
    }, e)));
    const grid = el('div', { style: 'display:grid;grid-template-columns:repeat(5,1fr);gap:5px;' }, board.map((v, i) => el('button', {
      type: 'button',
      class: 'emoji-cell',
      onClick: () => { soundEngine.playTap(); board[i] = active; render(); },
    }, v)));
    container.append(
      el('h3', {}, 'Stamp emojis to craft pixel art!'),
      picker,
      el('div', { class: 'card' }, grid),
      el('div', { class: 'row' }, [
        el('button', { type: 'button', class: 'btn-3d btn-coral', onClick: () => { board.fill('⬜'); render(); } }, 'Reset'),
        el('button', { type: 'button', class: 'btn-3d btn-emerald', onClick: () => onFinish(1, 1, 0, 150 + painted * 15) }, 'Done ⭐'),
      ])
    );
  }
  render();
}
