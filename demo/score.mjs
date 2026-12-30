// 120 BPM. Stereo keys and plucked lead over a syncopated rhythm section.
import { writeFileSync } from "node:fs";
const rate = 44100,
  samples = new Float32Array(30 * rate * 2);
const sin = (x) => Math.sin(2 * Math.PI * x);
let seed = 971;
const noise = () => (seed = (seed * 16807) % 2147483647) / 1073741824 - 1;
function play(start, length, pan, voice) {
  const left = Math.sqrt(1 - pan),
    right = Math.sqrt(1 + pan);
  const offset = Math.round(start * rate);
  for (let i = 0; i < length * rate && offset + i < samples.length / 2; i++) {
    const t = i / rate,
      j = 2 * (offset + i);
    const value =
      voice(t, t / length) * Math.min(1, t * 600, (length - t) * 100);
    samples[j] += value * left;
    samples[j + 1] += value * right;
  }
}
function note(start, midi, length, volume, kind = "keys", pan = 0) {
  const hz = 440 * 2 ** ((midi - 69) / 12);
  play(start, length, pan, (t, u) => {
    const p = t * hz;
    let wave;
    switch (kind) {
      case "pluck":
        wave =
          sin(p) +
          0.48 * sin(2.002 * p) * Math.exp(-6 * t) +
          0.25 * sin(3 * p) * Math.exp(-14 * t);
        break;
      case "bass":
        wave = sin(p) + 0.35 * sin(2 * p) + 0.16 * sin(3 * p);
        break;
      case "kick":
        wave = sin(p + 2.8 * (1 - Math.exp(-28 * t)));
        break;
      case "pop":
        wave = sin(p - 2.5 * (1 - Math.exp(-42 * t)));
        break;
      case "bell":
        wave =
          sin(p) +
          0.25 * sin(2.01 * p) +
          0.11 * sin(4.13 * p) * Math.exp(-9 * t);
        break;
      default:
        wave =
          0.6 * sin(p) +
          0.4 * sin(1.004 * p) +
          0.19 * sin(2 * p) * Math.exp(-4 * t);
    }
    return (
      volume * wave * Math.exp((kind === "keys" ? -2 : -4) * u) * (1 - u * u)
    );
  });
}
const voicings = [
  [38, 57, 60, 64, 65],
  [43, 55, 59, 62, 69],
  [40, 55, 59, 62, 67],
  [45, 55, 60, 64, 71],
];
for (let bar = 0; bar < 15; bar++) {
  const beat = 2 * bar,
    [bass, ...chord] = voicings[bar === 14 ? 0 : bar % 4];
  note(beat, bass, 2, 0.21, "bass");
  chord.forEach((n, k) =>
    note(beat + k * 0.024, n, 3, 0.095, "keys", k * 0.34 - 0.51),
  );
  if (bar === 14) break;
  const phrase = [
    [
      [0.25, 69],
      [0.625, 72],
      [0.75, 76],
      [1.5, 74],
    ],
    [
      [0, 71],
      [0.75, 67],
      [1.125, 69],
      [1.5, 74],
    ],
    [
      [0.25, 76],
      [0.5, 79],
      [0.875, 74],
      [1.25, 71],
      [1.75, 67],
    ],
    [
      [0, 69],
      [0.625, 72],
      [1, 71],
      [1.375, 64],
    ],
  ][bar % 4];
  if (bar !== 8 && bar !== 9)
    for (const [delay, pitch] of phrase) {
      note(beat + delay, pitch, 1.1, 0.15, "pluck", -0.12);
      note(beat + delay + 0.375, pitch, 0.92, 0.035, "pluck", 0.55);
    }
  if (bar >= 2 && bar < 13) {
    note(beat + 0.75, bass + 12, 0.48, 0.105, "bass");
    note(beat + 1.25, bass, 1.04, 0.175, "bass");
    note(beat, 31, 0.38, 0.34, "kick");
    note(beat + 1.25, 31, 0.32, 0.28, "kick");
    for (const hit of [0.5, 1.5]) {
      play(
        beat + hit,
        0.16,
        -0.13,
        (t, u) => (0.14 * noise() + 0.115 * sin(185 * t)) * Math.exp(-6 * u),
      );
    }
    for (let i = 1; i < 8; i += 2) {
      let last = 0;
      play(beat + i * 0.25, 0.12, 0.38, (_, u) => {
        const n = noise(),
          x = n - last;
        last = n;
        return 0.035 * x * Math.exp(-5 * u);
      });
    }
  }
}
// Sweeps crest at scene cuts and as the sharing sheet slides up.
for (const cut of [3, 6, 11, 12.8, 16, 21, 22.94, 26]) {
  let fast = 0,
    slow = 0;
  play(cut - 0.24, 0.52, cut % 2 ? 0.28 : -0.28, (_, u) => {
    fast += (noise() - fast) * (0.05 + 0.32 * u);
    slow += (fast - slow) * 0.048;
    return 0.38 * (fast - slow) * Math.sin(Math.PI * u) ** 3;
  });
}
// Springing cards, calculation rows, tap, confirmation, send and logo.
[69, 72, 76].forEach((n, i) =>
  note(6 + (10 + 16 * i) / 30, n, 0.19, 0.24, "pop"),
);
[74, 78, 81].forEach((n, i) =>
  note(11 + (61 + 8 * i) / 30, n, 0.13, 0.17, "pop"),
);
note(17.82, 76, 0.064, 0.26, "pop");
note(18, 79, 0.54, 0.18, "bell");
note(18.14, 86, 1, 0.19, "bell");
play(
  22.86,
  0.3,
  0.14,
  (t, u) => 0.16 * sin(420 * t + 1360 * t * t) * Math.sin(Math.PI * u) ** 2,
);
[69, 74, 81].forEach((n, i) => note(26.05 + i * 0.155, n, 1.8, 0.14, "bell"));
note(28, 74, 2, 0.16, "bell");
const wav = Buffer.alloc(44 + 2 * samples.length);
wav.write("RIFF");
wav.writeUInt32LE(wav.length - 8, 4);
wav.write("WAVEfmt ", 8);
wav.writeUInt32LE(16, 16);
wav.writeUInt16LE(1, 20);
wav.writeUInt16LE(2, 22);
wav.writeUInt32LE(rate, 24);
wav.writeUInt32LE(rate * 4, 28);
wav.writeUInt16LE(4, 32);
wav.writeUInt16LE(16, 34);
wav.write("data", 36);
wav.writeUInt32LE(wav.length - 44, 40);
samples.forEach((x, i) =>
  wav.writeInt16LE(
    28000 *
      Math.tanh(1.42 * x) *
      Math.min(1, (samples.length - i) / (2 * rate)),
    44 + 2 * i,
  ),
);
writeFileSync("public/score.wav", wav);
