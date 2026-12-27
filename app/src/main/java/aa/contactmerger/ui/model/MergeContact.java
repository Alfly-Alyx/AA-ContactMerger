package aa.contactmerger.ui.model;

public class MergeContact implements Comparable<MergeContact> {

    public RootContact root;

    public long id;

    @Override
    public int compareTo(MergeContact another) {
        int result = root.sortName.compareToIgnoreCase(another.root.sortName);
        // two different contacts may have the same name
        return result != 0 ? result : Long.compare(id, another.id);
    }

}
