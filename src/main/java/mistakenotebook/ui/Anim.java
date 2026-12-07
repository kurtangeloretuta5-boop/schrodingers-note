package mistakenotebook.ui;

import javafx.animation.Interpolator;
import javafx.animation.ScaleTransition;
import javafx.scene.Node;
import javafx.util.Duration;

public final class Anim {
    private Anim() {}

    /** Overshoot-and-settle curve, gives that bouncy "pop". */
    private static final Interpolator BACK = new Interpolator() {
        @Override
        protected double curve(double t) {
            double c1 = 1.70158, c3 = c1 + 1;
            return 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
        }
    };

    public static void pop(Node n) {
        ScaleTransition st = new ScaleTransition(Duration.millis(300), n);
        st.setFromX(0.7);
        st.setFromY(0.7);
        st.setToX(1);
        st.setToY(1);
        st.setInterpolator(BACK);
        st.play();
    }

    public static void hoverPop(Node n) {
        n.setOnMouseEntered(e -> scaleTo(n, 1.06));
        n.setOnMouseExited(e -> scaleTo(n, 1.0));
    }

    private static void scaleTo(Node n, double s) {
        ScaleTransition st = new ScaleTransition(Duration.millis(120), n);
        st.setToX(s);
        st.setToY(s);
        st.play();
    }
}
