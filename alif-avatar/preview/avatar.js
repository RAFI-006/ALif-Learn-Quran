// ALIF avatar — reference renderer + controller (JS).
// The Kotlin version (AlifAvatar.kt) follows the same maths 1:1.
// If you change a number here, change it there too.

const MOOD_KEYS = ["smile","browRaise","browWorry","squint","blush","tilt","lean","lookX","lookY"];
const TRIGGER_SECONDS = { celebrate: 1.2, nod: 0.9, greet: 1.4, giggle: 0.8, tilt: 1.0, shake: 1.0 };

function approach(cur, target, k, dt) { return cur + (target - cur) * (1 - Math.exp(-k * dt)); }
function rand(a, b) { return a + Math.random() * (b - a); }

class AvatarController {
  constructor(rig, behaviors) {
    this.rig = rig;
    this.behaviors = behaviors;
    this.t = 0;
    this.baseMood = behaviors.baseMood || "neutral";
    this.mood = this.baseMood;
    this.moodUntil = -1;
    this.v = Object.assign({}, this.moodTarget(this.mood));   // smoothed mood values
    this.mouthOpen = 0;
    this.talking = false;
    this.externalLevel = null;      // 0..1 from audio envelope, or null
    this.attention = 0; this.attentionTarget = 0;   // 0..1 learner's voice level while listening
    this.blink = 0; this.nextBlink = rand(1.5, 4); this.blinkStart = -1; this.doubleBlink = false;
    this.wander = { x: 0, y: 0 }; this.wanderTarget = { x: 0, y: 0 }; this.nextWander = rand(2, 4);
    this.tapLook = null; this.tapLookUntil = -1;
    this.active = [];               // [{name, start}]
    this.sparkles = [];
  }

  moodTarget(name) {
    const m = (this.behaviors.moods || {})[name] || (this.behaviors.moods || {})[this.baseMood] || {};
    const out = {}; MOOD_KEYS.forEach(k => out[k] = m[k] || 0); return out;
  }

  // ---- public API (same names in Kotlin) ----
  setMood(name, holdMs) { this.mood = name; this.moodUntil = holdMs ? this.t + holdMs / 1000 : -1; }
  setTalking(on) { this.talking = on; if (!on) this.externalLevel = null; }
  setMouthLevel(level) { this.externalLevel = level == null ? null : Math.max(0, Math.min(1, level)); }
  setAttention(level) { this.attentionTarget = Math.max(0, Math.min(1, level || 0)); }
  trigger(name) {
    if (!(name in TRIGGER_SECONDS)) return;
    this.active = this.active.filter(a => a.name !== name);
    this.active.push({ name, start: this.t });
    if (name === "celebrate") this.spawnSparkles(7);
  }
  onEvent(eventName) {
    const e = (this.behaviors.events || {})[eventName]; if (!e) return;
    if (e.talking !== undefined) this.setTalking(e.talking);
    if (e.mood) this.setMood(e.mood, e.holdMs);
    if (e.trigger) this.trigger(e.trigger);
  }
  onTap(x, y) {   // x, y in rig viewBox units
    const [hx, hy] = this.rig.face.mouth.center;
    this.tapLook = { x: Math.max(-1, Math.min(1, (x - hx) / 120)), y: Math.max(-1, Math.min(1, (y - hy + 60) / 120)) };
    this.tapLookUntil = this.t + 1.2;
    this.onEvent("avatarTapped");
  }

  spawnSparkles(n) {
    const vb = this.rig.viewBox;
    for (let i = 0; i < n; i++) {
      const a = -Math.PI * (0.1 + 0.8 * (i / (n - 1)));       // arc above the head
      const r = rand(130, 175);
      this.sparkles.push({ x: vb[0] / 2 + Math.cos(a) * r, y: 215 + Math.sin(a) * r * 0.9,
        start: this.t + i * 0.06, life: rand(0.9, 1.3), size: rand(7, 12) });
    }
  }

  update(dt) {
    dt = Math.min(dt, 0.05);
    this.t += dt; const t = this.t;

    if (this.moodUntil > 0 && t >= this.moodUntil) { this.mood = this.baseMood; this.moodUntil = -1; }

    // mood smoothing
    const target = this.moodTarget(this.mood);
    MOOD_KEYS.forEach(k => this.v[k] = approach(this.v[k], target[k], 6, dt));

    // blink
    if (this.blinkStart < 0 && t >= this.nextBlink) { this.blinkStart = t; this.doubleBlink = Math.random() < 0.2; }
    if (this.blinkStart >= 0) {
      const d = this.doubleBlink ? 0.36 : 0.16, p = (t - this.blinkStart) / 0.16;
      const local = p % 1; this.blink = local < 0.5 ? local * 2 : (1 - local) * 2;
      if (t - this.blinkStart >= d) { this.blinkStart = -1; this.blink = 0; this.nextBlink = t + rand(2.2, 5.0); }
    }

    // eye wander
    if (t >= this.nextWander) { this.wanderTarget = { x: rand(-0.3, 0.3), y: rand(-0.2, 0.2) }; this.nextWander = t + rand(2.5, 4.5); }
    this.wander.x = approach(this.wander.x, this.wanderTarget.x, 8, dt);
    this.wander.y = approach(this.wander.y, this.wanderTarget.y, 8, dt);

    // mouth
    let openTarget = 0;
    if (this.externalLevel != null) openTarget = this.externalLevel;
    else if (this.talking) openTarget = Math.max(0, Math.sin(t * 11) * 0.6 + Math.sin(t * 17.3) * 0.4) * 0.85;
    this.mouthOpen = approach(this.mouthOpen, openTarget, 18, dt);

    // attention: lean in and lift the brows while the learner speaks
    this.attention = approach(this.attention, this.attentionTarget, 10, dt);

    // pose
    const breath = Math.sin(2 * Math.PI * t / 4.2);
    const pose = {
      bodyY: 0, bodyScaleY: 1 + 0.012 * breath,
      headX: 0, headY: -1.2 * breath + this.v.lean * 4 + this.attention * 3,
      headRot: this.v.tilt + 1.2 * Math.sin(2 * Math.PI * t / 7.3) + 0.6 * Math.sin(2 * Math.PI * t / 3.1),
      headScale: 1 + this.v.lean * 0.03 + this.attention * 0.02,
      smile: this.v.smile, open: this.mouthOpen,
      browRaise: this.v.browRaise + this.attention * 0.3, browWorry: this.v.browWorry,
      squint: this.v.squint, blush: Math.max(this.v.blush, this.rig.baseBlush || 0),
      blink: this.blink,
      lookX: this.v.lookX + this.wander.x, lookY: this.v.lookY + this.wander.y,
    };
    if (this.tapLook && t < this.tapLookUntil) { pose.lookX = this.tapLook.x; pose.lookY = this.tapLook.y; }

    // triggers
    this.active = this.active.filter(a => t - a.start < TRIGGER_SECONDS[a.name]);
    for (const a of this.active) {
      const p = (t - a.start) / TRIGGER_SECONDS[a.name], s = Math.sin(Math.PI * p);
      switch (a.name) {
        case "celebrate": pose.bodyY -= 16 * Math.abs(Math.sin(2 * Math.PI * p)) * (1 - p); pose.smile += 0.2 * s; pose.browRaise += 0.4 * s; break;
        case "nod":       pose.headY += 5 * Math.sin(4 * Math.PI * p) * (1 - p); break;
        case "greet":     pose.headRot += 6 * s; pose.browRaise += 0.6 * s; pose.smile += 0.3 * s; break;
        case "giggle":    pose.bodyY -= 5 * Math.abs(Math.sin(4 * Math.PI * p)) * (1 - p); pose.squint += 0.6 * s; pose.smile += 0.4 * s; break;
        case "tilt":      pose.headRot -= 8 * s; pose.browRaise += 0.5 * s; break;
        case "shake":     pose.headRot += 5 * Math.sin(5 * Math.PI * p) * (1 - p); break;
      }
    }
    pose.smile = Math.max(-1, Math.min(1, pose.smile));
    pose.squint = Math.min(1, pose.squint);
    pose.browRaise = Math.max(-1, Math.min(1, pose.browRaise));
    pose.lookX = Math.max(-1, Math.min(1, pose.lookX)); pose.lookY = Math.max(-1, Math.min(1, pose.lookY));

    // sparkles
    this.sparkles = this.sparkles.filter(s => t - s.start < s.life);
    pose.sparkles = this.sparkles.filter(s => t >= s.start).map(s => {
      const p = (t - s.start) / s.life;
      return { x: s.x, y: s.y - 10 * p, size: s.size * Math.sin(Math.PI * p), alpha: Math.sin(Math.PI * p) };
    });
    return pose;
  }
}

// ---------------- renderer (Canvas 2D) ----------------
function color(rig, key) { if (!key) return null; return key.startsWith("#") ? key : (rig.palette[key] || "#FF00FF"); }

function drawFace(ctx, rig, p) {
  const f = rig.face;
  const fx = p.lookX * 3, fy = p.lookY * 2;           // whole-face parallax
  // blush
  if (f.blush && p.blush > 0.01) {
    ctx.save(); ctx.globalAlpha = 0.5 * p.blush; ctx.fillStyle = color(rig, f.blush.color);
    for (const c of [f.blush.left, f.blush.right]) { ctx.beginPath(); ctx.ellipse(c[0] + fx, c[1] + fy, f.blush.rx, f.blush.ry, 0, 0, Math.PI * 2); ctx.fill(); }
    ctx.restore();
  }
  // eyes
  const e = f.eyes, open = (1 - p.blink) * (1 - 0.45 * p.squint);
  for (const c of [e.left, e.right]) {
    const cx = c[0] + fx + p.lookX * 2.5, cy = c[1] + fy + p.lookY * 2;
    const ry = e.ry * Math.max(open, 0.08);
    ctx.fillStyle = color(rig, e.color);
    ctx.beginPath(); ctx.ellipse(cx, cy, e.rx, ry, 0, 0, Math.PI * 2); ctx.fill();
    if (open > 0.35) { ctx.fillStyle = "rgba(255,255,255,0.9)"; ctx.beginPath(); ctx.arc(cx + e.rx * 0.3, cy - ry * 0.35, e.rx * 0.28, 0, Math.PI * 2); ctx.fill(); }
    if (e.lid) {
      ctx.strokeStyle = color(rig, e.color); ctx.lineWidth = 2.5; ctx.lineCap = "round";
      ctx.beginPath(); ctx.moveTo(cx - e.rx * 1.15, cy - ry * 0.2);
      ctx.quadraticCurveTo(cx, cy - ry * 1.25 - 2, cx + e.rx * 1.15, cy - ry * 0.2); ctx.stroke();
      if (e.lash) {
        const side = c === e.left ? -1 : 1;
        ctx.beginPath(); ctx.moveTo(cx + side * e.rx * 1.1, cy - ry * 0.35);
        ctx.lineTo(cx + side * e.rx * 1.4, cy - ry * 0.6); ctx.stroke();
      }
    }
  }
  // brows
  const b = f.brows;
  ctx.strokeStyle = color(rig, b.color); ctx.lineWidth = b.thickness; ctx.lineCap = "round";
  [[b.left, -1], [b.right, 1]].forEach(([c, s]) => {
    const base = c[1] + fy - p.browRaise * 6;
    const innerX = c[0] + fx - s * b.width / 2, outerX = c[0] + fx + s * b.width / 2;
    const innerY = base - p.browWorry * 7, outerY = base + p.browWorry * 3;
    ctx.beginPath(); ctx.moveTo(outerX, outerY);
    ctx.quadraticCurveTo(c[0] + fx, Math.min(innerY, outerY) - 4, innerX, innerY); ctx.stroke();
  });
  // mouth
  const m = f.mouth, cx = m.center[0] + fx, cy = m.center[1] + fy;
  const ww = m.width * (1 - 0.25 * p.open), cornerY = cy - p.smile * 6;
  const topY = cy + p.smile * 2 - p.open * 6, botY = cy + p.smile * 9 + p.open * 20;
  ctx.beginPath(); ctx.moveTo(cx - ww / 2, cornerY);
  ctx.quadraticCurveTo(cx, topY, cx + ww / 2, cornerY);
  ctx.quadraticCurveTo(cx, botY, cx - ww / 2, cornerY); ctx.closePath();
  ctx.fillStyle = color(rig, p.open > 0.05 ? m.inner : m.color); ctx.fill();
  ctx.strokeStyle = color(rig, m.color); ctx.lineWidth = m.strokeWidth || 3; ctx.lineJoin = "round"; ctx.lineCap = "round"; ctx.stroke();
}

function drawStar(ctx, x, y, r) {
  ctx.beginPath();
  for (let i = 0; i < 8; i++) {
    const a = i * Math.PI / 4 - Math.PI / 2, rr = i % 2 === 0 ? r : r * 0.32;
    const px = x + Math.cos(a) * rr, py = y + Math.sin(a) * rr;
    i === 0 ? ctx.moveTo(px, py) : ctx.lineTo(px, py);
  }
  ctx.closePath(); ctx.fill();
}

const pathCache = new WeakMap();
function pathOf(layer) { let p = pathCache.get(layer); if (!p) { p = new Path2D(layer.d); pathCache.set(layer, p); } return p; }

function drawAvatar(ctx, rig, pose, w, h) {
  const [vw, vh] = rig.viewBox, scale = Math.min(w / vw, h / vh);
  ctx.save();
  ctx.translate((w - vw * scale) / 2, (h - vh * scale) / 2); ctx.scale(scale, scale);
  const [bx, by] = rig.pivots.body, [hx, hy] = rig.pivots.head;
  const bodyT = () => { ctx.translate(0, pose.bodyY); ctx.translate(bx, by); ctx.scale(1, pose.bodyScaleY); ctx.translate(-bx, -by); };
  const headT = () => { bodyT(); ctx.translate(pose.headX, pose.headY); ctx.translate(hx, hy); ctx.rotate(pose.headRot * Math.PI / 180); ctx.scale(pose.headScale, pose.headScale); ctx.translate(-hx, -hy); };
  for (const L of rig.layers) {
    ctx.save();
    if (L.type === "face") { headT(); drawFace(ctx, rig, pose); ctx.restore(); continue; }
    L.group === "head" ? headT() : bodyT();
    ctx.globalAlpha = L.opacity == null ? 1 : L.opacity;
    const path = pathOf(L);
    if (L.fill) { ctx.fillStyle = color(rig, L.fill); ctx.fill(path); }
    if (L.stroke) { ctx.strokeStyle = color(rig, L.stroke); ctx.lineWidth = L.strokeWidth || 2; ctx.lineCap = "round"; ctx.lineJoin = "round"; ctx.stroke(path); }
    ctx.restore();
  }
  ctx.fillStyle = color(rig, rig.sparkleColor || "#D9B875");
  for (const s of pose.sparkles || []) { ctx.save(); ctx.globalAlpha = s.alpha; drawStar(ctx, s.x, s.y, s.size); ctx.restore(); }
  ctx.restore();
}

// Mouth envelope: same format produced by tools/make_envelope.py
function envelopeLevel(env, positionMs) {
  if (!env) return 0;
  const i = Math.floor(positionMs / env.frameMs);
  return i < 0 || i >= env.levels.length ? 0 : env.levels[i];
}
