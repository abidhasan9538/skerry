import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

/**
 * Generates all of Skerry's music and sound effects from code: no samples, no libraries.
 *
 * Run from the project root:   java tools/SkerryAudio.java
 *
 * Writes 16-bit 44.1 kHz WAV files into resources/audio/ with the names AudioPlayer expects:
 *   menu.wav, level1.wav, level2.wav                      seamless music loops (stereo)
 *   jump.wav, attack1-3.wav, die.wav, gameover.wav,
 *   lvlcompleted.wav                                      sound effects (mono)
 *
 * The style is dark folk-horror: modal drones in D Phrygian, plucked strings, a bowed
 * fiddle, frame drums, funeral bells and wind. Loudness is matched to the original audio
 * so the in-game balance between music and effects stays the same.
 * Restore the original audio with:   git checkout resources/audio/
 */
public class SkerryAudio {

	static final int SR = 44100;
	static final String OUT = "resources/audio/";

	public static void main(String[] args) throws IOException {
		writeStereo("menu", menu(), -22);
		writeStereo("level1", level1(), -23);
		writeStereo("level2", level2(), -21);

		writeMono("jump", jump(), -19);
		writeMono("attack1", swing(1, 3400, 2650, 1.0), -16);
		writeMono("attack2", swing(2, 3000, 2900, 0.9), -16.5);
		writeMono("attack3", swing(3, 3800, 2450, 1.1), -16);
		writeMono("die", die(), -18);
		writeMono("gameover", gameOver(), -22);
		writeMono("lvlcompleted", levelCompleted(), -21);
		System.out.println("Done. Files written to " + OUT);
	}

	// ------------------------------------------------------------------ music

	/** Main menu: slow, sparse and cold. Drone, swelling chords, distant bells, wind, a heartbeat. */
	static double[][] menu() {
		Loop s = new Loop(64);
		s.drone(38, 45, 0.16);
		int[][] chords = { DM, EB, DM, CM, DM, BB, EB, DM };
		for (int i = 0; i < chords.length; i++)
			s.pad(chords[i], i * 8, 16, 0.055);
		s.wind(0.045);

		int[][] bellFigures = { { 74, 69, 65 }, { 72, 69, 67 }, { 74, 70, 69 }, { 69, 65, 62 } };
		for (int i = 0; i < 8; i++) {
			int[] fig = bellFigures[i % bellFigures.length];
			for (int k = 0; k < fig.length; k++)
				s.add(bell(mtof(fig[k]), 5.0), 2 + i * 8 + k * 1.35, 0.075, (k - 1) * 0.35);
		}

		int[] pent = { 62, 65, 67, 69, 72, 74 };
		Random r = new Random(7);
		for (double t = 4; t < 64; t += 1.0)
			if (r.nextDouble() < 0.35)
				s.add(pluck(mtof(pent[r.nextInt(pent.length)]), 3.0, 0.55, r.nextLong(), 0.9965), t, 0.09, r.nextDouble() - 0.5);

		for (double t = 0; t < 64; t += 4) { // slow double heartbeat
			s.add(drum(46, 0.6, 0.35), t + 0.0, 0.42, 0);
			s.add(drum(44, 0.6, 0.35), t + 0.32, 0.30, 0);
		}
		return s.render(0.42);
	}

	/** Levels 1, 3, 5: a steady folk march at 80 BPM with plucked ostinato and a fiddle tune. */
	static double[][] level1() {
		double beat = 0.75;
		Loop s = new Loop(72); // 24 bars of 4 beats
		s.drone(38, 45, 0.15);
		s.wind(0.03);

		int[][] prog = { DM3, DM3, EB3, EB3, CM3, CM3, DM3, DM3 };
		double[][] drumHits = { { 0, 58, 1.0 }, { 1.5, 58, 0.4 }, { 2, 76, 0.7 }, { 3, 58, 0.5 }, { 3.5, 88, 0.35 } };
		int[] pattern = { 0, 2, 3, 2, 1, 2, 3, 2 };
		for (int bar = 0; bar < 24; bar++) {
			double t0 = bar * 4 * beat;
			for (double[] h : drumHits)
				s.add(drum(h[1], 0.5, 0.25), t0 + h[0] * beat, 0.5 * h[2], 0);
			if (bar >= 4) {
				int[] ch = prog[bar % 8];
				for (int i = 0; i < 8; i++) {
					int idx = pattern[i];
					int note = idx == 3 ? ch[0] + 12 : ch[idx];
					s.add(pluck(mtof(note), 1.2, 0.7, bar * 31 + i, 0.995), t0 + i * beat / 2, 0.16, i % 2 == 0 ? -0.25 : 0.25);
				}
			}
		}

		double[][] tune = { { 0, 1.5, 62 }, { 1.5, .5, 63 }, { 2, 2, 65 }, { 4, 1, 67 }, { 5, 1, 65 }, { 6, 2, 63 },
				{ 8, 3, 62 }, { 11, 1, 60 }, { 12, 4, 62 }, { 16, 1.5, 69 }, { 17.5, .5, 70 }, { 18, 2, 69 },
				{ 20, 1, 67 }, { 21, 1, 65 }, { 22, 1, 63 }, { 23, 1, 65 }, { 24, 2, 62 }, { 26, 2, 60 }, { 28, 4, 62 } };
		double start = 12 * 4 * beat;
		for (double[] n : tune)
			s.add(fiddle(mtof(n[2]), n[1] * beat, 5.5), start + n[0] * beat, 0.16, 0.1);
		int[] low = { 50, 50, 51, 51, 48, 48, 50, 50 };
		for (int i = 0; i < 8; i++)
			s.add(fiddle(mtof(low[i] - 12), 4 * beat, 4.5), start + i * 4 * beat, 0.11, -0.2);
		return s.render(0.3);
	}

	/** Levels 2 and 4: tense and driving at 96 BPM, with a minor-second drone and fast plucking. */
	static double[][] level2() {
		double beat = 0.625;
		Loop s = new Loop(60); // 24 bars of 4 beats
		s.drone(38, 39, 0.12);
		s.wind(0.035);

		double[][] toms = { { 0, 56, 1 }, { .75, 56, .5 }, { 1.5, 70, .6 }, { 2, 56, .9 }, { 2.75, 56, .5 }, { 3.5, 92, .6 } };
		int[][] riffs = { { 50, 51, 50, 53, 50, 51, 56, 53 }, { 50, 51, 53, 51, 50, 48, 49, 51 } };
		for (int bar = 0; bar < 24; bar++) {
			double t0 = bar * 4 * beat;
			for (double[] h : toms)
				s.add(drum(h[1], 0.45, 0.3), t0 + h[0] * beat, 0.55 * h[2], 0);
			if (bar >= 2 && bar < 22) {
				int[] riff = riffs[(bar / 4) % 2];
				for (int i = 0; i < 16; i++)
					s.add(pluck(mtof(riff[i % 8]), 0.6, 0.8, bar * 97 + i, 0.993), t0 + i * beat / 4,
							i % 4 == 0 ? 0.15 : 0.1, i % 2 == 0 ? -0.3 : 0.3);
			}
			if (bar % 4 == 0)
				s.add(bell(mtof(bar % 8 == 0 ? 74 : 75), 4), t0, 0.05, 0.4);
		}
		int[] cello = { 50, 51, 48, 49 };
		for (int i = 0; i < 8; i++)
			s.add(fiddle(mtof(cello[i % 4] - 12), 8 * beat, 4.0), (4 + i * 2) * 4 * beat, 0.13, -0.15);
		return s.render(0.28);
	}

	// ------------------------------------------------------------------ effects

	/** A short cloth-and-air whoosh with a soft push-off thump. */
	static double[] jump() {
		int n = sec(0.32);
		double[] out = new double[n];
		Random r = new Random(11);
		Svf f = new Svf();
		for (int i = 0; i < n; i++) {
			double t = i / (double) SR;
			double env = Math.min(1, t / 0.012) * Math.exp(-t * 14);
			double fc = 500 + 2400 * Math.min(1, t / 0.12);
			out[i] = f.band(r.nextGaussian(), fc, 1.4) * env * 0.8;
		}
		mix(out, drum(70, 0.15, 0.05), 0, 0.5);
		return out;
	}

	/**
	 * Sword swing, built from three layers:
	 *  - the blade cutting the air: narrow, whistling noise whose pitch rises then falls (Doppler),
	 *  - steel scraping: bright noise through a short comb filter, which gives it a metallic sheen,
	 *  - the "shing": inharmonic steel partials, each doubled and slightly detuned so they shimmer.
	 */
	static double[] swing(int seed, double whistle, double ring, double speed) {
		int n = sec(0.45);
		double[] out = new double[n];
		Random r = new Random(seed * 13);
		double cut = 0.17 / speed; // how long the blade takes to pass

		Svf air = new Svf();
		for (int i = 0; i < n; i++) {
			double t = i / (double) SR;
			if (t > cut)
				break;
			double u = t / cut;
			double env = Math.pow(Math.sin(Math.PI * u), 1.6);
			double fc = whistle * (0.45 + 0.75 * Math.sin(Math.PI * Math.min(1, u * 1.1)));
			out[i] += air.band(r.nextGaussian(), fc, 0.22) * env * 0.55;
		}

		int delay = (int) Math.round(SR / (ring * 0.5));
		double[] comb = new double[delay];
		Svf hiss = new Svf();
		int ci = 0;
		for (int i = 0; i < n; i++) {
			double t = i / (double) SR;
			double env = Math.min(1, t / (cut * 0.35)) * Math.exp(-Math.max(0, t - cut * 0.35) * 16);
			double x = hiss.band(r.nextGaussian(), 6500, 1.1) * env;
			double y = x + 0.82 * comb[ci];
			comb[ci] = y;
			ci = (ci + 1) % delay;
			out[i] += y * 0.11;
		}

		double[] ratios = { 1, 1.41, 1.99, 2.57, 3.32 };
		double[] amps = { 1, .7, .5, .35, .2 };
		int t0 = sec(cut * 0.4);
		for (int i = t0; i < n; i++) {
			double t = (i - t0) / (double) SR;
			double v = 0;
			for (int k = 0; k < ratios.length; k++) {
				double f = ring * ratios[k];
				double beat = 3 + 2 * k;
				v += amps[k] * (Math.sin(2 * Math.PI * f * t) + Math.sin(2 * Math.PI * (f + beat) * t))
						* Math.exp(-t * (7 + 4 * k));
			}
			out[i] += v * 0.06 * Math.min(1, t / 0.003);
		}
		fadeOut(out, 0.04);
		return out;
	}

	/** Death: a heavy body hit, a crunch, and a falling groan. */
	static double[] die() {
		int n = sec(1.45);
		double[] out = new double[n];
		mix(out, drum(44, 0.9, 0.6), 0, 1.0);
		Random r = new Random(5);
		Svf f = new Svf();
		for (int i = 0; i < sec(0.25); i++) {
			double t = i / (double) SR;
			out[i] += f.low(r.nextGaussian(), 1600, 1.0) * Math.exp(-t * 18) * 0.5;
		}
		double[] groan = new double[sec(1.3)];
		double ph = 0;
		Svf g = new Svf();
		for (int i = 0; i < groan.length; i++) {
			double t = i / (double) SR;
			double fr = 140 * Math.pow(0.5, t / 1.1) * (1 + 0.02 * Math.sin(2 * Math.PI * 6 * t));
			ph += fr / SR;
			double saw = 2 * (ph - Math.floor(ph)) - 1;
			double env = Math.min(1, t / 0.08) * Math.pow(1 - t / 1.3, 1.5);
			groan[i] = g.low(saw, 500, 0.9) * env * 0.5;
		}
		mix(out, groan, sec(0.1), 1.0);
		return reverbMono(out, 0.25);
	}

	/** Game over: two funeral bell tolls over a slowly descending horn line. */
	static double[] gameOver() {
		double[] out = new double[sec(5.6)];
		mix(out, bell(mtof(50), 4.5), 0, 0.9);
		mix(out, bell(mtof(50), 3.5), sec(1.8), 0.75);
		int[] line = { 62, 60, 58, 57 };
		double[] durs = { 0.9, 0.9, 0.9, 2.2 };
		double t = 0.2;
		for (int i = 0; i < line.length; i++) {
			mix(out, horn(mtof(line[i] - 12), durs[i] + 0.2), sec(t), 0.45);
			t += durs[i];
		}
		mix(out, fiddle(mtof(38), 4.5, 3.0), sec(0.3), 0.25);
		return reverbMono(out, 0.4);
	}

	/** Level complete: a rising horn call that resolves on a D major chord (a ray of light). */
	static double[] levelCompleted() {
		double[] out = new double[sec(5.0)];
		int[] call = { 62, 65, 69, 74 };
		double[] at = { 0, 0.35, 0.7, 1.05 };
		for (int i = 0; i < call.length; i++)
			mix(out, horn(mtof(call[i]), i == 3 ? 2.6 : 0.45), sec(at[i]), 0.4);
		int[] major = { 50, 57, 62, 66, 69 };
		for (int i = 0; i < major.length; i++)
			mix(out, pluck(mtof(major[i]), 3.2, 0.8, 40 + i, 0.997), sec(1.05 + i * 0.045), 0.32);
		mix(out, bell(mtof(78), 3.2), sec(1.1), 0.25);
		return reverbMono(out, 0.35);
	}

	// ------------------------------------------------------------------ instruments

	/** Karplus-Strong plucked string. */
	static double[] pluck(double f, double dur, double bright, long seed, double decay) {
		int n = sec(dur), period = Math.max(2, (int) Math.round(SR / f));
		double[] line = new double[period];
		Random r = new Random(seed);
		double prev = 0;
		for (int i = 0; i < period; i++) { // brightness: lowpass the initial noise burst
			double x = r.nextDouble() * 2 - 1;
			prev = prev + bright * (x - prev);
			line[i] = prev;
		}
		double mean = 0;
		for (double v : line)
			mean += v / period;
		for (int i = 0; i < period; i++)
			line[i] -= mean; // no DC offset in the initial burst
		double[] out = new double[n];
		int idx = 0;
		double x1 = 0, y1 = 0;
		for (int i = 0; i < n; i++) {
			int next = (idx + 1) % period;
			double x = line[idx];
			y1 = x - x1 + 0.995 * y1; // DC blocker
			x1 = x;
			out[i] = y1;
			line[idx] = (line[idx] + line[next]) * 0.5 * decay;
			idx = next;
		}
		fadeOut(out, 0.05);
		return out;
	}

	/** Bowed string (fiddle or cello): band-limited saw with delayed vibrato and a body resonance. */
	static double[] fiddle(double f, double dur, double vibRate) {
		double rel = 0.3;
		int n = sec(dur + rel);
		double[] out = new double[n];
		Svf lp = new Svf(), body = new Svf();
		double ph = 0;
		for (int i = 0; i < n; i++) {
			double t = i / (double) SR;
			double vib = 1 + 0.006 * Math.sin(2 * Math.PI * vibRate * t) * Math.min(1, t / 0.4);
			double fr = f * vib;
			ph += fr / SR;
			double p = ph - Math.floor(ph);
			double saw = 2 * p - 1 - blep(p, fr / SR);
			double env = Math.min(1, t / 0.12) * (t > dur ? Math.max(0, 1 - (t - dur) / rel) : 1);
			double x = lp.low(saw, Math.min(6000, f * 4 + 700), 0.7);
			out[i] = (x + 0.5 * body.band(x, 1100, 1.2)) * env * 0.5;
		}
		return out;
	}

	/** Brass-like horn: saw through a lowpass that opens with the envelope. */
	static double[] horn(double f, double dur) {
		double rel = 0.35;
		int n = sec(dur + rel);
		double[] out = new double[n];
		Svf lp = new Svf();
		double ph = 0;
		for (int i = 0; i < n; i++) {
			double t = i / (double) SR;
			double env = Math.min(1, t / 0.06) * (t > dur ? Math.max(0, 1 - (t - dur) / rel) : 1);
			double fr = f * (1 + 0.003 * Math.sin(2 * Math.PI * 5 * t));
			ph += fr / SR;
			double p = ph - Math.floor(ph);
			double saw = 2 * p - 1 - blep(p, fr / SR);
			out[i] = lp.low(saw, Math.min(7000, f * (1.5 + 3.5 * env)), 0.8) * env * 0.6;
		}
		return out;
	}

	/** FM bell with an inharmonic overtone. */
	static double[] bell(double f, double dur) {
		int n = sec(dur);
		double[] out = new double[n];
		for (int i = 0; i < n; i++) {
			double t = i / (double) SR;
			double index = 2.4 * Math.exp(-t * 2.5);
			double v = Math.sin(2 * Math.PI * f * t + index * Math.sin(2 * Math.PI * f * 1.4 * t));
			v += 0.35 * Math.sin(2 * Math.PI * f * 2.76 * t) * Math.exp(-t * 3);
			out[i] = v * Math.exp(-t * 4.5 / dur) * Math.min(1, t / 0.003) * 0.5;
		}
		fadeOut(out, 0.05);
		return out;
	}

	/** Frame drum or tom: a sine that drops in pitch, plus a soft skin slap. */
	static double[] drum(double f, double dur, double slap) {
		int n = sec(dur);
		double[] out = new double[n];
		Random r = new Random((long) (f * 1000));
		Svf lp = new Svf();
		double ph = 0;
		for (int i = 0; i < n; i++) {
			double t = i / (double) SR;
			ph += f * (1 + 1.6 * Math.exp(-t * 35)) / SR;
			double body = Math.sin(2 * Math.PI * ph) * Math.exp(-t * 7 / dur);
			double skin = lp.low(r.nextGaussian(), 2200, 1.0) * Math.exp(-t * 90) * slap;
			out[i] = (body + skin) * 0.8;
		}
		fadeOut(out, 0.03);
		return out;
	}

	// ------------------------------------------------------------------ seamless loop mixer

	static final int[] DM = { 50, 53, 57, 62 }, EB = { 51, 55, 58, 63 }, CM = { 48, 51, 55, 60 }, BB = { 46, 50, 53, 58 };
	static final int[] DM3 = { 50, 53, 57 }, EB3 = { 51, 55, 58 }, CM3 = { 48, 51, 55 };

	/**
	 * A stereo mix of fixed length. Anything that rings past the end (notes, reverb tails) is
	 * folded back onto the start, so the file loops without a click or a gap.
	 */
	static class Loop {
		final double len;
		final int n, tail = sec(20);
		final double[] l, r;

		Loop(double seconds) {
			len = seconds;
			n = sec(seconds);
			l = new double[n + tail];
			r = new double[n + tail];
		}

		/** Snap a frequency so it completes a whole number of cycles per loop (no phase jump at the seam). */
		double snap(double f) {
			return Math.round(f * len) / len;
		}

		void add(double[] x, double at, double gain, double pan) {
			double gl = gain * Math.cos((pan + 1) * Math.PI / 4) * Math.sqrt(2);
			double gr = gain * Math.sin((pan + 1) * Math.PI / 4) * Math.sqrt(2);
			int s0 = sec(at);
			for (int i = 0; i < x.length && s0 + i < l.length; i++) {
				l[s0 + i] += x[i] * gl;
				r[s0 + i] += x[i] * gr;
			}
		}

		/** Two sustained saws a fifth (or a second) apart, in overlapping Hann windows. */
		void drone(int noteA, int noteB, double gain) {
			double fa = snap(mtof(noteA)), fb = snap(mtof(noteB)), fs = snap(mtof(noteA) / 2);
			double win = 8, hop = 4;
			for (double t0 = 0; t0 < len; t0 += hop) {
				double[] x = new double[sec(win)];
				Svf f = new Svf();
				for (int i = 0; i < x.length; i++) {
					double t = t0 + i / (double) SR;
					double v = naiveSaw(fa, t, 0) + 0.8 * naiveSaw(snap(fa * 1.003), t, 0.3) + 0.7 * naiveSaw(fb, t, 0.6)
							+ 0.6 * Math.sin(2 * Math.PI * fs * t);
					double cut = 260 + 140 * Math.sin(2 * Math.PI * t / len * 2);
					x[i] = f.low(v, cut, 0.9) * hann(i, x.length);
				}
				add(x, t0, gain, 0);
			}
		}

		/** A slow swelling chord of detuned saws. */
		void pad(int[] notes, double at, double dur, double gain) {
			double[] x = new double[sec(dur)];
			Svf f = new Svf();
			for (int i = 0; i < x.length; i++) {
				double t = at + i / (double) SR;
				double v = 0;
				for (int k = 0; k < notes.length; k++) {
					double fr = snap(mtof(notes[k]));
					v += naiveSaw(fr, t, k * 0.17) + naiveSaw(snap(fr * 1.004), t, k * 0.31) + naiveSaw(snap(fr * 0.996), t, k * 0.53);
				}
				double cut = 650 + 350 * Math.sin(2 * Math.PI * t / len * 4);
				x[i] = f.low(v / 3, cut, 0.8) * hann(i, x.length);
			}
			add(x, at, gain, 0);
		}

		/** Wind: noise through a slowly wandering bandpass, crossfaded with power-preserving windows. */
		void wind(double gain) {
			double win = 8, hop = 4;
			Random rnd = new Random(99);
			for (double t0 = 0; t0 < len; t0 += hop) {
				for (int ch = 0; ch < 2; ch++) {
					double[] x = new double[sec(win)];
					Svf f = new Svf();
					for (int i = 0; i < x.length; i++) {
						double t = t0 + i / (double) SR;
						double cut = 500 + 350 * Math.sin(2 * Math.PI * t / len * 3 + ch) + 150 * Math.sin(2 * Math.PI * t / 7.3);
						x[i] = f.band(rnd.nextGaussian(), cut, 0.35) * Math.sin(Math.PI * i / x.length);
					}
					add(x, t0, gain, ch == 0 ? -0.8 : 0.8);
				}
			}
		}

		double[][] render(double wet) {
			double[] wl = reverb(l, 0), wr = reverb(r, 23);
			double[][] out = new double[2][n];
			for (int i = 0; i < n + tail; i++) {
				int j = i % n;
				out[0][j] += l[i] + wet * wl[i];
				out[1][j] += r[i] + wet * wr[i];
			}
			return out;
		}
	}

	// ------------------------------------------------------------------ DSP helpers

	/** Chamberlin state-variable filter. */
	static class Svf {
		double low, band;

		void step(double x, double fc, double damp) {
			double f = 2 * Math.sin(Math.PI * Math.min(fc, SR / 6.0) / SR);
			low += f * band;
			double high = x - low - damp * band;
			band += f * high;
		}

		double low(double x, double fc, double damp) {
			step(x, fc, damp);
			return low;
		}

		double band(double x, double fc, double damp) {
			step(x, fc, damp);
			return band;
		}
	}

	/** Schroeder/Freeverb-style reverb; spread offsets the delay lengths for the right channel. */
	static double[] reverb(double[] in, int spread) {
		int[] combs = { 1116, 1188, 1277, 1356, 1422, 1491 };
		int[] alls = { 556, 441, 341 };
		double[] sum = new double[in.length];
		for (int c : combs) {
			int d = c + spread;
			double[] buf = new double[d];
			double store = 0;
			int idx = 0;
			for (int i = 0; i < in.length; i++) {
				double y = buf[idx];
				store = y * 0.7 + store * 0.3; // damping
				buf[idx] = in[i] + store * 0.86;
				sum[i] += y;
				idx = (idx + 1) % d;
			}
		}
		for (int a : alls) {
			int d = a + spread;
			double[] buf = new double[d];
			int idx = 0;
			for (int i = 0; i < sum.length; i++) {
				double b = buf[idx];
				double y = -sum[i] + b;
				buf[idx] = sum[i] + b * 0.5;
				sum[i] = y;
				idx = (idx + 1) % d;
			}
		}
		for (int i = 0; i < sum.length; i++)
			sum[i] *= 0.12;
		return sum;
	}

	static double[] reverbMono(double[] dry, double wet) {
		double[] padded = new double[dry.length + sec(1.5)];
		System.arraycopy(dry, 0, padded, 0, dry.length);
		double[] w = reverb(padded, 0);
		for (int i = 0; i < padded.length; i++)
			padded[i] += wet * w[i];
		fadeOut(padded, 0.4);
		return padded;
	}

	static double naiveSaw(double f, double t, double phase) {
		double p = f * t + phase;
		return 2 * (p - Math.floor(p)) - 1;
	}

	static double blep(double t, double dt) {
		if (t < dt) {
			t /= dt;
			return t + t - t * t - 1;
		} else if (t > 1 - dt) {
			t = (t - 1) / dt;
			return t * t + t + t + 1;
		}
		return 0;
	}

	static double hann(int i, int n) {
		return 0.5 - 0.5 * Math.cos(2 * Math.PI * i / n);
	}

	static double mtof(double m) {
		return 440 * Math.pow(2, (m - 69) / 12.0);
	}

	static int sec(double s) {
		return (int) Math.round(s * SR);
	}

	static void mix(double[] dst, double[] src, int at, double gain) {
		for (int i = 0; i < src.length && at + i < dst.length; i++)
			dst[at + i] += src[i] * gain;
	}

	static void fadeOut(double[] x, double seconds) {
		int n = Math.min(x.length, sec(seconds));
		for (int i = 0; i < n; i++)
			x[x.length - 1 - i] *= i / (double) n;
	}

	// ------------------------------------------------------------------ output

	/** Scale to a target RMS level (dBFS), softly limiting peaks so nothing clips. */
	static void level(List<double[]> chans, double targetDb) {
		double sum = 0;
		long count = 0;
		for (double[] c : chans)
			for (double v : c) {
				sum += v * v;
				count++;
			}
		double gain = Math.pow(10, targetDb / 20) / Math.sqrt(sum / count);
		for (double[] c : chans)
			for (int i = 0; i < c.length; i++) {
				double v = c[i] * gain;
				c[i] = Math.abs(v) < 0.7 ? v : Math.signum(v) * (0.7 + 0.28 * Math.tanh((Math.abs(v) - 0.7) / 0.28));
			}
	}

	static void writeMono(String name, double[] x, double db) throws IOException {
		List<double[]> ch = new ArrayList<>();
		ch.add(x);
		level(ch, db);
		write(name, ch);
	}

	static void writeStereo(String name, double[][] x, double db) throws IOException {
		List<double[]> ch = new ArrayList<>(List.of(x[0], x[1]));
		level(ch, db);
		write(name, ch);
	}

	static void write(String name, List<double[]> chans) throws IOException {
		int nch = chans.size(), n = chans.get(0).length;
		byte[] bytes = new byte[n * nch * 2];
		for (int i = 0; i < n; i++)
			for (int c = 0; c < nch; c++) {
				int v = (int) Math.round(Math.max(-1, Math.min(1, chans.get(c)[i])) * 32767);
				int at = (i * nch + c) * 2;
				bytes[at] = (byte) v;
				bytes[at + 1] = (byte) (v >> 8);
			}
		AudioFormat fmt = new AudioFormat(SR, 16, nch, true, false);
		try (AudioInputStream in = new AudioInputStream(new ByteArrayInputStream(bytes), fmt, n)) {
			AudioSystem.write(in, AudioFileFormat.Type.WAVE, new File(OUT + name + ".wav"));
		}
		System.out.printf("%-14s %6.2fs  %s%n", name + ".wav", n / (double) SR, nch == 2 ? "stereo" : "mono");
	}
}
