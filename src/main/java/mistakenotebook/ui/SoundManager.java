package mistakenotebook.ui;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;

/**
 * Generates short, soft tones in code, so no sound files are needed.
 * Low volume, smooth fade in/out, and a cooldown so it never spams.
 */
public final class SoundManager {
    private static final float RATE = 44100f;
    private static boolean enabled = true;
    private static long lastPlay = 0;

    private SoundManager() {}

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean on) { enabled = on; }

    /** Cat "mew": pitch rises then falls. */
    public static void mew()  { tone(520, 760, 540, 0.38, 0.20); }
    /** Happy little blip. */
    public static void pop()  { tone(660, 880, 880, 0.14, 0.16); }
    /** Gentle low note for mistakes. */
    public static void soft() { tone(420, 330, 300, 0.22, 0.14); }
    /** A short, softly pulsing purr with enough harmonics to hear on small speakers. */
    public static void purr() { tone(145, 180, 138, 0.68, 0.095, 24); }
    /** A quiet little two-beat yawn. */
    public static void yawn() { tone(190, 130, 95, 0.55, 0.055); }
    /** Two soft taps for the cat's cardboard box. */
    public static void tapTap() { tone(320, 250, 320, 0.28, 0.075, 8); }

    private static void tone(double startHz, double peakHz, double endHz, double seconds, double volume) {
        tone(startHz, peakHz, endHz, seconds, volume, 0);
    }

    private static void tone(double startHz, double peakHz, double endHz, double seconds,
                             double volume, double pulseHz) {
        if (!enabled) return;
        long now = System.currentTimeMillis();
        if (now - lastPlay < 250) return;
        lastPlay = now;

        Thread t = new Thread(() -> {
            try {
                int n = (int) (RATE * seconds);
                byte[] buf = new byte[n * 2];
                double phase = 0;
                for (int i = 0; i < n; i++) {
                    double p = (double) i / n;
                    double hz = p < 0.4
                            ? lerp(startHz, peakHz, p / 0.4)
                            : lerp(peakHz, endHz, (p - 0.4) / 0.6);
                    phase += 2 * Math.PI * hz / RATE;
                    double env = Math.min(1.0, p / 0.08) * Math.pow(1 - p, 2);
                    double s = (Math.sin(phase) + 0.25 * Math.sin(2 * phase)) / 1.25;
                    double pulse = pulseHz == 0 ? 1
                        : 0.55 + 0.45 * (0.5 + 0.5 * Math.sin(2 * Math.PI * pulseHz * i / RATE));
                    short v = (short) (s * env * volume * pulse * Short.MAX_VALUE);
                    buf[2 * i] = (byte) (v & 0xFF);
                    buf[2 * i + 1] = (byte) ((v >> 8) & 0xFF);
                }
                AudioFormat fmt = new AudioFormat(RATE, 16, 1, true, false);
                Clip clip = AudioSystem.getClip();
                clip.open(fmt, buf, 0, buf.length);
                clip.addLineListener(e -> {
                    if (e.getType() == LineEvent.Type.STOP) clip.close();
                });
                clip.start();
            } catch (Exception ignored) {
                // no audio device: stay silent
            }
        }, "sound");
        t.setDaemon(true);
        t.start();
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}
