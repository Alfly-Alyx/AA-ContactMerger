package aa.contactmerger;

public interface ProgressListener {

    void update(float done);

    void abort();

}
