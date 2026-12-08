package mistakenotebook.model;

public class Mistake {
    private String topic;
    private String question;
    private String whyWrong;
    private String answer;
    private String photoPath;
    private int missed;
    private boolean fixed;

    public Mistake(String topic, String question, String answer) {
        this(topic, question, answer, "", null);
    }

    public Mistake(String topic, String question, String answer, String photoPath) {
        this(topic, question, answer, "", photoPath);
    }

    public Mistake(String topic, String question, String answer, String whyWrong, String photoPath) {
        this.topic = topic;
        this.question = question;
        this.answer = answer;
        this.whyWrong = whyWrong;
        this.photoPath = photoPath;
    }

    public String getTopic()    { return topic; }
    public String getQuestion() { return question; }
    public String getWhyWrong() { return whyWrong; }
    public String getAnswer()   { return answer; }
    public String getPhotoPath() { return photoPath; }
    public int getMissed()      { return missed; }
    public boolean isFixed()    { return fixed; }
    public void incMissed()     { missed++; }
    public void setMissed(int missed) {
        if (missed < 0) throw new IllegalArgumentException("Missed count cannot be negative.");
        this.missed = missed;
    }

    public void update(String topic, String question, String answer, String photoPath) {
        update(topic, question, answer, whyWrong, photoPath);
    }

    public void update(String topic, String question, String answer, String whyWrong, String photoPath) {
        this.topic = topic;
        this.question = question;
        this.answer = answer;
        this.whyWrong = whyWrong;
        this.photoPath = photoPath;
    }

    public void setFixed(boolean fixed) {
        this.fixed = fixed;
    }
}
